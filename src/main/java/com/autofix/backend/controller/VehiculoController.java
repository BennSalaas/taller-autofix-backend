package com.autofix.backend.controller;

import com.autofix.backend.model.Cliente;
import com.autofix.backend.model.Vehiculo;
import com.autofix.backend.repository.ClienteRepository;
import com.autofix.backend.repository.VehiculoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vehiculos")
@RequiredArgsConstructor
@Tag(name = "Vehículos", description = "CRUD completo de vehículos asociados a clientes")
public class VehiculoController {

    private final VehiculoRepository vehiculoRepo;
    private final ClienteRepository clienteRepo;

    @GetMapping
    @Operation(summary = "Listar todos los vehículos")
    public List<Vehiculo> listar() {
        return vehiculoRepo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener vehículo por ID")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return vehiculoRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Vehículo no encontrado")));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo vehículo")
    public ResponseEntity<?> crear(@RequestBody Vehiculo vehiculo) {
        if (vehiculo.getCliente() == null || vehiculo.getCliente().getId() == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe indicar un cliente válido"));
        }
        Cliente cliente = clienteRepo.findById(vehiculo.getCliente().getId()).orElse(null);
        if (cliente == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El cliente indicado no existe"));
        }
        vehiculo.setId(null);
        vehiculo.setCliente(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoRepo.save(vehiculo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un vehículo")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Vehiculo datos) {
        return vehiculoRepo.findById(id).map(v -> {
            v.setPatente(datos.getPatente());
            v.setMarca(datos.getMarca());
            v.setModelo(datos.getModelo());
            v.setAnio(datos.getAnio());
            v.setKilometraje(datos.getKilometraje());
            if (datos.getCliente() != null && datos.getCliente().getId() != null) {
                clienteRepo.findById(datos.getCliente().getId()).ifPresent(v::setCliente);
            }
            return ResponseEntity.ok((Object) vehiculoRepo.save(v));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Vehículo no encontrado")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un vehículo")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!vehiculoRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Vehículo no encontrado"));
        }
        vehiculoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
