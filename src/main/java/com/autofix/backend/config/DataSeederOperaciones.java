package com.autofix.backend.config;

import com.autofix.backend.model.*;
import com.autofix.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeederOperaciones implements CommandLineRunner {

    private final ClienteRepository clienteRepo;
    private final VehiculoRepository vehiculoRepo;
    private final OrdenTrabajoRepository ordenRepo;
    private final DetalleRepuestoRepository detalleRepo;

    @Override
    public void run(String... args) {
        if (clienteRepo.count() > 0) return;

        Cliente c1 = clienteRepo.save(Cliente.builder()
                .run("18.456.789-2").nombre("Camila").apellidos("Soto Morales")
                .correo("camila.soto@email.cl").telefono("+56 9 8765 4321").build());

        Cliente c2 = clienteRepo.save(Cliente.builder()
                .run("16.234.567-8").nombre("Matías").apellidos("Rojas Muñoz")
                .correo("matias.rojas@email.cl").telefono("+56 9 7654 3210").build());

        Vehiculo v1 = vehiculoRepo.save(Vehiculo.builder()
                .patente("ABCD-12").marca("Toyota").modelo("Yaris").anio(2021).kilometraje(45200)
                .cliente(c1).build());

        Vehiculo v2 = vehiculoRepo.save(Vehiculo.builder()
                .patente("FGHI-34").marca("Hyundai").modelo("Tucson").anio(2019).kilometraje(78900)
                .cliente(c2).build());

        OrdenTrabajo ot1 = ordenRepo.save(OrdenTrabajo.builder()
                .codigo("OT-1001").fechaIngreso(LocalDate.now().toString()).estado("En Proceso")
                .diagnostico("Mantención preventiva 45.000 km y revisión de frenos delanteros")
                .total(85000).vehiculo(v1).mecanicoId(1L).sucursalId(1L).servicioId(1L).build());

        OrdenTrabajo ot2 = ordenRepo.save(OrdenTrabajo.builder()
                .codigo("OT-1002").fechaIngreso(LocalDate.now().minusDays(1).toString()).estado("Listo")
                .diagnostico("Cambio de kit de embrague y alineación")
                .total(240000).vehiculo(v2).mecanicoId(2L).sucursalId(1L).servicioId(2L).build());

        detalleRepo.save(DetalleRepuesto.builder()
                .cantidad(1).precioUnitario(35000).ordenTrabajo(ot1)
                .repuestoId(1L).nombreRepuesto("Pastillas de Freno Cerámicas").build());

        detalleRepo.save(DetalleRepuesto.builder()
                .cantidad(1).precioUnitario(15000).ordenTrabajo(ot1)
                .repuestoId(2L).nombreRepuesto("Filtro de Aceite Original").build());
    }
}
