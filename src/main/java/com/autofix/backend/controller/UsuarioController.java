package com.autofix.backend.controller;

import com.autofix.backend.model.Usuario;
import com.autofix.backend.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public record NuevoMecanico(
            @NotBlank @Size(min = 3, max = 30) String username,
            @NotBlank @Size(min = 6, max = 72) String password,
            Long mecanicoId) {}

    @PostMapping("/mecanico")
    public ResponseEntity<Map<String, String>> crearMecanico(@Valid @RequestBody NuevoMecanico r) {
        if (repo.existsByUsername(r.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        repo.save(Usuario.builder()
                .username(r.username())
                .password(encoder.encode(r.password()))
                .rol("MECANICO")
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Cuenta de mecánico creada"));
    }
}