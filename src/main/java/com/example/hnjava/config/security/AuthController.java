package com.example.hnjava.config.security;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtTokenService tokenService;

    public AuthController(JwtTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> token(
            @RequestParam(defaultValue = "tester") String sub) {
        String jwt = tokenService.generate(sub, List.of("ROLE_USER"));
        return ResponseEntity.ok(Map.of("token", jwt));
    }
}
