package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "repuestos")
public class Repuesto implements Identificable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(unique = true) private String codigo;
    @NotBlank private String nombre;
    private String marca;
    @NotNull @PositiveOrZero private Integer precio;
    @NotNull @PositiveOrZero private Integer stock;
    @NotNull @PositiveOrZero private Integer stockCritico;
}