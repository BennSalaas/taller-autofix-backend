package com.autofix.backend.controller;

import com.autofix.backend.common.CrudController;
import com.autofix.backend.model.Sucursal;
import com.autofix.backend.service.SucursalService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sucursales")
public class SucursalController extends CrudController<Sucursal> {
    public SucursalController(SucursalService s) { super(s); }
}
