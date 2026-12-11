package com.autofix.backend.controller;

import com.autofix.backend.common.CrudController;
import com.autofix.backend.model.Servicio;
import com.autofix.backend.service.ServicioService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/servicios")
public class ServicioController extends CrudController<Servicio> {
    public ServicioController(ServicioService s) { super(s); }
}
