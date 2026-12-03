package com.autofix.backend.service;

import com.autofix.backend.common.CrudService;
import com.autofix.backend.model.Sucursal;
import com.autofix.backend.repository.SucursalRepository;
import org.springframework.stereotype.Service;

@Service
public class SucursalService extends CrudService<Sucursal> {
    public SucursalService(SucursalRepository repo) { super(repo); }
}
