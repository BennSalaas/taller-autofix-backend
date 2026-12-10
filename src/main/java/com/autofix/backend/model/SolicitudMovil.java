package com.autofix.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "solicitudes_movil")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudMovil {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fecha;

    @Column(nullable = false)
    private String estado;

    @Column(nullable = false)
    private String patenteVehiculo;

    @Column(nullable = false)
    private String direccion;

    @Column(nullable = false, length = 500)
    private String descripcion;

    private Long servicioId;

    private Long mecanicoId;

    private Long ordenId;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    private String username;
}