package com.codemind.backend.auth.service;

import com.codemind.backend.auth.dto.LoginRequest;
import com.codemind.backend.auth.dto.LoginResponse;
import com.codemind.backend.auth.dto.RegisterRequest;
import com.codemind.backend.auth.dto.RegisterResponse;
import com.codemind.backend.auth.entity.AppUser;
import com.codemind.backend.auth.repository.UserRepository;
import com.codemind.backend.auth.security.JwtService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final String dummyPasswordHash;


    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;

        this.dummyPasswordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );
    }


    // REGISTRATION
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        String hashedPassword = passwordEncoder.encode(
                request.getPassword()
        );

        AppUser user = new AppUser(
                request.getFullName().trim(),
                email,
                hashedPassword
        );

        AppUser savedUser;

        try {

            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException exception) {

            if (exception.getMostSpecificCause()
                    instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already registered"
                );
            }

            throw exception;
        }

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                "Registration successful"
        );
    }


    // LOGIN
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        AppUser user = userRepository.findByEmail(email)
                .orElse(null);

        String hashToVerify = user != null
                ? user.getPasswordHash()
                : dummyPasswordHash;

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                hashToVerify
        );

        if (user == null || !passwordMatches) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate JWT only after successful verification
        Jwt accessToken = jwtService.generateToken(
                user.getId(),
                user.getRole()
        );

        return new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                accessToken.getTokenValue(),
                "Bearer",
                accessToken.getExpiresAt(),
                "Login successful"
        );
    }
}