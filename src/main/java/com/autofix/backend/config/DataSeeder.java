package com.autofix.backend.config;

import com.autofix.backend.model.Repuesto;
import com.autofix.backend.model.Servicio;
import com.autofix.backend.model.Sucursal;
import com.autofix.backend.model.Usuario;
import com.autofix.backend.repository.RepuestoRepository;
import com.autofix.backend.repository.ServicioRepository;
import com.autofix.backend.repository.SucursalRepository;
import com.autofix.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.autofix.backend.model.Mecanico;
import com.autofix.backend.repository.MecanicoRepository;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final SucursalRepository sucursales;
    private final ServicioRepository servicios;
    private final RepuestoRepository repuestos;
    private final PasswordEncoder encoder;
    private final String adminUser;
    private final String adminPassword;
    private final MecanicoRepository mecanicos;

    public DataSeeder(UsuarioRepository usuarios, SucursalRepository sucursales, ServicioRepository servicios,
                      RepuestoRepository repuestos, MecanicoRepository mecanicos, PasswordEncoder encoder,
                      @Value("${app.admin.user}") String adminUser,
                      @Value("${app.admin.password}") String adminPassword) {
        this.usuarios = usuarios;
        this.sucursales = sucursales;
        this.servicios = servicios;
        this.repuestos = repuestos;
        this.mecanicos = mecanicos;
        this.encoder = encoder;
        this.adminUser = adminUser;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!usuarios.existsByUsername(adminUser)) {
            usuarios.save(Usuario.builder()
                    .username(adminUser)
                    .password(encoder.encode(adminPassword))
                    .rol("ADMIN")
                    .build());
        }
        if (!usuarios.existsByUsername("mecanico")) {
            usuarios.save(Usuario.builder()
                    .username("mecanico")
                    .password(encoder.encode("mecanico123"))
                    .rol("MECANICO")
                    .build());
        }
        usuarios.findByUsername("mecanico").ifPresent(u -> {
            if (u.getMecanicoId() == null) {
                Mecanico m = mecanicos.findAll().stream().findFirst().orElseGet(() -> {
                    Mecanico nuevo = new Mecanico();
                    nuevo.setRun("11111111-1");
                    nuevo.setNombre("Mecánico Demo");
                    nuevo.setEspecialidad("Mecánica general");
                    nuevo.setCorreo("mecanico@autofix.cl");
                    nuevo.setActivo(true);
                    return mecanicos.save(nuevo);
                });
                u.setMecanicoId(m.getId());
                usuarios.save(u);
            }
        });
        if (sucursales.count() == 0) {
            sucursales.save(sucursal("AutoFix Puente Alto", "Av. Concha y Toro 1234", "Puente Alto"));
            sucursales.save(sucursal("AutoFix La Florida", "Av. Vicuña Mackenna 5678", "La Florida"));
        }
        if (servicios.count() == 0) {
            servicios.save(servicio("Mantención preventiva", "Cambio de aceite, filtros y revisión general.", 35000, 2.0));
            servicios.save(servicio("Cambio de pastillas de freno", "Reemplazo de pastillas y revisión de discos.", 28000, 1.5));
            servicios.save(servicio("Diagnóstico computarizado", "Escaneo OBD-II multimarca.", 20000, 1.0));
            servicios.save(servicio("Alineación y balanceo", "Alineación computarizada y balanceo de ruedas.", 30000, 1.5));
        }
        if (repuestos.count() == 0) {
            repuestos.save(repuesto("FR-001", "Pastillas de freno delanteras", "Bosch", 32000, 25));
            repuestos.save(repuesto("AC-001", "Aceite sintético 5W-30 4L", "Mobil 1", 45000, 40));
            repuestos.save(repuesto("BA-001", "Batería 12V 60Ah", "Valeo", 78000, 12));
            repuestos.save(repuesto("FI-001", "Filtro de aceite", "Mann-Filter", 9000, 60));
        }
    }

    private Sucursal sucursal(String nombre, String direccion, String comuna) {
        Sucursal s = new Sucursal();
        s.setNombre(nombre);
        s.setDireccion(direccion);
        s.setComuna(comuna);
        return s;
    }

    private Servicio servicio(String nombre, String descripcion, int precio, double horas) {
        Servicio s = new Servicio();
        s.setNombre(nombre);
        s.setDescripcion(descripcion);
        s.setPrecioManoObra(precio);
        s.setTiempoEstimadoHrs(horas);
        return s;
    }

    private Repuesto repuesto(String codigo, String nombre, String marca, int precio, int stock) {
        Repuesto r = new Repuesto();
        r.setCodigo(codigo);
        r.setNombre(nombre);
        r.setMarca(marca);
        r.setPrecio(precio);
        r.setStock(stock);
        r.setStockCritico(5);
        return r;
    }
}