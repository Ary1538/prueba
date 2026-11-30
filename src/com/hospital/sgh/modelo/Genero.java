package com.hospital.sgh.modelo;

/**
 * Género registrado en la ficha del paciente.
 *
 * @author Equipo SGH
 */
public enum Genero {
    MASCULINO("Masculino"),
    FEMENINO("Femenino"),
    OTRO("Otro");

    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static Genero desde(String valor) {
        if (valor == null) {
            return OTRO;
        }
        for (Genero genero : values()) {
            if (genero.name().equalsIgnoreCase(valor.trim()) || genero.etiqueta.equalsIgnoreCase(valor.trim())) {
                return genero;
            }
        }
        return OTRO;
    }
}
