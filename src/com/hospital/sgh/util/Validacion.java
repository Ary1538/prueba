package com.hospital.sgh.util;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Validaciones de entrada reutilizables por las capas de servicio y vista.
 *
 * @author Equipo SGH
 */
public final class Validacion {

    private Validacion() {
    }

    public static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static boolean vacio(String valor) {
        return texto(valor).isEmpty();
    }

    public static void requerido(String valor, String campo) {
        if (vacio(valor)) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" es obligatorio.");
        }
    }

    public static void documento(String valor) {
        String doc = texto(valor);
        if (doc.isEmpty()) {
            throw new ReglaNegocioException("El documento de identidad es obligatorio.");
        }
        if (!doc.matches("\\d{8,12}")) {
            throw new ReglaNegocioException("El documento debe contener entre 8 y 12 dígitos numéricos.");
        }
    }

    public static void email(String valor) {
        String correo = texto(valor);
        if (correo.isEmpty()) {
            return;
        }
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ReglaNegocioException("El correo electrónico no tiene un formato válido.");
        }
    }

    public static void telefono(String valor) {
        String tel = texto(valor);
        if (tel.isEmpty()) {
            return;
        }
        if (!tel.matches("[0-9+()\\- ]{6,20}")) {
            throw new ReglaNegocioException("El teléfono solo admite dígitos, espacios, guiones y paréntesis.");
        }
    }

    public static LocalDate fechaNacimiento(String valor) {
        LocalDate fecha = Fechas.parsearFecha(valor);
        if (fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de nacimiento no puede ser posterior a hoy.");
        }
        if (fecha.isBefore(LocalDate.now().minusYears(120))) {
            throw new ReglaNegocioException("La fecha de nacimiento no es válida.");
        }
        return fecha;
    }

    public static int entero(String valor, String campo, int minimo, int maximo) {
        String limpio = texto(valor);
        if (limpio.isEmpty()) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            int numero = Integer.parseInt(limpio);
            if (numero < minimo || numero > maximo) {
                throw new ReglaNegocioException("El campo \"" + campo + "\" debe estar entre " + minimo + " y " + maximo + ".");
            }
            return numero;
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }

    public static BigDecimal decimal(String valor, String campo, double minimo, double maximo) {
        BigDecimal numero = Dinero.parsear(valor);
        double d = numero.doubleValue();
        if (d < minimo || d > maximo) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe estar entre " + minimo + " y " + maximo + ".");
        }
        return numero;
    }

    public static BigDecimal decimalOpcional(String valor, String campo, double minimo, double maximo) {
        if (vacio(valor)) {
            return null;
        }
        return decimal(valor, campo, minimo, maximo);
    }
}
