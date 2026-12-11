package com.autofix.backend.controller;

import com.autofix.backend.common.CrudController;
import com.autofix.backend.model.Repuesto;
import com.autofix.backend.service.RepuestoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/repuestos")
public class RepuestoController extends CrudController<Repuesto> {
    public RepuestoController(RepuestoService s) { super(s); }
}
