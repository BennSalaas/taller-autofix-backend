package com.autofix.backend.controller;

import com.autofix.backend.model.DetalleRepuesto;
import com.autofix.backend.model.OrdenTrabajo;
import com.autofix.backend.repository.DetalleRepuestoRepository;
import com.autofix.backend.repository.OrdenTrabajoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/detalle-repuestos")
@RequiredArgsConstructor
@Tag(name = "Detalle de Repuestos", description = "CRUD completo de repuestos asignados a órdenes de trabajo")
public class DetalleRepuestoController {

    private final DetalleRepuestoRepository detalleRepo;
    private final OrdenTrabajoRepository ordenRepo;

    @GetMapping
    @Operation(summary = "Listar todos los detalles de repuestos")
    public List<DetalleRepuesto> listar() {
        return detalleRepo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un detalle de repuesto por ID")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return detalleRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Detalle de repuesto no encontrado")));
    }

    @PostMapping
    @Operation(summary = "Agregar un repuesto a una orden de trabajo")
    public ResponseEntity<?> crear(@RequestBody DetalleRepuesto detalle) {
        if (detalle.getOrdenTrabajo() == null || detalle.getOrdenTrabajo().getId() == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe indicar una orden de trabajo"));
        }
        OrdenTrabajo orden = ordenRepo.findById(detalle.getOrdenTrabajo().getId()).orElse(null);
        if (orden == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La orden de trabajo no existe"));
        }
        detalle.setId(null);
        detalle.setOrdenTrabajo(orden);
        DetalleRepuesto guardado = detalleRepo.save(detalle);

        int subtotal = guardado.getCantidad() * guardado.getPrecioUnitario();
        orden.setTotal((orden.getTotal() != null ? orden.getTotal() : 0) + subtotal);
        ordenRepo.save(orden);

        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cantidad o precio de un detalle de repuesto")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody DetalleRepuesto datos) {
        return detalleRepo.findById(id).map(d -> {
            d.setCantidad(datos.getCantidad());
            d.setPrecioUnitario(datos.getPrecioUnitario());
            d.setRepuestoId(datos.getRepuestoId());
            d.setNombreRepuesto(datos.getNombreRepuesto());
            if (datos.getOrdenTrabajo() != null && datos.getOrdenTrabajo().getId() != null) {
                ordenRepo.findById(datos.getOrdenTrabajo().getId()).ifPresent(d::setOrdenTrabajo);
            }
            return ResponseEntity.ok((Object) detalleRepo.save(d));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Detalle de repuesto no encontrado")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un detalle de repuesto")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!detalleRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Detalle no encontrado"));
        }
        detalleRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}