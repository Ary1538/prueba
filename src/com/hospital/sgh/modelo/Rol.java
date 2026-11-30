package com.hospital.sgh.modelo;

/**
 * Roles de usuario soportados por el sistema.
 *
 * @author Equipo SGH
 */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    RECEPCION("Recepción"),
    MEDICO("Médico"),
    FARMACIA("Farmacia");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static Rol desde(String valor) {
        if (valor == null) {
            return RECEPCION;
        }
        for (Rol rol : values()) {
            if (rol.name().equalsIgnoreCase(valor.trim()) || rol.etiqueta.equalsIgnoreCase(valor.trim())) {
                return rol;
            }
        }
        return RECEPCION;
    }
}
