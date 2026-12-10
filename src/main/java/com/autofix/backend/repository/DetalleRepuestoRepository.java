package com.autofix.backend.repository;

import com.autofix.backend.model.DetalleRepuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleRepuestoRepository extends JpaRepository<DetalleRepuesto, Long> {
    List<DetalleRepuesto> findByOrdenTrabajoId(Long ordenTrabajoId);
    List<DetalleRepuesto> findByOrdenTrabajoVehiculoClienteId(Long clienteId);
}