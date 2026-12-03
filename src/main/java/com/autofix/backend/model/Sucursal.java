package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sucursales")
public class Sucursal implements Identificable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String nombre;
    @NotBlank private String direccion;
    @NotBlank private String comuna;
    private String telefono;
}