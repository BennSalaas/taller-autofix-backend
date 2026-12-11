package com.autofix.backend.controller;

import com.autofix.backend.common.CrudController;
import com.autofix.backend.model.Mecanico;
import com.autofix.backend.service.MecanicoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/mecanicos")
public class MecanicoController extends CrudController<Mecanico> {
    public MecanicoController(MecanicoService s) { super(s); }
}
