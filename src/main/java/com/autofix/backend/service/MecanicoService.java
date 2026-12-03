package com.autofix.backend.service;

import com.autofix.backend.common.CrudService;
import com.autofix.backend.model.Mecanico;
import com.autofix.backend.repository.MecanicoRepository;
import org.springframework.stereotype.Service;

@Service
public class MecanicoService extends CrudService<Mecanico> {
    public MecanicoService(MecanicoRepository repo) { super(repo); }
}
