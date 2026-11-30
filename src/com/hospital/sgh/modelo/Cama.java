package com.hospital.sgh.modelo;

import java.math.BigDecimal;

/**
 * Cama de hospitalización.
 *
 * @author Equipo SGH
 */
public class Cama {

    private int id;
    private String numero;
    private String piso;
    private String tipo;
    private EstadoCama estado = EstadoCama.DISPONIBLE;
    private BigDecimal costoDia = BigDecimal.ZERO;

    public Cama() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getPiso() {
        return piso;
    }

    public void setPiso(String piso) {
        this.piso = piso;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public EstadoCama getEstado() {
        return estado;
    }

    public void setEstado(EstadoCama estado) {
        this.estado = estado;
    }

    public BigDecimal getCostoDia() {
        return costoDia;
    }

    public void setCostoDia(BigDecimal costoDia) {
        this.costoDia = costoDia;
    }

    @Override
    public String toString() {
        return "Cama " + numero + " · " + tipo;
    }
}
