package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "servicios")
public class Servicio implements Identificable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String nombre;
    @Column(length = 500) private String descripcion;
    @NotNull @PositiveOrZero private Integer precioManoObra;
    @NotNull @Positive private Double tiempoEstimadoHrs;
}