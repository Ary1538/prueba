package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.util.ReglaNegocioException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de especialidades médicas.
 *
 * @author Equipo SGH
 */
public class EspecialidadDAO {

    public List<Especialidad> listar() {
        String sql = "SELECT * FROM especialidad ORDER BY nombre";
        List<Especialidad> especialidades = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                especialidades.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return especialidades;
    }

    public Especialidad obtener(int id) {
        String sql = "SELECT * FROM especialidad WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void insertar(Especialidad especialidad) {
        String sql = "INSERT INTO especialidad (nombre, descripcion, costo_consulta) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.setBigDecimal(3, especialidad.getCostoConsulta());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    especialidad.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Especialidad especialidad) {
        String sql = "UPDATE especialidad SET nombre = ?, descripcion = ?, costo_consulta = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.setBigDecimal(3, especialidad.getCostoConsulta());
            ps.setInt(4, especialidad.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void eliminar(int id) {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("DELETE FROM especialidad WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new ReglaNegocioException("No se puede eliminar la especialidad porque tiene médicos asignados.", ex);
        }
    }

    public boolean existeNombre(String nombre, int excluirId) {
        String sql = "SELECT COUNT(*) FROM especialidad WHERE lower(nombre) = lower(?) AND id <> ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private Especialidad mapear(ResultSet rs) throws SQLException {
        Especialidad especialidad = new Especialidad();
        especialidad.setId(rs.getInt("id"));
        especialidad.setNombre(rs.getString("nombre"));
        especialidad.setDescripcion(Sql.textoONulo(rs, "descripcion"));
        especialidad.setCostoConsulta(Sql.decimalONulo(rs, "costo_consulta"));
        return especialidad;
    }
}
