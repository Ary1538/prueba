package com.hospital.sgh.modelo;

/**
 * Origen del servicio facturado.
 *
 * @author Equipo SGH
 */
public enum TipoFactura {
    CONSULTA("Consulta externa"),
    HOSPITALIZACION("Hospitalización"),
    FARMACIA("Farmacia");

    private final String etiqueta;

    TipoFactura(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static TipoFactura desde(String valor) {
        if (valor == null) {
            return CONSULTA;
        }
        for (TipoFactura tipo : values()) {
            if (tipo.name().equalsIgnoreCase(valor.trim()) || tipo.etiqueta.equalsIgnoreCase(valor.trim())) {
                return tipo;
            }
        }
        return CONSULTA;
    }
}
