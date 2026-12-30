package com.routenova.userservice.web;

import com.routenova.userservice.domain.User;
import com.routenova.userservice.dto.UserResponse;
import com.routenova.userservice.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        User user = userRepository.findByPublicId(UUID.fromString(authentication.getName()))
                .orElseThrow(() -> new IllegalArgumentException("RESOURCE_NOT_FOUND"));
        return ResponseEntity.ok(new UserResponse(
                user.getPublicId().toString(), user.getEmail(), user.getRole().name(), user.getStatus().name()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> patchMe(Authentication authentication) {
        // Profile update details finalized later; placeholder returns current user.
        return me(authentication);
    }
}