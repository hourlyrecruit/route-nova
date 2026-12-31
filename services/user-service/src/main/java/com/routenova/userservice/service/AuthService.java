package com.routenova.userservice.service;

import com.routenova.userservice.domain.OtpVerification;
import com.routenova.userservice.domain.RefreshToken;
import com.routenova.userservice.domain.User;
import com.routenova.userservice.domain.UserRole;
import com.routenova.userservice.domain.UserStatus;
import com.routenova.userservice.dto.AuthTokensResponse;
import com.routenova.userservice.dto.ForgotPasswordRequest;
import com.routenova.userservice.dto.LoginRequest;
import com.routenova.userservice.dto.RegisterResponse;
import com.routenova.userservice.dto.UserSummary;
import com.routenova.userservice.dto.OAuthGoogleRequest;
import com.routenova.userservice.dto.RefreshRequest;
import com.routenova.userservice.dto.RegisterRequest;
import com.routenova.userservice.dto.ResetPasswordRequest;
import com.routenova.userservice.dto.VerifyOtpRequest;
import com.routenova.userservice.repository.OtpVerificationRepository;
import com.routenova.userservice.repository.RefreshTokenRepository;
import com.routenova.userservice.repository.UserRepository;
import com.routenova.userservice.security.JwtService;
import com.routenova.common.exception.BusinessException;
import com.routenova.common.exception.ErrorCode;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final OtpVerificationRepository otpRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final boolean logSecrets;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepository, OtpVerificationRepository otpRepository,
                       RefreshTokenRepository refreshTokenRepository, JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       @org.springframework.beans.factory.annotation.Value("${app.dev.log-secrets:false}") boolean logSecrets) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.logSecrets = logSecrets;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "email already registered");
        }
        if (req.mobile() != null && userRepository.existsByMobile(req.mobile())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "mobile already registered");
        }
        User user = new User();
        user.setEmail(req.email());
        user.setMobile(req.mobile());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        try {
            user.setRole(UserRole.valueOf(req.role().toUpperCase()));
        } catch (BusinessException e) {
            user.setRole(UserRole.PASSENGER);
        }
        user.setStatus(UserStatus.PENDING);
        userRepository.save(user);

        String otp = String.format("%06d", random.nextInt(1_000_000));
        OtpVerification v = new OtpVerification();
        v.setUser(user);
        v.setOtpHash(passwordEncoder.encode(otp));
        v.setPurpose("REGISTRATION");
        v.setExpiresAt(OffsetDateTime.now().plusMinutes(5));
        otpRepository.save(v);

        // OTP delivery provider is not integrated yet.
        // Secrets are logged only when app.dev.log-secrets=true (local development).
        if (logSecrets) {
            log.warn("DEV ONLY - OTP for {} = {}", user.getEmail(), otp);
        }

        return new RegisterResponse(user.getPublicId().toString(), user.getStatus().name());
    }

    @Transactional
    public AuthTokensResponse verifyOtp(VerifyOtpRequest req) {
        User user = userRepository.findByPublicId(UUID.fromString(req.userId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "resource not found"));
        OtpVerification v = otpRepository.findTopByUserIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(user.getId(), req.purpose())
                .orElseThrow(() -> new BusinessException(ErrorCode.OTP_INVALID, "otp invalid"));
        if (v.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED, "otp expired");
        }
        if (!passwordEncoder.matches(req.otp(), v.getOtpHash())) {
            throw new BusinessException(ErrorCode.OTP_INVALID, "otp invalid");
        }
        v.setConsumedAt(OffsetDateTime.now());
        otpRepository.save(v);
        user.setStatus(UserStatus.ACTIVE);
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);
        return issueTokens(user);
    }

    public AuthTokensResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.emailOrMobile())
                .or(() -> userRepository.findByMobile(req.emailOrMobile()))
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "invalid credentials"));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "invalid credentials");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.AUTH_FORBIDDEN, "forbidden");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthTokensResponse refresh(RefreshRequest req) {
        String hash = sha256(req.refreshToken());
        RefreshToken rt = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_TOKEN_EXPIRED, "token expired"));
        if (rt.getRevokedAt() != null || rt.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_EXPIRED, "token expired");
        }
        rt.setRevokedAt(OffsetDateTime.now());
        refreshTokenRepository.save(rt);

        User user = rt.getUser();
        RefreshToken next = new RefreshToken();
        next.setUser(user);
        next.setFamilyId(rt.getFamilyId());
        String newRaw = randomToken();
        next.setTokenHash(sha256(newRaw));
        next.setExpiresAt(OffsetDateTime.now().plusDays(7));
        refreshTokenRepository.save(next);

        String access = jwtService.issueAccessToken(user);
        return new AuthTokensResponse(access, newRaw,
                new UserSummary(user.getPublicId().toString(), user.getEmail(), user.getRole().name()));
    }

    @Transactional
    public void logout(RefreshRequest req) {
        String hash = sha256(req.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevokedAt(OffsetDateTime.now());
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest req) {
        userRepository.findByEmail(req.emailOrMobile())
                .or(() -> userRepository.findByMobile(req.emailOrMobile()))
                .ifPresent(user -> {
                    String raw = randomToken();
                    OtpVerification v = new OtpVerification();
                    v.setUser(user);
                    v.setOtpHash(passwordEncoder.encode(raw));
                    v.setPurpose("PASSWORD_RESET");
                    v.setExpiresAt(OffsetDateTime.now().plusMinutes(15));
                    otpRepository.save(v);
                    // Token encodes userId:raw for reset endpoint.
                    String token = Base64.getUrlEncoder().withoutPadding()
                            .encodeToString((user.getPublicId() + ":" + raw).getBytes(StandardCharsets.UTF_8));
                    if (logSecrets) {
                        log.warn("DEV ONLY - Password reset token for {} = {}", user.getEmail(), token);
                    }
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        String decoded = new String(Base64.getUrlDecoder().decode(req.token()), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 2);
        if (parts.length != 2) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "invalid token format");
        User user = userRepository.findByPublicId(UUID.fromString(parts[0]))
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "resource not found"));
        OtpVerification v = otpRepository.findTopByUserIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(user.getId(), "PASSWORD_RESET")
                .orElseThrow(() -> new BusinessException(ErrorCode.OTP_INVALID, "otp invalid"));
        if (v.getExpiresAt().isBefore(OffsetDateTime.now())) throw new BusinessException(ErrorCode.OTP_EXPIRED, "otp expired");
        if (!passwordEncoder.matches(parts[1], v.getOtpHash())) throw new BusinessException(ErrorCode.OTP_INVALID, "otp invalid");
        v.setConsumedAt(OffsetDateTime.now());
        otpRepository.save(v);
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public AuthTokensResponse oauthGoogle(OAuthGoogleRequest req) {
        // Verify id_token with Google tokeninfo endpoint.
        RestClient client = RestClient.create();
        Map<String, Object> info = client.get()
                .uri("https://oauth2.googleapis.com/tokeninfo?id_token={t}", req.idToken())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (r, ex) -> { throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "invalid credentials"); })
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        if (info == null || info.get("sub") == null || info.get("email") == null) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "invalid credentials");
        }
        String sub = info.get("sub").toString();
        String email = info.get("email").toString();
        String name = info.getOrDefault("name", email).toString();

        User user = userRepository.findByGoogleSubject(sub).orElse(null);
        if (user == null) {
            user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                user = new User();
                user.setEmail(email);
                user.setRole(UserRole.PASSENGER);
                user.setStatus(UserStatus.ACTIVE);
            }
            user.setGoogleSubject(sub);
            userRepository.save(user);
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            user.setStatus(UserStatus.ACTIVE);
            userRepository.save(user);
        }
        return issueTokens(user);
    }

    private AuthTokensResponse issueTokens(User user) {
        String access = jwtService.issueAccessToken(user);
        String rawRefresh = randomToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setFamilyId(UUID.randomUUID());
        rt.setTokenHash(sha256(rawRefresh));
        rt.setExpiresAt(OffsetDateTime.now().plusDays(7));
        refreshTokenRepository.save(rt);
        return new AuthTokensResponse(access, rawRefresh,
                new UserSummary(user.getPublicId().toString(), user.getEmail(), user.getRole().name()));
    }

    private String randomToken() {
        byte[] b = new byte[48];
        random.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}