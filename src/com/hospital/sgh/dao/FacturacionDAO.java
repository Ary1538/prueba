package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.DetalleFactura;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Pago;
import com.hospital.sgh.modelo.TipoFactura;
import com.hospital.sgh.util.ReglaNegocioException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de facturación y pagos.
 *
 * @author Equipo SGH
 */
public class FacturacionDAO {

    private static final String SELECT = "SELECT f.*, p.apellidos || ', ' || p.nombres AS paciente_nombre"
            + " FROM factura f JOIN paciente p ON p.id = f.paciente_id";

    public List<Factura> listar(int limite) {
        return consultar(SELECT + " ORDER BY f.fecha DESC, f.id DESC LIMIT ?", ps -> ps.setInt(1, limite));
    }

    public List<Factura> listarPorPaciente(int pacienteId) {
        return consultar(SELECT + " WHERE f.paciente_id = ? ORDER BY f.fecha DESC, f.id DESC",
                ps -> ps.setInt(1, pacienteId));
    }

    public List<Factura> listarPendientes() {
        return consultar(SELECT + " WHERE f.estado = 'PENDIENTE' ORDER BY f.fecha", null);
    }

    public Factura obtener(int id) {
        try (Connection con = ConexionBD.obtener()) {
            return obtener(con, id);
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public String siguienteNumero() {
        String sql = "SELECT COALESCE(MAX(CAST(substr(numero, 6) AS INTEGER)), 0) + 1 FROM factura";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            int secuencia = rs.next() ? rs.getInt(1) : 1;
            return String.format("F001-%08d", secuencia);
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    /**
     * Registra la factura con sus detalles en una sola transacción.
     */
    public void insertar(Factura factura) {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                String numero = factura.getNumero() == null || factura.getNumero().isBlank()
                        ? siguienteNumero(con) : factura.getNumero();
                factura.setNumero(numero);
                String sql = "INSERT INTO factura (numero, paciente_id, fecha, subtotal, igv, total, pagado,"
                        + " estado, tipo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, numero);
                    ps.setInt(2, factura.getPacienteId());
                    ps.setString(3, factura.getFecha().toString());
                    ps.setBigDecimal(4, factura.getSubtotal());
                    ps.setBigDecimal(5, factura.getIgv());
                    ps.setBigDecimal(6, factura.getTotal());
                    ps.setBigDecimal(7, factura.getPagado() == null ? BigDecimal.ZERO : factura.getPagado());
                    ps.setString(8, factura.getEstado().name());
                    ps.setString(9, factura.getTipo().name());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            factura.setId(claves.getInt(1));
                        }
                    }
                }
                guardarDetalles(con, factura);
                con.commit();
            } catch (SQLException | ReglaNegocioException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private String siguienteNumero(Connection con) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(substr(numero, 6) AS INTEGER)), 0) + 1 FROM factura";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            int secuencia = rs.next() ? rs.getInt(1) : 1;
            return String.format("F001-%08d", secuencia);
        }
    }

    private void guardarDetalles(Connection con, Factura factura) throws SQLException {
        String sql = "INSERT INTO factura_detalle (factura_id, descripcion, cantidad, precio_unitario)"
                + " VALUES (?, ?, ?, ?)";
        for (DetalleFactura detalle : factura.getDetalles()) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, factura.getId());
                ps.setString(2, detalle.getDescripcion());
                ps.setInt(3, detalle.getCantidad());
                ps.setBigDecimal(4, detalle.getPrecioUnitario());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Aplica un pago y actualiza el estado de la factura.
     */
    public void registrarPago(int facturaId, BigDecimal monto, String metodo, String referencia) {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                Factura factura = obtener(con, facturaId);
                if (factura == null) {
                    throw new ReglaNegocioException("La factura indicada no existe.");
                }
                if (factura.getEstado() == EstadoFactura.ANULADA) {
                    throw new ReglaNegocioException("No se puede pagar una factura anulada.");
                }
                if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new ReglaNegocioException("El monto del pago debe ser mayor que cero.");
                }
                if (monto.compareTo(factura.getSaldo()) > 0) {
                    throw new ReglaNegocioException("El monto excede el saldo pendiente de la factura ("
                            + factura.getSaldo() + ").");
                }
                String sqlPago = "INSERT INTO pago (factura_id, fecha, monto, metodo, referencia) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlPago)) {
                    ps.setInt(1, facturaId);
                    ps.setString(2, LocalDateTime.now().toString());
                    ps.setBigDecimal(3, monto);
                    ps.setString(4, metodo);
                    ps.setString(5, referencia);
                    ps.executeUpdate();
                }
                BigDecimal pagado = factura.getPagado().add(monto);
                String estado = pagado.compareTo(factura.getTotal()) >= 0 ? "PAGADA" : "PENDIENTE";
                String sqlFactura = "UPDATE factura SET pagado = ?, estado = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlFactura)) {
                    ps.setBigDecimal(1, pagado);
                    ps.setString(2, estado);
                    ps.setInt(3, facturaId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | ReglaNegocioException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public List<Pago> listarPagos(int facturaId) {
        String sql = "SELECT * FROM pago WHERE factura_id = ? ORDER BY fecha";
        List<Pago> pagos = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, facturaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pago pago = new Pago();
                    pago.setId(rs.getInt("id"));
                    pago.setFacturaId(rs.getInt("factura_id"));
                    pago.setFecha(Sql.fechaHora(rs, "fecha"));
                    pago.setMonto(Sql.decimalONulo(rs, "monto"));
                    pago.setMetodo(Sql.textoONulo(rs, "metodo"));
                    pago.setReferencia(Sql.textoONulo(rs, "referencia"));
                    pagos.add(pago);
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return pagos;
    }

    public void anular(int facturaId) {
        String sql = "UPDATE factura SET estado = 'ANULADA' WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, facturaId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public BigDecimal totalFacturado(LocalDate desde, LocalDate hasta) {
        return suma("SELECT COALESCE(SUM(total), 0) FROM factura WHERE estado <> 'ANULADA' AND fecha BETWEEN ? AND ?",
                desde, hasta);
    }

    public BigDecimal totalCobrado(LocalDate desde, LocalDate hasta) {
        return suma("SELECT COALESCE(SUM(pagado), 0) FROM factura WHERE estado <> 'ANULADA' AND fecha BETWEEN ? AND ?",
                desde, hasta);
    }

    public BigDecimal totalPendiente() {
        String sql = "SELECT COALESCE(SUM(total - pagado), 0) FROM factura WHERE estado = 'PENDIENTE'";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? redondear(rs.getDouble(1)) : BigDecimal.ZERO;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private BigDecimal suma(String sql, LocalDate desde, LocalDate hasta) {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, desde.toString());
            ps.setString(2, hasta.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? redondear(rs.getDouble(1)) : BigDecimal.ZERO;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public Map<String, BigDecimal> ingresosPorMes(int meses) {
        LocalDate desde = YearMonth.now().minusMonths(meses - 1L).atDay(1);
        String sql = "SELECT substr(fecha, 1, 7) AS mes, SUM(total) AS total FROM factura"
                + " WHERE estado <> 'ANULADA' AND fecha >= ? GROUP BY mes ORDER BY mes";
        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, desde.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.put(rs.getString("mes"), redondear(rs.getDouble("total")));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return resultado;
    }

    public Map<String, Integer> contarPorEstado() {
        String sql = "SELECT estado, COUNT(*) AS total FROM factura GROUP BY estado";
        Map<String, Integer> resultado = new LinkedHashMap<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(EstadoFactura.desde(rs.getString("estado")).getEtiqueta(), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return resultado;
    }

    public Map<String, Integer> contarPorTipo() {
        String sql = "SELECT tipo, COUNT(*) AS total FROM factura GROUP BY tipo";
        Map<String, Integer> resultado = new LinkedHashMap<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(TipoFactura.desde(rs.getString("tipo")).getEtiqueta(), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return resultado;
    }

    public int contar() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM factura");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private Factura obtener(Connection con, int id) throws SQLException {
        String sql = SELECT + " WHERE f.id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Factura factura = mapear(rs);
                factura.setDetalles(listarDetalles(con, id));
                return factura;
            }
        }
    }

    private List<DetalleFactura> listarDetalles(Connection con, int facturaId) throws SQLException {
        String sql = "SELECT * FROM factura_detalle WHERE factura_id = ? ORDER BY id";
        List<DetalleFactura> detalles = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, facturaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleFactura detalle = new DetalleFactura();
                    detalle.setId(rs.getInt("id"));
                    detalle.setFacturaId(rs.getInt("factura_id"));
                    detalle.setDescripcion(rs.getString("descripcion"));
                    detalle.setCantidad(rs.getInt("cantidad"));
                    detalle.setPrecioUnitario(Sql.decimalONulo(rs, "precio_unitario"));
                    detalles.add(detalle);
                }
            }
        }
        return detalles;
    }

    private List<Factura> consultar(String sql, Parametros parametros) {
        List<Factura> facturas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametros != null) {
                parametros.aplicar(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facturas.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return facturas;
    }

    private Factura mapear(ResultSet rs) throws SQLException {
        Factura factura = new Factura();
        factura.setId(rs.getInt("id"));
        factura.setNumero(rs.getString("numero"));
        factura.setPacienteId(rs.getInt("paciente_id"));
        factura.setFecha(Sql.fecha(rs, "fecha"));
        factura.setSubtotal(Sql.decimalONulo(rs, "subtotal"));
        factura.setIgv(Sql.decimalONulo(rs, "igv"));
        factura.setTotal(Sql.decimalONulo(rs, "total"));
        factura.setPagado(Sql.decimalONulo(rs, "pagado"));
        factura.setEstado(EstadoFactura.desde(rs.getString("estado")));
        factura.setTipo(TipoFactura.desde(rs.getString("tipo")));
        factura.setPacienteNombre(Sql.textoONulo(rs, "paciente_nombre"));
        return factura;
    }

    private BigDecimal redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
