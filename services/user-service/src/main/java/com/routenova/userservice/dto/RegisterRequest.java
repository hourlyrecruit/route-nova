package com.routenova.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 10, max = 20) String mobile,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String role
) {}