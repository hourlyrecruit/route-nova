package com.routenova.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String emailOrMobile,
        @NotBlank String password
) {}