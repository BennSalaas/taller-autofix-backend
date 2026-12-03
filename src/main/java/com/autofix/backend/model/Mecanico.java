package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRun() { return run; }
    public void setRun(String run) { this.run = run; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}