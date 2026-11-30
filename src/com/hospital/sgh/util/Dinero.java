package com.hospital.sgh.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Operaciones y formato monetario (Soles peruanos).
 *
 * @author Equipo SGH
 */
public final class Dinero {

    /** Impuesto General a las Ventas aplicado a los servicios. */
    public static final BigDecimal IGV = new BigDecimal("0.18");

    private static final Locale PERU = Locale.forLanguageTag("es-PE");

    private Dinero() {
    }

    public static BigDecimal igv(BigDecimal subtotal) {
        BigDecimal base = subtotal == null ? BigDecimal.ZERO : subtotal;
        return base.multiply(IGV).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(BigDecimal subtotal) {
        BigDecimal base = subtotal == null ? BigDecimal.ZERO : subtotal;
        return base.add(igv(base)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Formato con símbolo monetario, por ejemplo {@code S/ 1.234,50}. */
    public static String formato(BigDecimal valor) {
        BigDecimal v = valor == null ? BigDecimal.ZERO : valor;
        NumberFormat nf = NumberFormat.getCurrencyInstance(PERU);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(v);
    }

    public static String formato(double valor) {
        return formato(BigDecimal.valueOf(valor));
    }

    /** Formato numérico sin símbolo, usado en tablas y reportes. */
    public static String numero(BigDecimal valor) {
        BigDecimal v = valor == null ? BigDecimal.ZERO : valor;
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(PERU);
        DecimalFormat df = new DecimalFormat("#,##0.00", simbolos);
        return df.format(v);
    }

    public static String porcentaje(double valor) {
        return String.format(PERU, "%.0f %%", valor);
    }

    /**
     * Convierte texto ingresado por el usuario a {@link BigDecimal}.
     * Acepta coma o punto como separador decimal y separadores de miles.
     */
    public static BigDecimal parsear(String texto) {
        String limpio = Validacion.texto(texto)
                .replace("S/", "")
                .replace(" ", "")
                .replace("\u00A0", "");
        if (limpio.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (limpio.contains(",") && limpio.contains(".")) {
            limpio = limpio.replace(",", "");
        } else if (limpio.contains(",")) {
            limpio = limpio.replace(",", ".");
        }
        try {
            return new BigDecimal(limpio).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException("El monto ingresado no es válido: " + texto);
        }
    }
}
