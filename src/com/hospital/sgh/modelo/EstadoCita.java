package com.hospital.sgh.modelo;

/**
 * Estados del ciclo de vida de una cita médica.
 *
 * @author Equipo SGH
 */
public enum EstadoCita {
    PROGRAMADA("Programada"),
    ATENDIDA("Atendida"),
    CANCELADA("Cancelada"),
    NO_ASISTIO("No asistió");

    private final String etiqueta;

    EstadoCita(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static EstadoCita desde(String valor) {
        if (valor == null) {
            return PROGRAMADA;
        }
        for (EstadoCita estado : values()) {
            if (estado.name().equalsIgnoreCase(valor.trim()) || estado.etiqueta.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        return PROGRAMADA;
    }
}
