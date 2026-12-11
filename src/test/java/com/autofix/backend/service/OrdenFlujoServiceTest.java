package com.autofix.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.autofix.backend.model.Cliente;
import com.autofix.backend.model.DetalleRepuesto;
import com.autofix.backend.model.OrdenTrabajo;
import com.autofix.backend.model.Usuario;
import com.autofix.backend.model.Vehiculo;
import com.autofix.backend.repository.OrdenTrabajoRepository;
import com.autofix.backend.repository.UsuarioRepository;
import com.autofix.backend.service.OrdenFlujoService.Pago;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class OrdenFlujoServiceTest {

    @Mock
    private OrdenTrabajoRepository ordenRepo;

    @Mock
    private UsuarioRepository usuarioRepo;

    @Mock
    private com.autofix.backend.repository.DetalleRepuestoRepository detalleRepo;

    @Mock
    private com.autofix.backend.repository.ServicioRepository servicioRepo;

    @Mock
    private com.autofix.backend.repository.RepuestoRepository repuestoRepo;

    @Mock
    private com.autofix.backend.repository.SolicitudMovilRepository solicitudRepo;

    @Mock
    private com.autofix.backend.repository.VehiculoRepository vehiculoRepo;

    @InjectMocks
    private OrdenFlujoService service;

    private OrdenTrabajo orden(String estado, Long clienteId) {
        Cliente c = Cliente.builder().id(clienteId).build();
        Vehiculo v = Vehiculo.builder().patente("AB1234").marca("Toyota").modelo("Yaris").cliente(c).build();
        return OrdenTrabajo.builder().id(1L).estado(estado).vehiculo(v).total(0).build();
    }

    private Usuario usuario(Long clienteId) {
        return Usuario.builder().username("ana").cliente(Cliente.builder().id(clienteId).build()).build();
    }

    private DetalleRepuesto detalle(int cantidad, int precio) {
        return DetalleRepuesto.builder().cantidad(cantidad).precioUnitario(precio).build();
    }

    private HttpStatus pagarYObtenerEstado(OrdenTrabajo o, Long clienteUsuario, String tarjeta) {
        when(ordenRepo.findById(1L)).thenReturn(Optional.of(o));
        when(usuarioRepo.findByUsername("ana")).thenReturn(Optional.of(usuario(clienteUsuario)));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.pagar(1L, new Pago(tarjeta), "ana"));
        return HttpStatus.valueOf(ex.getStatusCode().value());
    }

    @Test
    void calculaTotalConManoObraYRepuestos() {
        int total = service.calcularTotal(5000, List.of(detalle(2, 1000), detalle(1, 3000)));
        assertEquals(10000, total);
    }

    @Test
    void calculaTotalSinManoObra() {
        assertEquals(4000, service.calcularTotal(null, List.of(detalle(4, 1000))));
    }

    @Test
    void rechazaTarjetaInvalida() {
        assertEquals(HttpStatus.BAD_REQUEST, pagarYObtenerEstado(orden("Listo", 7L), 7L, "123"));
    }

    @Test
    void rechazaTarjetaTerminadaEnCero() {
        assertEquals(HttpStatus.PAYMENT_REQUIRED, pagarYObtenerEstado(orden("Listo", 7L), 7L, "4111111111111110"));
    }

    @Test
    void rechazaOrdenAjena() {
        assertEquals(HttpStatus.FORBIDDEN, pagarYObtenerEstado(orden("Listo", 7L), 8L, "4111111111111111"));
    }

    @Test
    void rechazaOrdenYaPagada() {
        assertEquals(HttpStatus.CONFLICT, pagarYObtenerEstado(orden("Pagada", 7L), 7L, "4111111111111111"));
    }

    @Test
    void pagoExitosoMarcaOrdenComoPagada() {
        OrdenTrabajo o = orden("Listo", 7L);
        when(ordenRepo.findById(1L)).thenReturn(Optional.of(o));
        when(usuarioRepo.findByUsername("ana")).thenReturn(Optional.of(usuario(7L)));
        OrdenFlujoService.OrdenDetalle r = service.pagar(1L, new Pago("4111111111111111"), "ana");
        assertEquals("Pagada", r.estado());
    }
}