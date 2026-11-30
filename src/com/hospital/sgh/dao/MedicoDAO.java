package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.util.ReglaNegocioException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos del staff médico.
 *
 * @author Equipo SGH
 */
public class MedicoDAO {

    private static final String SELECT = "SELECT m.*, e.nombre AS especialidad"
            + " FROM medico m JOIN especialidad e ON e.id = m.especialidad_id";

    public List<Medico> listar() {
        return consultar(SELECT + " ORDER BY m.apellidos, m.nombres", null);
    }

    public List<Medico> listarActivos() {
        return consultar(SELECT + " WHERE m.activo = 1 ORDER BY m.apellidos, m.nombres", null);
    }

    public List<Medico> buscar(String filtro) {
        String sql = SELECT + " WHERE m.nombres LIKE ? OR m.apellidos LIKE ? OR m.documento LIKE ?"
                + " OR e.nombre LIKE ? ORDER BY m.apellidos, m.nombres";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        return consultar(sql, ps -> {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, patron);
            }
        });
    }

    public Medico obtener(int id) {
        List<Medico> lista = consultar(SELECT + " WHERE m.id = ?", ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public void insertar(Medico medico) {
        String sql = "INSERT INTO medico (nombres, apellidos, documento, telefono, email, colegiatura,"
                + " especialidad_id, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparar(ps, medico);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    medico.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Medico medico) {
        String sql = "UPDATE medico SET nombres = ?, apellidos = ?, documento = ?, telefono = ?, email = ?,"
                + " colegiatura = ?, especialidad_id = ?, activo = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            preparar(ps, medico);
            ps.setInt(9, medico.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private void preparar(PreparedStatement ps, Medico medico) throws SQLException {
        ps.setString(1, medico.getNombres());
        ps.setString(2, medico.getApellidos());
        ps.setString(3, medico.getDocumento());
        ps.setString(4, medico.getTelefono());
        ps.setString(5, medico.getEmail());
        ps.setString(6, medico.getColegiatura());
        ps.setInt(7, medico.getEspecialidadId());
        ps.setInt(8, medico.isActivo() ? 1 : 0);
    }

    public void eliminar(int id) {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("DELETE FROM medico WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new ReglaNegocioException("No se puede eliminar el médico porque tiene citas o atenciones registradas.", ex);
        }
    }

    public boolean existeDocumento(String documento, int excluirId) {
        String sql = "SELECT COUNT(*) FROM medico WHERE documento = ? AND id <> ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contarActivos() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM medico WHERE activo = 1");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private List<Medico> consultar(String sql, Parametros parametros) {
        List<Medico> lista = new ArrayList<>();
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

    private Medico mapear(ResultSet rs) throws SQLException {
        Medico medico = new Medico();
        medico.setId(rs.getInt("id"));
        medico.setNombres(rs.getString("nombres"));
        medico.setApellidos(rs.getString("apellidos"));
        medico.setDocumento(rs.getString("documento"));
        medico.setTelefono(Sql.textoONulo(rs, "telefono"));
        medico.setEmail(Sql.textoONulo(rs, "email"));
        medico.setColegiatura(Sql.textoONulo(rs, "colegiatura"));
        medico.setEspecialidadId(rs.getInt("especialidad_id"));
        medico.setEspecialidad(Sql.textoONulo(rs, "especialidad"));
        medico.setActivo(rs.getInt("activo") == 1);
        return medico;
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
