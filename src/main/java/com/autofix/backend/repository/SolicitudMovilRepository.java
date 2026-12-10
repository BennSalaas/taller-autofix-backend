package com.autofix.backend.repository;

import com.autofix.backend.model.SolicitudMovil;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SolicitudMovilRepository extends JpaRepository<SolicitudMovil, Long> {
    List<SolicitudMovil> findByUsernameOrderByIdDesc(String username);
    Optional<SolicitudMovil> findByOrdenId(Long ordenId);
}