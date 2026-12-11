package com.autofix.backend.controller;

import com.autofix.backend.model.OrdenTrabajo;
import com.autofix.backend.model.Vehiculo;
import com.autofix.backend.repository.OrdenTrabajoRepository;
import com.autofix.backend.repository.VehiculoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.autofix.backend.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/ordenes")
@RequiredArgsConstructor
@Tag(name = "Órdenes de Trabajo", description = "CRUD completo de órdenes de trabajo del taller")
public class OrdenTrabajoController {

    private final OrdenTrabajoRepository ordenRepo;
    private final VehiculoRepository vehiculoRepo;
    private final UsuarioRepository usuarioRepo;

    @GetMapping
    @Operation(summary = "Listar todas las órdenes de trabajo")
    public List<OrdenTrabajo> listar() {
        return ordenRepo.findAll();
    }

    @GetMapping("/mias")
    public List<OrdenTrabajo> mias(Authentication auth) {
        Long mecanicoId = mecanicoDe(auth);
        return mecanicoId == null ? List.of() : ordenRepo.findByMecanicoIdOrderByIdDesc(mecanicoId);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body,
                                           Authentication auth) {
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ordenRepo.findById(id).map(o -> {
            if (!esAdmin && (mecanicoDe(auth) == null || !java.util.Objects.equals(o.getMecanicoId(), mecanicoDe(auth)))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body((Object) Map.of("message", "Esta orden no está asignada a ti"));
            }
            String estado = body.get("estado");
            if (estado == null || estado.isBlank()) {
                return ResponseEntity.badRequest().body((Object) Map.of("message", "Debe indicar el estado"));
            }
            o.setEstado(estado);
            return ResponseEntity.ok((Object) ordenRepo.save(o));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Orden de trabajo no encontrada")));
    }

    private Long mecanicoDe(Authentication auth) {
        return usuarioRepo.findByUsername(auth.getName()).map(u -> u.getMecanicoId()).orElse(null);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener orden de trabajo por ID")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return ordenRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Orden de trabajo no encontrada")));
    }

    @PostMapping
    @Operation(summary = "Crear una nueva orden de trabajo")
    public ResponseEntity<?> crear(@RequestBody OrdenTrabajo orden) {
        if (orden.getVehiculo() == null || orden.getVehiculo().getId() == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe seleccionar un vehículo"));
        }
        Vehiculo vehiculo = vehiculoRepo.findById(orden.getVehiculo().getId()).orElse(null);
        if (vehiculo == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El vehículo indicado no existe"));
        }
        orden.setId(null);
        orden.setVehiculo(vehiculo);
        if (orden.getCodigo() == null || orden.getCodigo().isBlank()) {
            orden.setCodigo("OT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        if (orden.getFechaIngreso() == null || orden.getFechaIngreso().isBlank()) {
            orden.setFechaIngreso(LocalDate.now().toString());
        }
        if (orden.getEstado() == null || orden.getEstado().isBlank()) {
            orden.setEstado("Pendiente");
        }
        if (orden.getTotal() == null) {
            orden.setTotal(0);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenRepo.save(orden));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una orden de trabajo")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody OrdenTrabajo datos) {
        return ordenRepo.findById(id).map(o -> {
            if (datos.getCodigo() != null && !datos.getCodigo().isBlank()) o.setCodigo(datos.getCodigo());
            if (datos.getFechaIngreso() != null) o.setFechaIngreso(datos.getFechaIngreso());
            if (datos.getEstado() != null) o.setEstado(datos.getEstado());
            o.setDiagnostico(datos.getDiagnostico());
            if (datos.getTotal() != null) o.setTotal(datos.getTotal());
            o.setMecanicoId(datos.getMecanicoId());
            o.setSucursalId(datos.getSucursalId());
            o.setServicioId(datos.getServicioId());
            if (datos.getVehiculo() != null && datos.getVehiculo().getId() != null) {
                vehiculoRepo.findById(datos.getVehiculo().getId()).ifPresent(o::setVehiculo);
            }
            return ResponseEntity.ok((Object) ordenRepo.save(o));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Orden de trabajo no encontrada")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una orden de trabajo")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!ordenRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Orden de trabajo no encontrada"));
        }
        ordenRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
