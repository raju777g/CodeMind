
package com.codemind.backend.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkHealth() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("application", "CodeMind");
        response.put("backend", "RUNNING");

        try {

            Integer result = jdbcTemplate.queryForObject(
                    "SELECT 1",
                    Integer.class
            );

            String vectorVersion = jdbcTemplate.queryForObject(
                    """
                    SELECT extversion
                    FROM pg_extension
                    WHERE extname = 'vector'
                    """,
                    String.class
            );

            Double cosineDistance = jdbcTemplate.queryForObject(
                    """
                    SELECT '[1,2,3]'::vector
                    <=> '[1,2,3]'::vector
                    """,
                    Double.class
            );

            response.put(
                    "database",
                    Integer.valueOf(1).equals(result)
                            ? "CONNECTED" : "FAILED"
            );

            response.put("pgvector", "ENABLED");
            response.put("pgvectorVersion", vectorVersion);
            response.put("vectorTestDistance", cosineDistance);
            response.put("status", "HEALTHY");

            return ResponseEntity.ok(response);

        } catch (DataAccessException e) {

            response.put("status", "UNHEALTHY");
            response.put(
                    "message",
                    "Database or pgvector check failed"
            );

            return ResponseEntity
                    .status(503)
                    .body(response);
        }
    }
}
