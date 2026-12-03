package com.autofix.backend.common;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

public abstract class CrudService<T extends Identificable> {
    protected final JpaRepository<T, Long> repo;

    protected CrudService(JpaRepository<T, Long> repo) {
        this.repo = repo;
    }

    public List<T> listar() {
        return repo.findAll();
    }

    public T buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    public T crear(T entidad) {
        entidad.setId(null);
        return repo.save(entidad);
    }

    public T actualizar(Long id, T entidad) {
        buscar(id);
        entidad.setId(id);
        return repo.save(entidad);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }
}