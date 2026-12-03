package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mecanicos")
public class Mecanico implements Identificable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(unique = true) private String run;
    @NotBlank private String nombre;
    @NotBlank private String especialidad;
    @NotBlank @Email private String correo;
    @NotNull private Boolean activo = true;
}