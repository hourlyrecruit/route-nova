package com.routenova.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record OAuthGoogleRequest(@NotBlank String idToken) {}