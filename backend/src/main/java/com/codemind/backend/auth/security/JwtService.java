package com.codemind.backend.auth.security;

import com.codemind.backend.auth.enums.Role;
import com.codemind.backend.config.JwtConfig;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private final long expirationSeconds;


    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration-seconds}")
            long expirationSeconds
    ) {

        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration must be positive"
            );
        }

        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }


    public Jwt generateToken(UUID userId, Role role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(JwtConfig.ISSUER)

                .subject(userId.toString())

                .audience(List.of(JwtConfig.AUDIENCE))

                .issuedAt(now)

                .expiresAt(now.plusSeconds(expirationSeconds))

                .id(UUID.randomUUID().toString())

                .claim("role", role.name())

                .build();


        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();


        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        );
    }
}