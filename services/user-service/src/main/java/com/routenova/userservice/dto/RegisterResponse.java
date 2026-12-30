package com.routenova.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration result")
public record RegisterResponse(
        @Schema(description = "Public user id") String userId,
        @Schema(description = "Account status") String status
) {}