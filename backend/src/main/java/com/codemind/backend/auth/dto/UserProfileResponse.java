package com.codemind.backend.auth.dto;

import com.codemind.backend.auth.enums.Role;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(

        UUID id,

        String fullName,

        String email,

        Role role,

        Instant createdAt

) {
}