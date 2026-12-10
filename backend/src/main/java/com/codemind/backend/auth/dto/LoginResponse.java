package com.codemind.backend.auth.dto;

import com.codemind.backend.auth.enums.Role;

import java.time.Instant;
import java.util.UUID;

public record LoginResponse(

        UUID id,

        String fullName,

        String email,

        Role role,

        String accessToken,

        String tokenType,

        Instant expiresAt,

        String message

) {
}