package com.hospital.sgh.modelo;

import java.math.BigDecimal;

/**
 * Especialidad médica ofrecida por el hospital.
 *
 * @author Equipo SGH
 */
public class Especialidad {

    private int id;
    private String nombre;
    private String descripcion;
    private BigDecimal costoConsulta = BigDecimal.ZERO;

    public Especialidad() {
    }

    public Especialidad(String nombre, BigDecimal costoConsulta) {
        this.nombre = nombre;
        this.costoConsulta = costoConsulta;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getCostoConsulta() {
        return costoConsulta;
    }

    public void setCostoConsulta(BigDecimal costoConsulta) {
        this.costoConsulta = costoConsulta;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
