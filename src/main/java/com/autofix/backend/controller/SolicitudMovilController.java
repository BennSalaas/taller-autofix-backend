package com.autofix.backend.controller;

import com.autofix.backend.model.SolicitudMovil;
import com.autofix.backend.repository.SolicitudMovilRepository;
import com.autofix.backend.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/solicitudes-movil")
public class SolicitudMovilController {
    private final SolicitudMovilRepository repo;
    private final UsuarioRepository usuarioRepo;

    public SolicitudMovilController(SolicitudMovilRepository repo, UsuarioRepository usuarioRepo) {
        this.repo = repo;
        this.usuarioRepo = usuarioRepo;
    }

    public record SolicitudRequest(
            Long servicioId,
            @NotBlank String patenteVehiculo,
            @NotBlank String direccion,
            @NotBlank String descripcion) {}

    @PostMapping
    public ResponseEntity<SolicitudMovil> crear(@Valid @RequestBody SolicitudRequest r, Authentication auth) {
        var usuario = usuarioRepo.findByUsername(auth.getName()).orElse(null);
        SolicitudMovil s = SolicitudMovil.builder()
                .fecha(LocalDate.now().toString())
                .estado("Pendiente")
                .patenteVehiculo(r.patenteVehiculo().trim().toUpperCase())
                .direccion(r.direccion().trim())
                .descripcion(r.descripcion().trim())
                .servicioId(r.servicioId())
                .cliente(usuario != null ? usuario.getCliente() : null)
                .username(auth.getName())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
    }

    @GetMapping("/mias")
    public List<SolicitudMovil> mias(Authentication auth) {
        return repo.findByUsernameOrderByIdDesc(auth.getName());
    }

    @GetMapping
    public List<SolicitudMovil> listar() {
        return repo.findAll();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return repo.findById(id).map(s -> {
            s.setEstado(body.getOrDefault("estado", s.getEstado()));
            return ResponseEntity.ok((Object) repo.save(s));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Solicitud no encontrada")));
    }
}