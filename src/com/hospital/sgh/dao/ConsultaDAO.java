package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Consulta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de atenciones médicas (historia clínica).
 *
 * @author Equipo SGH
 */
public class ConsultaDAO {

    private static final String SELECT = "SELECT co.*, p.apellidos || ', ' || p.nombres AS paciente_nombre,"
            + " 'Dr(a). ' || m.nombres || ' ' || m.apellidos AS medico_nombre, e.nombre AS especialidad"
            + " FROM consulta co"
            + " JOIN paciente p ON p.id = co.paciente_id"
            + " JOIN medico m ON m.id = co.medico_id"
            + " JOIN especialidad e ON e.id = m.especialidad_id";

    public List<Consulta> listar(int limite) {
        return consultar(SELECT + " ORDER BY co.fecha DESC, co.id DESC LIMIT ?", ps -> ps.setInt(1, limite));
    }

    public List<Consulta> listarPorPaciente(int pacienteId) {
        return consultar(SELECT + " WHERE co.paciente_id = ? ORDER BY co.fecha DESC, co.id DESC",
                ps -> ps.setInt(1, pacienteId));
    }

    public Consulta obtener(int id) {
        List<Consulta> lista = consultar(SELECT + " WHERE co.id = ?", ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public boolean existePorCita(int citaId) {
        String sql = "SELECT COUNT(*) FROM consulta WHERE cita_id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, citaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void insertar(Consulta consulta) {
        String sql = "INSERT INTO consulta (cita_id, paciente_id, medico_id, fecha, motivo, diagnostico,"
                + " tratamiento, observaciones, presion_arterial, temperatura, peso, talla, costo)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, consulta.getCitaId());
            ps.setInt(2, consulta.getPacienteId());
            ps.setInt(3, consulta.getMedicoId());
            ps.setString(4, consulta.getFecha().toString());
            ps.setString(5, consulta.getMotivo());
            ps.setString(6, consulta.getDiagnostico());
            ps.setString(7, consulta.getTratamiento());
            ps.setString(8, consulta.getObservaciones());
            ps.setString(9, consulta.getPresionArterial());
            decimal(ps, 10, consulta.getTemperatura());
            decimal(ps, 11, consulta.getPeso());
            decimal(ps, 12, consulta.getTalla());
            ps.setBigDecimal(13, consulta.getCosto() == null ? BigDecimal.ZERO : consulta.getCosto());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    consulta.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private void decimal(PreparedStatement ps, int indice, BigDecimal valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, java.sql.Types.REAL);
        } else {
            ps.setBigDecimal(indice, valor);
        }
    }

    public int contar() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM consulta");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public List<Consulta> listarRecientes(int limite) {
        return listar(limite);
    }

    /** Cantidad de atenciones agrupadas por especialidad, para reportes. */
    public List<String[]> contarPorEspecialidad() {
        String sql = "SELECT e.nombre AS especialidad, COUNT(*) AS total"
                + " FROM consulta co"
                + " JOIN medico m ON m.id = co.medico_id"
                + " JOIN especialidad e ON e.id = m.especialidad_id"
                + " GROUP BY e.nombre ORDER BY total DESC";
        List<String[]> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{rs.getString("especialidad"), String.valueOf(rs.getInt("total"))});
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return resultado;
    }

    private List<Consulta> consultar(String sql, Parametros parametros) {
        List<Consulta> lista = new ArrayList<>();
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

    private Consulta mapear(ResultSet rs) throws SQLException {
        Consulta consulta = new Consulta();
        consulta.setId(rs.getInt("id"));
        consulta.setCitaId(rs.getInt("cita_id"));
        consulta.setPacienteId(rs.getInt("paciente_id"));
        consulta.setMedicoId(rs.getInt("medico_id"));
        consulta.setFecha(Sql.fecha(rs, "fecha"));
        consulta.setMotivo(Sql.textoONulo(rs, "motivo"));
        consulta.setDiagnostico(Sql.textoONulo(rs, "diagnostico"));
        consulta.setTratamiento(Sql.textoONulo(rs, "tratamiento"));
        consulta.setObservaciones(Sql.textoONulo(rs, "observaciones"));
        consulta.setPresionArterial(Sql.textoONulo(rs, "presion_arterial"));
        consulta.setTemperatura(Sql.decimal(rs, "temperatura"));
        consulta.setPeso(Sql.decimal(rs, "peso"));
        consulta.setTalla(Sql.decimal(rs, "talla"));
        consulta.setCosto(Sql.decimalONulo(rs, "costo"));
        consulta.setPacienteNombre(Sql.textoONulo(rs, "paciente_nombre"));
        consulta.setMedicoNombre(Sql.textoONulo(rs, "medico_nombre"));
        consulta.setEspecialidad(Sql.textoONulo(rs, "especialidad"));
        return consulta;
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
