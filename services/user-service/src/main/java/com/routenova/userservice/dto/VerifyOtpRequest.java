package com.routenova.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyOtpRequest(
        @NotBlank String userId,
        @NotBlank String otp,
        @NotBlank String purpose
) {}