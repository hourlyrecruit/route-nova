package com.routenova.userservice.web;

import com.routenova.userservice.security.JwtService;
import com.nimbusds.jose.jwk.JWKSet;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "JWKS", description = "Public JSON Web Key Set")
@RequestMapping("/api/v1/.well-known")
public class JwksController {

    private final JwtService jwtService;

    public JwksController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/jwks.json")
    @Operation(summary = "Get public signing keys")
    public ResponseEntity<Object> jwks() {
        JWKSet set = jwtService.getJwkSet();
        return ResponseEntity.ok(set.toJSONObject());
    }
}