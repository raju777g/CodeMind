package com.codemind.backend.controller;

import com.codemind.backend.auth.dto.UserProfileResponse;
import com.codemind.backend.auth.entity.AppUser;
import com.codemind.backend.auth.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;


    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        // Extract the authenticated user's UUID
        UUID userId = UUID.fromString(jwt.getSubject());

        // Retrieve current user details
        AppUser user = userRepository.findById(userId)

                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User account is unavailable"
                        )
                );

        // Convert entity to safe response DTO
        UserProfileResponse response = new UserProfileResponse(

                user.getId(),

                user.getFullName(),

                user.getEmail(),

                user.getRole(),

                user.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }
}