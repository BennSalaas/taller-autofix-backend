package com.autofix.backend.model;

import com.autofix.backend.common.Identificable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "servicios")
public class Servicio implements Identificable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String nombre;
    @Column(length = 500) private String descripcion;
    @NotNull @PositiveOrZero private Integer precioManoObra;
    @NotNull @Positive private Double tiempoEstimadoHrs;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getPrecioManoObra() { return precioManoObra; }
    public void setPrecioManoObra(Integer precioManoObra) { this.precioManoObra = precioManoObra; }
    public Double getTiempoEstimadoHrs() { return tiempoEstimadoHrs; }
    public void setTiempoEstimadoHrs(Double tiempoEstimadoHrs) { this.tiempoEstimadoHrs = tiempoEstimadoHrs; }
}