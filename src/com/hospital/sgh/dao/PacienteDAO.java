package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Genero;
import com.hospital.sgh.modelo.Paciente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de pacientes.
 *
 * @author Equipo SGH
 */
public class PacienteDAO {

    private static final String COLUMNAS = "SELECT * FROM paciente";

    public List<Paciente> listar() {
        return consultar(COLUMNAS + " ORDER BY apellidos, nombres", null);
    }

    public List<Paciente> buscar(String filtro) {
        String sql = COLUMNAS + " WHERE documento LIKE ? OR nombres LIKE ? OR apellidos LIKE ?"
                + " OR (apellidos || ' ' || nombres) LIKE ? ORDER BY apellidos, nombres";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        return consultar(sql, ps -> {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, patron);
            }
        });
    }

    public Paciente obtener(int id) {
        String sql = COLUMNAS + " WHERE id = ?";
        List<Paciente> lista = consultar(sql, ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public int contar() {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM paciente");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public boolean existeDocumento(String documento, int excluirId) {
        String sql = "SELECT COUNT(*) FROM paciente WHERE documento = ? AND id <> ?";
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

    public void insertar(Paciente paciente) {
        String sql = "INSERT INTO paciente (documento, nombres, apellidos, fecha_nacimiento, genero,"
                + " telefono, email, direccion, tipo_sangre, alergias, asegurado, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparar(ps, paciente, false);
            ps.setString(12, LocalDate.now().toString());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    paciente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Paciente paciente) {
        String sql = "UPDATE paciente SET documento = ?, nombres = ?, apellidos = ?, fecha_nacimiento = ?,"
                + " genero = ?, telefono = ?, email = ?, direccion = ?, tipo_sangre = ?, alergias = ?,"
                + " asegurado = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            preparar(ps, paciente, true);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private void preparar(PreparedStatement ps, Paciente paciente, boolean incluyeId) throws SQLException {
        ps.setString(1, paciente.getDocumento());
        ps.setString(2, paciente.getNombres());
        ps.setString(3, paciente.getApellidos());
        if (paciente.getFechaNacimiento() == null) {
            ps.setNull(4, java.sql.Types.VARCHAR);
        } else {
            ps.setString(4, paciente.getFechaNacimiento().toString());
        }
        ps.setString(5, paciente.getGenero().name());
        ps.setString(6, paciente.getTelefono());
        ps.setString(7, paciente.getEmail());
        ps.setString(8, paciente.getDireccion());
        ps.setString(9, paciente.getTipoSangre());
        ps.setString(10, paciente.getAlergias());
        ps.setInt(11, paciente.isAsegurado() ? 1 : 0);
        if (incluyeId) {
            ps.setInt(12, paciente.getId());
        }
    }

    public void eliminar(int id) {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("DELETE FROM paciente WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new com.hospital.sgh.util.ReglaNegocioException(
                    "No se puede eliminar el paciente porque tiene citas, atenciones o facturas registradas.", ex);
        }
    }

    public boolean tieneMovimientos(int id) {
        String sql = "SELECT (SELECT COUNT(*) FROM cita WHERE paciente_id = ?)"
                + " + (SELECT COUNT(*) FROM consulta WHERE paciente_id = ?)"
                + " + (SELECT COUNT(*) FROM factura WHERE paciente_id = ?)"
                + " + (SELECT COUNT(*) FROM hospitalizacion WHERE paciente_id = ?)";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setInt(i, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private List<Paciente> consultar(String sql, SqlParametros parametros) {
        List<Paciente> pacientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametros != null) {
                parametros.aplicar(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pacientes.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return pacientes;
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente();
        paciente.setId(rs.getInt("id"));
        paciente.setDocumento(rs.getString("documento"));
        paciente.setNombres(rs.getString("nombres"));
        paciente.setApellidos(rs.getString("apellidos"));
        paciente.setFechaNacimiento(Sql.fecha(rs, "fecha_nacimiento"));
        paciente.setGenero(Genero.desde(rs.getString("genero")));
        paciente.setTelefono(Sql.textoONulo(rs, "telefono"));
        paciente.setEmail(Sql.textoONulo(rs, "email"));
        paciente.setDireccion(Sql.textoONulo(rs, "direccion"));
        paciente.setTipoSangre(Sql.textoONulo(rs, "tipo_sangre"));
        paciente.setAlergias(Sql.textoONulo(rs, "alergias"));
        paciente.setAsegurado(rs.getInt("asegurado") == 1);
        paciente.setCreadoEn(Sql.fecha(rs, "creado_en"));
        return paciente;
    }

    /** Interfaz funcional para enlazar parámetros sin repetir bloques try/catch. */
    @FunctionalInterface
    private interface SqlParametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
