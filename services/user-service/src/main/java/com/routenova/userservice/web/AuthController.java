package com.routenova.userservice.web;

import com.routenova.userservice.dto.ForgotPasswordRequest;
import com.routenova.userservice.dto.LoginRequest;
import com.routenova.userservice.dto.OAuthGoogleRequest;
import com.routenova.userservice.dto.RefreshRequest;
import com.routenova.userservice.dto.AuthTokensResponse;
import com.routenova.userservice.dto.RegisterRequest;
import com.routenova.userservice.dto.RegisterResponse;
import com.routenova.userservice.dto.ResetPasswordRequest;
import com.routenova.userservice.dto.VerifyOtpRequest;
import com.routenova.common.ApiError;
import com.routenova.userservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Registration, login, OTP, token refresh and password reset")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", responses = {
            @ApiResponse(responseCode = "201", description = "User registered", content = @Content(schema = @Schema(implementation = RegisterResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate resource", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP and activate account", responses = {
            @ApiResponse(responseCode = "200", description = "Tokens issued", content = @Content(schema = @Schema(implementation = AuthTokensResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "422", description = "OTP invalid or expired", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<AuthTokensResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return ResponseEntity.ok(authService.verifyOtp(req));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email or mobile", responses = {
            @ApiResponse(responseCode = "200", description = "Tokens issued", content = @Content(schema = @Schema(implementation = AuthTokensResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<AuthTokensResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", responses = {
            @ApiResponse(responseCode = "200", description = "Tokens issued", content = @Content(schema = @Schema(implementation = AuthTokensResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token expired", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<AuthTokensResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/oauth/google")
    @Operation(summary = "Login with Google id token", responses = {
            @ApiResponse(responseCode = "200", description = "Tokens issued", content = @Content(schema = @Schema(implementation = AuthTokensResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid token", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<AuthTokensResponse> oauthGoogle(@Valid @RequestBody OAuthGoogleRequest req) {
        return ResponseEntity.ok(authService.oauthGoogle(req));
    }
}