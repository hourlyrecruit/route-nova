package com.routenova.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authenticated user summary")
public record UserSummary(
        @Schema(description = "Public user id") String id,
        @Schema(description = "Email address") String email,
        @Schema(description = "User role") String role
) {}