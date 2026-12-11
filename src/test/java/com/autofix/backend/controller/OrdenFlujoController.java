package com.autofix.backend.controller;

import com.autofix.backend.model.SolicitudMovil;
import com.autofix.backend.service.OrdenFlujoService;
import com.autofix.backend.service.OrdenFlujoService.ManoObra;
import com.autofix.backend.service.OrdenFlujoService.NuevoRepuesto;
import com.autofix.backend.service.OrdenFlujoService.OrdenDetalle;
import com.autofix.backend.service.OrdenFlujoService.Pago;
import com.autofix.backend.service.OrdenFlujoService.RepuestoOpcion;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OrdenFlujoController {
    private final OrdenFlujoService servicio;

    public OrdenFlujoController(OrdenFlujoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/mecanico/repuestos")
    public List<RepuestoOpcion> catalogo() {
        return servicio.catalogo();
    }

    @GetMapping("/mecanico/ordenes/{id}")
    public OrdenDetalle verOrden(@PathVariable Long id, Authentication auth) {
        return servicio.verOrden(id, auth.getName(), esAdmin(auth));
    }

    @PostMapping("/mecanico/ordenes/{id}/repuestos")
    public OrdenDetalle agregarRepuesto(@PathVariable Long id, @RequestBody NuevoRepuesto r, Authentication auth) {
        return servicio.agregarRepuesto(id, r, auth.getName(), esAdmin(auth));
    }

    @DeleteMapping("/mecanico/ordenes/{id}/repuestos/{detalleId}")
    public OrdenDetalle quitarRepuesto(@PathVariable Long id, @PathVariable Long detalleId, Authentication auth) {
        return servicio.quitarRepuesto(id, detalleId, auth.getName(), esAdmin(auth));
    }

    @PutMapping("/mecanico/ordenes/{id}/mano-obra")
    public OrdenDetalle manoObra(@PathVariable Long id, @RequestBody ManoObra m, Authentication auth) {
        return servicio.actualizarManoObra(id, m, auth.getName(), esAdmin(auth));
    }

    @PostMapping("/mecanico/solicitudes/{id}/aceptar")
    public SolicitudMovil aceptar(@PathVariable Long id, Authentication auth) {
        return servicio.aceptarSolicitud(id, auth.getName());
    }

    @GetMapping("/cliente/ordenes")
    public List<OrdenDetalle> misOrdenes(Authentication auth) {
        return servicio.misOrdenes(auth.getName());
    }

    @PostMapping("/cliente/ordenes/{id}/pagar")
    public OrdenDetalle pagar(@PathVariable Long id, @RequestBody Pago pago, Authentication auth) {
        return servicio.pagar(id, pago, auth.getName());
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}