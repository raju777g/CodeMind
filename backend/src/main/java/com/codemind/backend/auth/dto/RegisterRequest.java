package com.codemind.backend.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 254)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(
            min = 15,
            max = 128,
            message = "Password must contain 15 to 128 characters"
    )
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
}