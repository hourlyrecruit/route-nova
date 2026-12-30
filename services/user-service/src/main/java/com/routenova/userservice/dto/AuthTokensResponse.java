package com.routenova.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT access and refresh tokens")
public record AuthTokensResponse(
        @Schema(description = "RSA-signed JWT access token") String accessToken,
        @Schema(description = "Opaque refresh token") String refreshToken,
        @Schema(description = "Authenticated user") UserSummary user
) {}