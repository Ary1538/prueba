package com.hospital.sgh.util;

/**
 * Error de negocio controlado: su mensaje se muestra directamente al usuario.
 *
 * @author Equipo SGH
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
