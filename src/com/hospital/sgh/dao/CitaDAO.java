package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.EstadoCita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de citas médicas.
 *
 * @author Equipo SGH
 */
public class CitaDAO {

    private static final String SELECT = "SELECT c.*, p.apellidos || ', ' || p.nombres AS paciente_nombre,"
            + " 'Dr(a). ' || m.nombres || ' ' || m.apellidos AS medico_nombre"
            + " FROM cita c"
            + " JOIN paciente p ON p.id = c.paciente_id"
            + " JOIN medico m ON m.id = c.medico_id";

    public List<Cita> listarPorFecha(LocalDate fecha) {
        return consultar(SELECT + " WHERE c.fecha = ? ORDER BY c.hora", ps -> ps.setString(1, fecha.toString()));
    }

    public List<Cita> listarPorRango(LocalDate desde, LocalDate hasta) {
        return consultar(SELECT + " WHERE c.fecha BETWEEN ? AND ? ORDER BY c.fecha, c.hora", ps -> {
            ps.setString(1, desde.toString());
            ps.setString(2, hasta.toString());
        });
    }

    public List<Cita> listarTodas(int limite) {
        return consultar(SELECT + " ORDER BY c.fecha DESC, c.hora DESC LIMIT ?", ps -> ps.setInt(1, limite));
    }

    public List<Cita> listarPorPaciente(int pacienteId) {
        return consultar(SELECT + " WHERE c.paciente_id = ? ORDER BY c.fecha DESC, c.hora DESC",
                ps -> ps.setInt(1, pacienteId));
    }

    public List<Cita> listarProximas(int limite) {
        return consultar(SELECT + " WHERE c.fecha >= ? AND c.estado = 'PROGRAMADA'"
                + " ORDER BY c.fecha, c.hora LIMIT ?", ps -> {
                    ps.setString(1, LocalDate.now().toString());
                    ps.setInt(2, limite);
                });
    }

    public Cita obtener(int id) {
        List<Cita> lista = consultar(SELECT + " WHERE c.id = ?", ps -> ps.setInt(1, id));
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Verifica si el médico ya tiene una cita programada en la misma fecha y hora. */
    public boolean existeCruce(int medicoId, LocalDate fecha, LocalTime hora, int excluirId) {
        String sql = "SELECT COUNT(*) FROM cita WHERE medico_id = ? AND fecha = ? AND hora = ?"
                + " AND estado = 'PROGRAMADA' AND id <> ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicoId);
            ps.setString(2, fecha.toString());
            ps.setString(3, hora.toString());
            ps.setInt(4, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void insertar(Cita cita) {
        String sql = "INSERT INTO cita (paciente_id, medico_id, fecha, hora, motivo, estado, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cita.getPacienteId());
            ps.setInt(2, cita.getMedicoId());
            ps.setString(3, cita.getFecha().toString());
            ps.setString(4, cita.getHora().toString());
            ps.setString(5, cita.getMotivo());
            ps.setString(6, cita.getEstado().name());
            ps.setString(7, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cita.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Cita cita) {
        String sql = "UPDATE cita SET paciente_id = ?, medico_id = ?, fecha = ?, hora = ?, motivo = ?,"
                + " estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cita.getPacienteId());
            ps.setInt(2, cita.getMedicoId());
            ps.setString(3, cita.getFecha().toString());
            ps.setString(4, cita.getHora().toString());
            ps.setString(5, cita.getMotivo());
            ps.setString(6, cita.getEstado().name());
            ps.setInt(7, cita.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void cambiarEstado(int id, EstadoCita estado) {
        String sql = "UPDATE cita SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contarPorFecha(LocalDate fecha) {
        String sql = "SELECT COUNT(*) FROM cita WHERE fecha = ? AND estado <> 'CANCELADA'";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public Map<String, Integer> contarPorEstado(LocalDate desde, LocalDate hasta) {
        String sql = "SELECT estado, COUNT(*) AS total FROM cita WHERE fecha BETWEEN ? AND ?"
                + " GROUP BY estado ORDER BY total DESC";
        Map<String, Integer> resultado = new LinkedHashMap<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, desde.toString());
            ps.setString(2, hasta.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.put(EstadoCita.desde(rs.getString("estado")).getEtiqueta(), rs.getInt("total"));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return resultado;
    }

    public int contarAtenciones() {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM cita WHERE estado = 'ATENDIDA'");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private List<Cita> consultar(String sql, Parametros parametros) {
        List<Cita> lista = new ArrayList<>();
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

    private Cita mapear(ResultSet rs) throws SQLException {
        Cita cita = new Cita();
        cita.setId(rs.getInt("id"));
        cita.setPacienteId(rs.getInt("paciente_id"));
        cita.setMedicoId(rs.getInt("medico_id"));
        cita.setFecha(Sql.fecha(rs, "fecha"));
        cita.setHora(Sql.hora(rs, "hora"));
        cita.setMotivo(Sql.textoONulo(rs, "motivo"));
        cita.setEstado(EstadoCita.desde(rs.getString("estado")));
        cita.setCreadoEn(Sql.fechaHora(rs, "creado_en"));
        cita.setPacienteNombre(Sql.textoONulo(rs, "paciente_nombre"));
        cita.setMedicoNombre(Sql.textoONulo(rs, "medico_nombre"));
        return cita;
    }

    @FunctionalInterface
    private interface Parametros {

        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
