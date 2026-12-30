package com.routenova.userservice.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.routenova.userservice.domain.JwksKey;
import com.routenova.userservice.domain.User;
import com.routenova.userservice.domain.UserRole;
import com.routenova.userservice.repository.JwksKeyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwksKeyRepository jwksKeyRepository;
    private final String issuer;
    private final long accessMinutes;
    private RSAKey rsaKey;
    private String keyId;

    public JwtService(JwksKeyRepository jwksKeyRepository,
                      @Value("${app.jwt.private-key-base64:}") String privateKeyB64,
                      @Value("${app.jwt.public-key-base64:}") String publicKeyB64,
                      @Value("${app.jwt.issuer:route-nova}") String issuer,
                      @Value("${app.jwt.access-token-minutes:15}") long accessMinutes) {
        this.jwksKeyRepository = jwksKeyRepository;
        this.issuer = issuer;
        this.accessMinutes = accessMinutes;
        initKeys(privateKeyB64, publicKeyB64);
    }

    private void initKeys(String privateKeyB64, String publicKeyB64) {
        try {
            if (privateKeyB64 != null && !privateKeyB64.isBlank() && publicKeyB64 != null && !publicKeyB64.isBlank()) {
                RSAPrivateKey priv = (RSAPrivateKey) PemUtils.parsePrivateKey(Base64.getDecoder().decode(privateKeyB64));
                RSAPublicKey pub = (RSAPublicKey) PemUtils.parsePublicKey(Base64.getDecoder().decode(publicKeyB64));
                keyId = UUID.randomUUID().toString();
                rsaKey = new RSAKey.Builder(pub).privateKey(priv).keyID(keyId).algorithm(JWSAlgorithm.RS256).build();
            } else {
                KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
                gen.initialize(2048);
                KeyPair kp = gen.generateKeyPair();
                keyId = UUID.randomUUID().toString();
                rsaKey = new RSAKey.Builder((RSAPublicKey) kp.getPublic())
                        .privateKey((RSAPrivateKey) kp.getPrivate())
                        .keyID(keyId)
                        .algorithm(JWSAlgorithm.RS256)
                        .build();
            }
            persistPublicKey();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize JWT keys", e);
        }
    }

    private void persistPublicKey() {
        try {
            boolean exists = jwksKeyRepository.findByActiveTrue().stream().anyMatch(k -> k.getKeyId().equals(keyId));
            if (!exists) {
                JwksKey jk = new JwksKey();
                jk.setKeyId(keyId);
                jk.setPublicKeyPem(rsaKey.toRSAPublicKey() != null ? rsaKey.toRSAPublicKey().toString() : "");
                // store PEM-ish via base64 of X509 for readability
                jk.setPublicKeyPem(Base64.getEncoder().encodeToString(rsaKey.toRSAPublicKey().getEncoded()));
                jwksKeyRepository.save(jk);
            }
        } catch (Exception ignored) {
            // DB may not be ready; JWKS endpoint falls back to in-memory key
        }
    }

    public String issueAccessToken(User user) {
        try {
            Instant now = Instant.now();
            Instant exp = now.plusSeconds(accessMinutes * 60);
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(user.getPublicId().toString())
                    .issuer(issuer)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(exp))
                    .claim("role", user.getRole().name())
                    .build();
            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(keyId).type(JOSEObjectType.JWT).build();
            SignedJWT signedJWT = new SignedJWT(header, claims);
            signedJWT.sign(new RSASSASigner(rsaKey.toRSAPrivateKey()));
            return signedJWT.serialize();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to issue access token", e);
        }
    }

    public JWKSet getJwkSet() {
        return new JWKSet(rsaKey.toPublicJWK());
    }

    public RSAKey getRsaKey() {
        return rsaKey;
    }

    public String getKeyId() {
        return keyId;
    }

    public boolean verify(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            return jwt.verify(new RSASSAVerifier(rsaKey.toRSAPublicKey()));
        } catch (Exception e) {
            return false;
        }
    }
}