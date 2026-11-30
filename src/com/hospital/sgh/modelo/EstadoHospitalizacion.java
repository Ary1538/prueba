package com.hospital.sgh.modelo;

/**
 * Estado de una hospitalización.
 *
 * @author Equipo SGH
 */
public enum EstadoHospitalizacion {
    ACTIVA("Activa"),
    ALTA("Alta"),
    ANULADA("Anulada");

    private final String etiqueta;

    EstadoHospitalizacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static EstadoHospitalizacion desde(String valor) {
        if (valor == null) {
            return ACTIVA;
        }
        for (EstadoHospitalizacion estado : values()) {
            if (estado.name().equalsIgnoreCase(valor.trim()) || estado.etiqueta.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        return ACTIVA;
    }
}
