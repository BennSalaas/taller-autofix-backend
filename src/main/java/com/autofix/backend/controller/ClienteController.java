package com.autofix.backend.controller;

import com.autofix.backend.model.Cliente;
import com.autofix.backend.repository.ClienteRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "CRUD completo de clientes del taller")
public class ClienteController {

    private final ClienteRepository clienteRepo;

    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public List<Cliente> listar() {
        return clienteRepo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un cliente por ID")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return clienteRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Cliente no encontrado")));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo cliente")
    public ResponseEntity<Cliente> crear(@RequestBody Cliente cliente) {
        cliente.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteRepo.save(cliente));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un cliente existente")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Cliente datos) {
        return clienteRepo.findById(id).map(c -> {
            c.setRun(datos.getRun());
            c.setNombre(datos.getNombre());
            c.setApellidos(datos.getApellidos());
            c.setCorreo(datos.getCorreo());
            c.setTelefono(datos.getTelefono());
            return ResponseEntity.ok((Object) clienteRepo.save(c));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Cliente no encontrado")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un cliente")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!clienteRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Cliente no encontrado"));
        }
        clienteRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
