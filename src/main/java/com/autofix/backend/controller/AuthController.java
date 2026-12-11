package com.autofix.backend.controller;

import com.autofix.backend.model.Cliente;
import com.autofix.backend.model.Usuario;
import com.autofix.backend.repository.ClienteRepository;
import com.autofix.backend.repository.UsuarioRepository;
import com.autofix.backend.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager manager;
    private final JwtService jwt;
    private final UsuarioRepository usuarioRepo;
    private final ClienteRepository clienteRepo;
    private final PasswordEncoder encoder;

    public AuthController(AuthenticationManager manager, JwtService jwt, UsuarioRepository usuarioRepo,
                          ClienteRepository clienteRepo, PasswordEncoder encoder) {
        this.manager = manager;
        this.jwt = jwt;
        this.usuarioRepo = usuarioRepo;
        this.clienteRepo = clienteRepo;
        this.encoder = encoder;
    }

    public record LoginRequest(String username, String password) {}

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 30) String username,
            @NotBlank @Size(min = 4, max = 10) String password,
            @NotBlank String nombre,
            @NotBlank String apellidos,
            @NotBlank String run,
            @NotBlank @Email String correo,
            @NotBlank String telefono) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest r) {
        try {
            var auth = manager.authenticate(
                    new UsernamePasswordAuthenticationToken(r.username(), r.password()));
            String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
            return ResponseEntity.ok(Map.of(
                    "token", jwt.generar(auth.getName()),
                    "username", auth.getName(),
                    "rol", rol));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("message", "Usuario o contraseña incorrectos"));
        }
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest r) {
        if (usuarioRepo.existsByUsername(r.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        if (clienteRepo.existsByRun(r.run())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El RUN ya está registrado");
        }
        Cliente cliente = clienteRepo.save(Cliente.builder()
                .run(r.run())
                .nombre(r.nombre())
                .apellidos(r.apellidos())
                .correo(r.correo())
                .telefono(r.telefono())
                .build());
        usuarioRepo.save(Usuario.builder()
                .username(r.username())
                .password(encoder.encode(r.password()))
                .rol("CLIENTE")
                .cliente(cliente)
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Cuenta creada"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestHeader("Authorization") String header) {
        try {
            String usuario = jwt.usuario(header.substring(7));
            return ResponseEntity.ok(Map.of("token", jwt.generar(usuario)));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", "Token inválido o vencido"));
        }
    }
}