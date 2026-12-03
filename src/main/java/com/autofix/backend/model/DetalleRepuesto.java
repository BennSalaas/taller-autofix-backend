package com.autofix.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "detalle_repuestos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleRepuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false)
    private Integer precioUnitario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_trabajo_id")
    private OrdenTrabajo ordenTrabajo;

    @Column(nullable = false)
    private Long repuestoId;

    private String nombreRepuesto;
}
