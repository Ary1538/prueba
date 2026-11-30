package com.hospital.sgh.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Medicamento del almacén de farmacia.
 *
 * @author Equipo SGH
 */
public class Medicamento {

    private int id;
    private String codigo;
    private String nombre;
    private String presentacion;
    private String laboratorio;
    private BigDecimal precio = BigDecimal.ZERO;
    private int stock;
    private int stockMinimo;
    private LocalDate vencimiento;

    public Medicamento() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public String getLaboratorio() {
        return laboratorio;
    }

    public void setLaboratorio(String laboratorio) {
        this.laboratorio = laboratorio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public LocalDate getVencimiento() {
        return vencimiento;
    }

    public void setVencimiento(LocalDate vencimiento) {
        this.vencimiento = vencimiento;
    }

    public boolean isStockBajo() {
        return stock <= stockMinimo;
    }

    /** Días restantes hasta el vencimiento (negativo si ya venció). */
    public long getDiasParaVencer() {
        if (vencimiento == null) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), vencimiento);
    }

    public boolean isPorVencer() {
        return getDiasParaVencer() <= 60;
    }

    @Override
    public String toString() {
        return nombre + " (" + presentacion + ")";
    }
}
