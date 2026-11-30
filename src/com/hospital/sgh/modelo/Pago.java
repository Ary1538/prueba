package com.hospital.sgh.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago (parcial o total) aplicado a una factura.
 *
 * @author Equipo SGH
 */
public class Pago {

    private int id;
    private int facturaId;
    private LocalDateTime fecha = LocalDateTime.now();
    private BigDecimal monto = BigDecimal.ZERO;
    private String metodo = "Efectivo";
    private String referencia;

    public Pago() {
    }

    public Pago(int facturaId, BigDecimal monto, String metodo) {
        this.facturaId = facturaId;
        this.monto = monto;
        this.metodo = metodo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(int facturaId) {
        this.facturaId = facturaId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    @Override
    public String toString() {
        return metodo + " · " + monto;
    }
}
