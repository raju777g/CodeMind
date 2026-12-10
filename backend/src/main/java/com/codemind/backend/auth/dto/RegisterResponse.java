package com.codemind.backend.auth.dto;

import com.codemind.backend.auth.enums.Role;

import java.util.UUID;

public record RegisterResponse(

        UUID id,

        String fullName,

        String email,

        Role role,

        String message

) {
}