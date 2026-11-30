package com.hospital.sgh.modelo;

/**
 * Estado de una factura emitida.
 *
 * @author Equipo SGH
 */
public enum EstadoFactura {
    PENDIENTE("Pendiente"),
    PAGADA("Pagada"),
    ANULADA("Anulada");

    private final String etiqueta;

    EstadoFactura(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static EstadoFactura desde(String valor) {
        if (valor == null) {
            return PENDIENTE;
        }
        for (EstadoFactura estado : values()) {
            if (estado.name().equalsIgnoreCase(valor.trim()) || estado.etiqueta.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        return PENDIENTE;
    }
}
