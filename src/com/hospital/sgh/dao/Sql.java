package com.hospital.sgh.dao;

import com.hospital.sgh.util.ReglaNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Pequeñas utilidades compartidas por los objetos de acceso a datos.
 *
 * @author Equipo SGH
 */
final class Sql {

    private Sql() {
    }

    static ReglaNegocioException error(SQLException ex) {
        return new ReglaNegocioException("Error de base de datos: " + ex.getMessage(), ex);
    }

    static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null || valor.isBlank() ? null : LocalDate.parse(valor);
    }

    static LocalTime hora(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null || valor.isBlank() ? null : LocalTime.parse(valor);
    }

    static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null || valor.isBlank() ? null : LocalDateTime.parse(valor);
    }

    static BigDecimal decimal(ResultSet rs, String columna) throws SQLException {
        double valor = rs.getDouble(columna);
        if (rs.wasNull()) {
            return null;
        }
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal decimalONulo(ResultSet rs, String columna) {
        try {
            BigDecimal valor = decimal(rs, columna);
            return valor == null ? BigDecimal.ZERO : valor;
        } catch (SQLException ex) {
            return BigDecimal.ZERO;
        }
    }

    static String textoONulo(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null ? "" : valor;
    }
}
