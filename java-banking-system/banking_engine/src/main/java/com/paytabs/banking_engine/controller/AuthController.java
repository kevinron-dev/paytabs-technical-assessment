package com.paytabs.banking_engine.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public Map<String, String> currentUser(
            Authentication authentication) {

        String role = authentication.getAuthorities()
            .stream()
            .map(a -> a.getAuthority())
            .filter(a -> a.startsWith("ROLE_"))
            .findFirst()
            .orElse("UNKNOWN");

        return Map.of(
            "username", authentication.getName(),
            "role", role
        );
    }
}
