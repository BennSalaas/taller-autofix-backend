package com.autofix.backend.repository;

import com.autofix.backend.model.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Long> {
    List<OrdenTrabajo> findByMecanicoIdOrderByIdDesc(Long mecanicoId);
    List<OrdenTrabajo> findByVehiculoClienteIdOrderByIdDesc(Long clienteId);
}