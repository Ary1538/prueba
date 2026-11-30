package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.util.ReglaNegocioException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos del almacén de farmacia.
 *
 * @author Equipo SGH
 */
public class MedicamentoDAO {

    public List<Medicamento> listar() {
        return consultar("SELECT * FROM medicamento ORDER BY nombre", null);
    }

    public List<Medicamento> buscar(String filtro) {
        String sql = "SELECT * FROM medicamento WHERE nombre LIKE ? OR codigo LIKE ? OR laboratorio LIKE ?"
                + " OR presentacion LIKE ? ORDER BY nombre";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        return consultar(sql, ps -> {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, patron);
            }
        });
    }

    public List<Medicamento> listarStockBajo() {
        return consultar("SELECT * FROM medicamento WHERE stock <= stock_minimo ORDER BY (stock_minimo - stock) DESC", null);
    }

    public List<Medicamento> listarPorVencer(int dias) {
        return consultar("SELECT * FROM medicamento WHERE vencimiento IS NOT NULL"
                + " AND date(vencimiento) <= date('now', '+' || ? || ' days') ORDER BY vencimiento", ps -> ps.setInt(1, dias));
    }

    public Medicamento obtener(int id) {
        List<Medicamento> lista = consultar("SELECT * FROM medicamento WHERE id = ?", ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public Medicamento obtenerPorCodigo(String codigo) {
        List<Medicamento> lista = consultar("SELECT * FROM medicamento WHERE lower(codigo) = lower(?)",
                ps -> ps.setString(1, codigo));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public void insertar(Medicamento medicamento) {
        String sql = "INSERT INTO medicamento (codigo, nombre, presentacion, laboratorio, precio, stock,"
                + " stock_minimo, vencimiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparar(ps, medicamento);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    medicamento.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Medicamento medicamento) {
        String sql = "UPDATE medicamento SET codigo = ?, nombre = ?, presentacion = ?, laboratorio = ?,"
                + " precio = ?, stock = ?, stock_minimo = ?, vencimiento = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            preparar(ps, medicamento);
            ps.setInt(9, medicamento.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private void preparar(PreparedStatement ps, Medicamento medicamento) throws SQLException {
        ps.setString(1, medicamento.getCodigo());
        ps.setString(2, medicamento.getNombre());
        ps.setString(3, medicamento.getPresentacion());
        ps.setString(4, medicamento.getLaboratorio());
        ps.setBigDecimal(5, medicamento.getPrecio());
        ps.setInt(6, medicamento.getStock());
        ps.setInt(7, medicamento.getStockMinimo());
        if (medicamento.getVencimiento() == null) {
            ps.setNull(8, java.sql.Types.VARCHAR);
        } else {
            ps.setString(8, medicamento.getVencimiento().toString());
        }
    }

    public void eliminar(int id) {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("DELETE FROM medicamento WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    /** Descuenta unidades del stock en una conexión propia. */
    public void descontarStock(int id, int cantidad) {
        try (Connection con = ConexionBD.obtener()) {
            descontarStock(con, id, cantidad);
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    /**
     * Descuenta unidades del stock validando que exista disponibilidad.
     */
    public void descontarStock(Connection con, int id, int cantidad) throws SQLException {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad a descontar debe ser mayor que cero.");
        }
        String sql = "UPDATE medicamento SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, id);
            ps.setInt(3, cantidad);
            if (ps.executeUpdate() == 0) {
                throw new ReglaNegocioException("Stock insuficiente para completar la operación.");
            }
        }
    }

    public BigDecimal valorInventario() {
        String sql = "SELECT COALESCE(SUM(precio * stock), 0) FROM medicamento";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? BigDecimal.valueOf(rs.getDouble(1)) : BigDecimal.ZERO;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contar() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM medicamento");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private List<Medicamento> consultar(String sql, Parametros parametros) {
        List<Medicamento> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametros != null) {
                parametros.aplicar(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return lista;
    }

    private Medicamento mapear(ResultSet rs) throws SQLException {
        Medicamento medicamento = new Medicamento();
        medicamento.setId(rs.getInt("id"));
        medicamento.setCodigo(rs.getString("codigo"));
        medicamento.setNombre(rs.getString("nombre"));
        medicamento.setPresentacion(Sql.textoONulo(rs, "presentacion"));
        medicamento.setLaboratorio(Sql.textoONulo(rs, "laboratorio"));
        medicamento.setPrecio(Sql.decimalONulo(rs, "precio"));
        medicamento.setStock(rs.getInt("stock"));
        medicamento.setStockMinimo(rs.getInt("stock_minimo"));
        medicamento.setVencimiento(Sql.fecha(rs, "vencimiento"));
        return medicamento;
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
