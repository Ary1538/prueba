package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Cama;
import com.hospital.sgh.modelo.EstadoCama;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de camas hospitalarias.
 *
 * @author Equipo SGH
 */
public class CamaDAO {

    public List<Cama> listar() {
        String sql = "SELECT * FROM cama ORDER BY piso, numero";
        List<Cama> camas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                camas.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return camas;
    }

    public List<Cama> listarDisponibles() {
        String sql = "SELECT * FROM cama WHERE estado = 'DISPONIBLE' ORDER BY piso, numero";
        List<Cama> camas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                camas.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return camas;
    }

    public Cama obtener(int id) {
        String sql = "SELECT * FROM cama WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void cambiarEstado(int id, EstadoCama estado) {
        String sql = "UPDATE cama SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contarTotal() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM cama");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contarPorEstado(EstadoCama estado) {
        String sql = "SELECT COUNT(*) FROM cama WHERE estado = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private Cama mapear(ResultSet rs) throws SQLException {
        Cama cama = new Cama();
        cama.setId(rs.getInt("id"));
        cama.setNumero(rs.getString("numero"));
        cama.setPiso(Sql.textoONulo(rs, "piso"));
        cama.setTipo(Sql.textoONulo(rs, "tipo"));
        cama.setEstado(EstadoCama.desde(rs.getString("estado")));
        cama.setCostoDia(Sql.decimalONulo(rs, "costo_dia"));
        return cama;
    }
}
