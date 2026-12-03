package com.autofix.backend.service;

import com.autofix.backend.common.CrudService;
import com.autofix.backend.model.Repuesto;
import com.autofix.backend.repository.RepuestoRepository;
import org.springframework.stereotype.Service;

@Service
public class RepuestoService extends CrudService<Repuesto> {
    public RepuestoService(RepuestoRepository repo) { super(repo); }
}
