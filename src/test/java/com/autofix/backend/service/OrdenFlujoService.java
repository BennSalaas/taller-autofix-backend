package com.autofix.backend.service;

import com.autofix.backend.model.DetalleRepuesto;
import com.autofix.backend.model.OrdenTrabajo;
import com.autofix.backend.model.SolicitudMovil;
import com.autofix.backend.model.Vehiculo;
import com.autofix.backend.repository.DetalleRepuestoRepository;
import com.autofix.backend.repository.OrdenTrabajoRepository;
import com.autofix.backend.repository.RepuestoRepository;
import com.autofix.backend.repository.ServicioRepository;
import com.autofix.backend.repository.SolicitudMovilRepository;
import com.autofix.backend.repository.UsuarioRepository;
import com.autofix.backend.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OrdenFlujoService {
    private final OrdenTrabajoRepository ordenRepo;
    private final DetalleRepuestoRepository detalleRepo;
    private final UsuarioRepository usuarioRepo;
    private final ServicioRepository servicioRepo;
    private final RepuestoRepository repuestoRepo;
    private final SolicitudMovilRepository solicitudRepo;
    private final VehiculoRepository vehiculoRepo;

    public OrdenFlujoService(OrdenTrabajoRepository ordenRepo, DetalleRepuestoRepository detalleRepo,
                             UsuarioRepository usuarioRepo, ServicioRepository servicioRepo,
                             RepuestoRepository repuestoRepo, SolicitudMovilRepository solicitudRepo,
                             VehiculoRepository vehiculoRepo) {
        this.ordenRepo = ordenRepo;
        this.detalleRepo = detalleRepo;
        this.usuarioRepo = usuarioRepo;
        this.servicioRepo = servicioRepo;
        this.repuestoRepo = repuestoRepo;
        this.solicitudRepo = solicitudRepo;
        this.vehiculoRepo = vehiculoRepo;
    }

    public record Linea(Long id, String nombre, Integer cantidad, Integer precioUnitario, Integer subtotal) {}

    public record OrdenDetalle(Long id, String codigo, String fechaIngreso, String estado, String diagnostico,
                               String vehiculo, String servicio, Integer manoObra, Integer totalRepuestos,
                               Integer total, List<Linea> repuestos) {}

    public record NuevoRepuesto(Long repuestoId, String nombre, Integer cantidad, Integer precioUnitario) {}

    public record ManoObra(Integer monto) {}

    public record Pago(String numeroTarjeta) {}

    public record RepuestoOpcion(Long id, String nombre, Integer precio) {}

    public List<RepuestoOpcion> catalogo() {
        return repuestoRepo.findAll().stream()
                .map(r -> new RepuestoOpcion(r.getId(), r.getNombre(), r.getPrecio()))
                .toList();
    }

    public OrdenDetalle verOrden(Long id, String username, boolean admin) {
        OrdenTrabajo o = ordenDelMecanico(id, username, admin);
        if (o.getManoObra() == null && o.getServicioId() != null) {
            servicioRepo.findById(o.getServicioId()).ifPresent(s -> o.setManoObra(s.getPrecioManoObra()));
            recalcular(o);
        }
        return aDetalle(o);
    }

    public OrdenDetalle agregarRepuesto(Long id, NuevoRepuesto r, String username, boolean admin) {
        OrdenTrabajo o = ordenDelMecanico(id, username, admin);
        bloquearSiPagada(o);
        if (r.nombre() == null || r.nombre().isBlank() || r.cantidad() == null || r.cantidad() < 1
                || r.precioUnitario() == null || r.precioUnitario() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre, cantidad y precio son obligatorios");
        }
        detalleRepo.save(DetalleRepuesto.builder()
                .ordenTrabajo(o)
                .repuestoId(r.repuestoId() != null ? r.repuestoId() : 0L)
                .nombreRepuesto(r.nombre().trim())
                .cantidad(r.cantidad())
                .precioUnitario(r.precioUnitario())
                .build());
        recalcular(o);
        return aDetalle(o);
    }

    public OrdenDetalle quitarRepuesto(Long id, Long detalleId, String username, boolean admin) {
        OrdenTrabajo o = ordenDelMecanico(id, username, admin);
        bloquearSiPagada(o);
        detalleRepo.findById(detalleId)
                .filter(d -> d.getOrdenTrabajo().getId().equals(id))
                .ifPresent(detalleRepo::delete);
        recalcular(o);
        return aDetalle(o);
    }

    public OrdenDetalle actualizarManoObra(Long id, ManoObra m, String username, boolean admin) {
        OrdenTrabajo o = ordenDelMecanico(id, username, admin);
        bloquearSiPagada(o);
        if (m.monto() == null || m.monto() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Monto inválido");
        }
        o.setManoObra(m.monto());
        recalcular(o);
        return aDetalle(o);
    }

    public SolicitudMovil aceptarSolicitud(Long id, String username) {
        SolicitudMovil s = solicitudRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
        if (!"Pendiente".equals(s.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya fue tomada");
        }
        Long mecanicoId = usuarioRepo.findByUsername(username).map(u -> u.getMecanicoId()).orElse(null);
        if (mecanicoId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu usuario no está vinculado a un mecánico");
        }
        if (s.getCliente() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud no tiene un cliente asociado");
        }
        Vehiculo v = vehiculoRepo.findByPatente(s.getPatenteVehiculo()).orElseGet(() -> {
            Vehiculo nuevo = new Vehiculo();
            nuevo.setPatente(s.getPatenteVehiculo());
            nuevo.setMarca("Por definir");
            nuevo.setModelo("Por definir");
            nuevo.setCliente(s.getCliente());
            return vehiculoRepo.save(nuevo);
        });
        if (!v.getCliente().getId().equals(s.getCliente().getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La patente pertenece a otro cliente");
        }
        OrdenTrabajo o = ordenRepo.save(OrdenTrabajo.builder()
                .codigo("OT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .fechaIngreso(LocalDate.now().toString())
                .estado("En Proceso")
                .diagnostico(s.getDescripcion())
                .total(0)
                .vehiculo(v)
                .mecanicoId(mecanicoId)
                .servicioId(s.getServicioId())
                .build());
        s.setMecanicoId(mecanicoId);
        s.setOrdenId(o.getId());
        s.setEstado("En camino");
        return solicitudRepo.save(s);
    }

    public List<OrdenDetalle> misOrdenes(String username) {
        Long clienteId = clienteDe(username);
        if (clienteId == null) return List.of();
        return ordenRepo.findByVehiculoClienteIdOrderByIdDesc(clienteId).stream().map(this::aDetalle).toList();
    }

    public OrdenDetalle pagar(Long id, Pago pago, String username) {
        OrdenTrabajo o = ordenRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
        Long clienteId = clienteDe(username);
        if (clienteId == null || o.getVehiculo() == null || o.getVehiculo().getCliente() == null
                || !clienteId.equals(o.getVehiculo().getCliente().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta orden no es tuya");
        }
        bloquearSiPagada(o);
        if (!"Listo".equals(o.getEstado()) && !"Entregado".equals(o.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La orden aún no está lista para pago");
        }
        String tarjeta = pago.numeroTarjeta() == null ? "" : pago.numeroTarjeta().replaceAll("\\D", "");
        if (tarjeta.length() < 13 || tarjeta.length() > 19) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Número de tarjeta inválido");
        }
        if (tarjeta.endsWith("0")) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Pago rechazado por el banco");
        }
        o.setEstado("Pagada");
        ordenRepo.save(o);
        solicitudRepo.findByOrdenId(o.getId()).ifPresent(s -> {
            s.setEstado("Atendida");
            solicitudRepo.save(s);
        });
        return aDetalle(o);
    }

    public int calcularTotal(Integer manoObra, List<DetalleRepuesto> detalles) {
        int repuestos = detalles.stream().mapToInt(d -> d.getCantidad() * d.getPrecioUnitario()).sum();
        return (manoObra == null ? 0 : manoObra) + repuestos;
    }

    private OrdenTrabajo ordenDelMecanico(Long id, String username, boolean admin) {
        OrdenTrabajo o = ordenRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
        Long mecanicoId = usuarioRepo.findByUsername(username).map(u -> u.getMecanicoId()).orElse(null);
        if (!admin && (mecanicoId == null || !Objects.equals(o.getMecanicoId(), mecanicoId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta orden no está asignada a ti");
        }
        return o;
    }

    private Long clienteDe(String username) {
        return usuarioRepo.findByUsername(username)
                .map(u -> u.getCliente() == null ? null : u.getCliente().getId())
                .orElse(null);
    }

    private void bloquearSiPagada(OrdenTrabajo o) {
        if ("Pagada".equals(o.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La orden ya fue pagada");
        }
    }

    private void recalcular(OrdenTrabajo o) {
        o.setTotal(calcularTotal(o.getManoObra(), detalleRepo.findByOrdenTrabajoId(o.getId())));
        ordenRepo.save(o);
    }

    private OrdenDetalle aDetalle(OrdenTrabajo o) {
        List<Linea> lineas = detalleRepo.findByOrdenTrabajoId(o.getId()).stream()
                .map(d -> new Linea(
                        d.getId(),
                        d.getNombreRepuesto() != null ? d.getNombreRepuesto() : "Repuesto #" + d.getRepuestoId(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getCantidad() * d.getPrecioUnitario()))
                .toList();
        int totalRepuestos = lineas.stream().mapToInt(Linea::subtotal).sum();
        String servicio = o.getServicioId() == null ? null
                : servicioRepo.findById(o.getServicioId()).map(s -> s.getNombre()).orElse(null);
        String vehiculo = o.getVehiculo() == null ? null
                : o.getVehiculo().getPatente() + " · " + o.getVehiculo().getMarca() + " " + o.getVehiculo().getModelo();
        return new OrdenDetalle(o.getId(), o.getCodigo(), o.getFechaIngreso(), o.getEstado(), o.getDiagnostico(),
                vehiculo, servicio, o.getManoObra() == null ? 0 : o.getManoObra(), totalRepuestos,
                o.getTotal() == null ? 0 : o.getTotal(), lineas);
    }
}