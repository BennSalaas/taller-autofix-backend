package com.autofix.backend.common;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

public abstract class CrudController<T extends Identificable> {
    private final CrudService<T> service;

    protected CrudController(CrudService<T> service) {
        this.service = service;
    }

    @GetMapping
    public List<T> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public T buscar(@PathVariable("id") Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public T crear(@Valid @RequestBody T entidad) { return service.crear(entidad); }

    @PutMapping("/{id}")
    public T actualizar(@PathVariable("id") Long id, @Valid @RequestBody T entidad) {
        return service.actualizar(id, entidad);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") Long id) { service.eliminar(id); }
}