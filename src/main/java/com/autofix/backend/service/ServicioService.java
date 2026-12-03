package com.autofix.backend.service;

import com.autofix.backend.common.CrudService;
import com.autofix.backend.model.Servicio;
import com.autofix.backend.repository.ServicioRepository;
import org.springframework.stereotype.Service;

@Service
public class ServicioService extends CrudService<Servicio> {
    public ServicioService(ServicioRepository repo) { super(repo); }
}
