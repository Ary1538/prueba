package com.hospital.sgh.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Internamiento de un paciente en una cama del hospital.
 *
 * @author Equipo SGH
 */
public class Hospitalizacion {

    private int id;
    private int pacienteId;
    private int camaId;
    private int medicoId;
    private LocalDate fechaIngreso;
    private LocalDate fechaAlta;
    private String motivo;
    private EstadoHospitalizacion estado = EstadoHospitalizacion.ACTIVA;
    private BigDecimal costoDia = BigDecimal.ZERO;
    private String pacienteNombre;
    private String medicoNombre;
    private String camaNumero;

    public Hospitalizacion() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }

    public int getCamaId() {
        return camaId;
    }

    public void setCamaId(int camaId) {
        this.camaId = camaId;
    }

    public int getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(int medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public EstadoHospitalizacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoHospitalizacion estado) {
        this.estado = estado;
    }

    public BigDecimal getCostoDia() {
        return costoDia;
    }

    public void setCostoDia(BigDecimal costoDia) {
        this.costoDia = costoDia;
    }

    public String getPacienteNombre() {
        return pacienteNombre;
    }

    public void setPacienteNombre(String pacienteNombre) {
        this.pacienteNombre = pacienteNombre;
    }

    public String getMedicoNombre() {
        return medicoNombre;
    }

    public void setMedicoNombre(String medicoNombre) {
        this.medicoNombre = medicoNombre;
    }

    public String getCamaNumero() {
        return camaNumero;
    }

    public void setCamaNumero(String camaNumero) {
        this.camaNumero = camaNumero;
    }

    /** Días de estancia (mínimo 1 para el cálculo de la factura). */
    public long getDias() {
        if (fechaIngreso == null) {
            return 0;
        }
        LocalDate fin = fechaAlta == null ? LocalDate.now() : fechaAlta;
        long dias = ChronoUnit.DAYS.between(fechaIngreso, fin);
        return Math.max(dias, 1);
    }

    public BigDecimal getCostoEstimado() {
        return costoDia == null ? BigDecimal.ZERO : costoDia.multiply(BigDecimal.valueOf(getDias()));
    }
}
