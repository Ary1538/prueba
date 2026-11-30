package com.hospital.sgh.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Conversión y formato de fechas en español (Perú).
 *
 * @author Equipo SGH
 */
public final class Fechas {

    public static final Locale ES = Locale.forLanguageTag("es-PE");
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", ES);

    private Fechas() {
    }

    public static String fecha(LocalDate valor) {
        return valor == null ? "" : FECHA.format(valor);
    }

    public static String hora(LocalTime valor) {
        return valor == null ? "" : HORA.format(valor);
    }

    public static String fechaHora(LocalDateTime valor) {
        return valor == null ? "" : FECHA_HORA.format(valor);
    }

    public static String fechaLarga(LocalDate valor) {
        if (valor == null) {
            return "";
        }
        String texto = FECHA_LARGA.format(valor);
        return texto.substring(0, 1).toUpperCase(ES) + texto.substring(1);
    }

    public static String diaSemana(LocalDate valor) {
        if (valor == null) {
            return "";
        }
        return valor.getDayOfWeek().getDisplayName(TextStyle.FULL, ES);
    }

    public static LocalDate parsearFecha(String texto) {
        String limpio = Validacion.texto(texto);
        if (limpio.isEmpty()) {
            throw new ReglaNegocioException("La fecha es obligatoria.");
        }
        try {
            return LocalDate.parse(limpio, FECHA);
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException("Formato de fecha inválido. Use dd/MM/yyyy.");
        }
    }

    public static LocalTime parsearHora(String texto) {
        String limpio = Validacion.texto(texto);
        if (limpio.isEmpty()) {
            throw new ReglaNegocioException("La hora es obligatoria.");
        }
        try {
            return LocalTime.parse(limpio, HORA);
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException("Formato de hora inválido. Use HH:mm.");
        }
    }

    public static LocalDate hoy() {
        return LocalDate.now();
    }

    /** Primer día del mes de la fecha indicada. */
    public static LocalDate inicioMes(LocalDate fecha) {
        return fecha.withDayOfMonth(1);
    }

    /** Último día del mes de la fecha indicada. */
    public static LocalDate finMes(LocalDate fecha) {
        return fecha.withDayOfMonth(fecha.lengthOfMonth());
    }

    public static String nombreMes(int mes) {
        return java.time.Month.of(mes).getDisplayName(TextStyle.FULL, ES);
    }
}
