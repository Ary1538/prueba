package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.CitaDAO;
import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.EstadoCita;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Reglas de negocio de la agenda de citas.
 *
 * @author Equipo SGH
 */
public class ServicioCitas {

    private static final LocalTime APERTURA = LocalTime.of(7, 0);
    private static final LocalTime CIERRE = LocalTime.of(19, 0);

    private final CitaDAO citaDAO = new CitaDAO();

    public List<Cita> listarPorFecha(LocalDate fecha) {
        return citaDAO.listarPorFecha(fecha);
    }

    public List<Cita> listarHoy() {
        return citaDAO.listarPorFecha(LocalDate.now());
    }

    public List<Cita> listarProximas(int limite) {
        return citaDAO.listarProximas(limite);
    }

    public List<Cita> listarTodas(int limite) {
        return citaDAO.listarTodas(limite);
    }

    public List<Cita> listarPorPaciente(int pacienteId) {
        return citaDAO.listarPorPaciente(pacienteId);
    }

    public Cita obtener(int id) {
        return citaDAO.obtener(id);
    }

    public int contarHoy() {
        return citaDAO.contarPorFecha(LocalDate.now());
    }

    public Map<String, Integer> contarPorEstado(LocalDate desde, LocalDate hasta) {
        return citaDAO.contarPorEstado(desde, hasta);
    }

    /**
     * Agenda o reprograma una cita validando disponibilidad y horarios.
     */
    public Cita guardar(Cita cita) {
        if (cita.getPacienteId() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un paciente.");
        }
        if (cita.getMedicoId() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un médico.");
        }
        if (cita.getFecha() == null) {
            throw new ReglaNegocioException("Debe indicar la fecha de la cita.");
        }
        if (cita.getHora() == null) {
            throw new ReglaNegocioException("Debe indicar la hora de la cita.");
        }
        if (cita.getFecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No se puede programar una cita en una fecha pasada.");
        }
        if (cita.getHora().isBefore(APERTURA) || cita.getHora().isAfter(CIERRE)) {
            throw new ReglaNegocioException("El horario de atención es de 07:00 a 19:00 horas.");
        }
        Validacion.requerido(cita.getMotivo(), "Motivo de la cita");
        if (cita.getEstado() == EstadoCita.PROGRAMADA
                && citaDAO.existeCruce(cita.getMedicoId(), cita.getFecha(), cita.getHora(), cita.getId())) {
            throw new ReglaNegocioException("El médico ya tiene una cita programada el "
                    + cita.getFecha() + " a las " + cita.getHora() + ".");
        }
        if (cita.getId() == 0) {
            citaDAO.insertar(cita);
        } else {
            citaDAO.actualizar(cita);
        }
        return cita;
    }

    public void cancelar(Cita cita) {
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new ReglaNegocioException("No se puede cancelar una cita que ya fue atendida.");
        }
        citaDAO.cambiarEstado(cita.getId(), EstadoCita.CANCELADA);
        cita.setEstado(EstadoCita.CANCELADA);
    }

    public void marcarNoAsistio(Cita cita) {
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se puede marcar como no asistida una cita programada.");
        }
        citaDAO.cambiarEstado(cita.getId(), EstadoCita.NO_ASISTIO);
        cita.setEstado(EstadoCita.NO_ASISTIO);
    }
}
