package com.autofix.backend.controller;

import com.autofix.backend.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager manager;
    private final JwtService jwt;

    public AuthController(AuthenticationManager manager, JwtService jwt) {
        this.manager = manager;
        this.jwt = jwt;
    }

    public record LoginRequest(String username, String password) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest r) {
        try {
            var auth = manager.authenticate(
                    new UsernamePasswordAuthenticationToken(r.username(), r.password()));
            return ResponseEntity.ok(Map.of("token", jwt.generar(auth.getName())));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("message", "Usuario o contraseña incorrectos"));
        }
    }
}