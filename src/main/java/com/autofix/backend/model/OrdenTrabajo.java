package com.autofix.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ordenes_trabajo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenTrabajo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String fechaIngreso;

    @Column(nullable = false)
    private String estado; // Pendiente, En Proceso, Listo, Entregado

    private String diagnostico;

    private Integer total;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id")
    private Vehiculo vehiculo;

    private Integer manoObra;
    private Long mecanicoId;
    private Long sucursalId;
    private Long servicioId;
}