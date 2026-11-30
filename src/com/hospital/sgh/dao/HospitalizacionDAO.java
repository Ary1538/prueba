package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.EstadoHospitalizacion;
import com.hospital.sgh.modelo.Hospitalizacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de hospitalizaciones.
 *
 * @author Equipo SGH
 */
public class HospitalizacionDAO {

    private static final String SELECT = "SELECT h.*, p.apellidos || ', ' || p.nombres AS paciente_nombre,"
            + " 'Dr(a). ' || m.nombres || ' ' || m.apellidos AS medico_nombre, c.numero AS cama_numero"
            + " FROM hospitalizacion h"
            + " JOIN paciente p ON p.id = h.paciente_id"
            + " JOIN medico m ON m.id = h.medico_id"
            + " JOIN cama c ON c.id = h.cama_id";

    public List<Hospitalizacion> listarActivas() {
        return consultar(SELECT + " WHERE h.estado = 'ACTIVA' ORDER BY h.fecha_ingreso", null);
    }

    public List<Hospitalizacion> listarTodas(int limite) {
        return consultar(SELECT + " ORDER BY h.fecha_ingreso DESC LIMIT ?", ps -> ps.setInt(1, limite));
    }

    public Hospitalizacion obtener(int id) {
        List<Hospitalizacion> lista = consultar(SELECT + " WHERE h.id = ?", ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public boolean tieneActiva(int pacienteId) {
        String sql = "SELECT COUNT(*) FROM hospitalizacion WHERE paciente_id = ? AND estado = 'ACTIVA'";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pacienteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void insertar(Hospitalizacion hospitalizacion) {
        String sql = "INSERT INTO hospitalizacion (paciente_id, cama_id, medico_id, fecha_ingreso,"
                + " fecha_alta, motivo, estado, costo_dia) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hospitalizacion.getPacienteId());
            ps.setInt(2, hospitalizacion.getCamaId());
            ps.setInt(3, hospitalizacion.getMedicoId());
            ps.setString(4, hospitalizacion.getFechaIngreso().toString());
            if (hospitalizacion.getFechaAlta() == null) {
                ps.setNull(5, java.sql.Types.VARCHAR);
            } else {
                ps.setString(5, hospitalizacion.getFechaAlta().toString());
            }
            ps.setString(6, hospitalizacion.getMotivo());
            ps.setString(7, hospitalizacion.getEstado().name());
            ps.setBigDecimal(8, hospitalizacion.getCostoDia());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    hospitalizacion.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void darAlta(int id, LocalDate fechaAlta) {
        String sql = "UPDATE hospitalizacion SET fecha_alta = ?, estado = 'ALTA' WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fechaAlta.toString());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contarActivas() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM hospitalizacion WHERE estado = 'ACTIVA'");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public List<Hospitalizacion> listarPorPaciente(int pacienteId) {
        return consultar(SELECT + " WHERE h.paciente_id = ? ORDER BY h.fecha_ingreso DESC",
                ps -> ps.setInt(1, pacienteId));
    }

    private List<Hospitalizacion> consultar(String sql, Parametros parametros) {
        List<Hospitalizacion> lista = new ArrayList<>();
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

    private Hospitalizacion mapear(ResultSet rs) throws SQLException {
        Hospitalizacion hospitalizacion = new Hospitalizacion();
        hospitalizacion.setId(rs.getInt("id"));
        hospitalizacion.setPacienteId(rs.getInt("paciente_id"));
        hospitalizacion.setCamaId(rs.getInt("cama_id"));
        hospitalizacion.setMedicoId(rs.getInt("medico_id"));
        hospitalizacion.setFechaIngreso(Sql.fecha(rs, "fecha_ingreso"));
        hospitalizacion.setFechaAlta(Sql.fecha(rs, "fecha_alta"));
        hospitalizacion.setMotivo(Sql.textoONulo(rs, "motivo"));
        hospitalizacion.setEstado(EstadoHospitalizacion.desde(rs.getString("estado")));
        hospitalizacion.setCostoDia(Sql.decimalONulo(rs, "costo_dia"));
        hospitalizacion.setPacienteNombre(Sql.textoONulo(rs, "paciente_nombre"));
        hospitalizacion.setMedicoNombre(Sql.textoONulo(rs, "medico_nombre"));
        hospitalizacion.setCamaNumero(Sql.textoONulo(rs, "cama_numero"));
        return hospitalizacion;
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
