package com.hospital.sgh.modelo;

/**
 * Estados posibles de una cama hospitalaria.
 *
 * @author Equipo SGH
 */
public enum EstadoCama {
    DISPONIBLE("Disponible"),
    OCUPADA("Ocupada"),
    MANTENIMIENTO("Mantenimiento");

    private final String etiqueta;

    EstadoCama(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static EstadoCama desde(String valor) {
        if (valor == null) {
            return DISPONIBLE;
        }
        for (EstadoCama estado : values()) {
            if (estado.name().equalsIgnoreCase(valor.trim()) || estado.etiqueta.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        return DISPONIBLE;
    }
}
