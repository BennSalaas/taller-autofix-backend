package com.autofix.backend.controller;

import com.autofix.backend.model.DetalleRepuesto;
import com.autofix.backend.model.Repuesto;
import com.autofix.backend.repository.DetalleRepuestoRepository;
import com.autofix.backend.repository.RepuestoRepository;
import com.autofix.backend.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/repuestos-usados")
public class RepuestosUsadosController {
    private final DetalleRepuestoRepository detalleRepo;
    private final RepuestoRepository repuestoRepo;
    private final UsuarioRepository usuarioRepo;

    public RepuestosUsadosController(DetalleRepuestoRepository detalleRepo, RepuestoRepository repuestoRepo,
                                     UsuarioRepository usuarioRepo) {
        this.detalleRepo = detalleRepo;
        this.repuestoRepo = repuestoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    public record RepuestoUsado(String codigoOrden, String repuesto, Integer cantidad,
                                Integer precioUnitario, Integer subtotal) {}

    @GetMapping
    public List<RepuestoUsado> listar(Authentication auth) {
        boolean soloPropios = auth.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_MECANICO"));

        List<DetalleRepuesto> detalles;
        if (soloPropios) {
            var usuario = usuarioRepo.findByUsername(auth.getName()).orElse(null);
            if (usuario == null || usuario.getCliente() == null) {
                return List.of();
            }
            detalles = detalleRepo.findByOrdenTrabajoVehiculoClienteId(usuario.getCliente().getId());
        } else {
            detalles = detalleRepo.findAll();
        }
        return detalles.stream().map(this::aFila).toList();
    }

    private RepuestoUsado aFila(DetalleRepuesto d) {
        String nombre = d.getNombreRepuesto();
        if (nombre == null || nombre.isBlank()) {
            nombre = repuestoRepo.findById(d.getRepuestoId())
                    .map(Repuesto::getNombre)
                    .orElse("Repuesto #" + d.getRepuestoId());
        }
        return new RepuestoUsado(
                d.getOrdenTrabajo().getCodigo(),
                nombre,
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getCantidad() * d.getPrecioUnitario());
    }
}