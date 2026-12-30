package com.routenova.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(@NotBlank String emailOrMobile) {}
