package com.codemind.backend.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {


    @GetMapping("/check")
    public Map<String, String> checkAdminAccess() {

        return Map.of(
                "message", "Admin dashboard access granted",
                "status", "AUTHORIZED"
        );
    }
}