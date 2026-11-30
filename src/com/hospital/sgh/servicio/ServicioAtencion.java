package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.CitaDAO;
import com.hospital.sgh.dao.ConsultaDAO;
import com.hospital.sgh.dao.EspecialidadDAO;
import com.hospital.sgh.dao.FacturacionDAO;
import com.hospital.sgh.dao.MedicoDAO;
import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.Consulta;
import com.hospital.sgh.modelo.DetalleFactura;
import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.modelo.EstadoCita;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.modelo.TipoFactura;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Registro de atenciones médicas y generación automática de la factura de
 * consulta.
 *
 * @author Equipo SGH
 */
public class ServicioAtencion {

    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final CitaDAO citaDAO = new CitaDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final FacturacionDAO facturacionDAO = new FacturacionDAO();

    public List<Consulta> listarRecientes(int limite) {
        return consultaDAO.listar(limite);
    }

    public List<Consulta> historiaPorPaciente(int pacienteId) {
        return consultaDAO.listarPorPaciente(pacienteId);
    }

    public Consulta obtener(int id) {
        return consultaDAO.obtener(id);
    }

    public int contar() {
        return consultaDAO.contar();
    }

    /** Costo de consulta según la especialidad del médico. */
    public BigDecimal costoConsulta(int medicoId) {
        Medico medico = medicoDAO.obtener(medicoId);
        if (medico == null) {
            return BigDecimal.ZERO;
        }
        Especialidad especialidad = especialidadDAO.obtener(medico.getEspecialidadId());
        return especialidad == null ? BigDecimal.ZERO : especialidad.getCostoConsulta();
    }

    /**
     * Registra la atención de una cita programada, la marca como atendida y
     * emite la factura correspondiente.
     *
     * @return factura generada
     */
    public Factura registrar(Cita cita, Consulta consulta) {
        if (cita == null) {
            throw new ReglaNegocioException("Debe seleccionar una cita programada.");
        }
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se pueden atender citas en estado programada.");
        }
        if (consultaDAO.existePorCita(cita.getId())) {
            throw new ReglaNegocioException("La cita seleccionada ya tiene una atención registrada.");
        }
        Validacion.requerido(consulta.getMotivo(), "Motivo de consulta");
        Validacion.requerido(consulta.getDiagnostico(), "Diagnóstico");
        Validacion.requerido(consulta.getTratamiento(), "Tratamiento");

        BigDecimal costo = costoConsulta(cita.getMedicoId());
        consulta.setCitaId(cita.getId());
        consulta.setPacienteId(cita.getPacienteId());
        consulta.setMedicoId(cita.getMedicoId());
        consulta.setFecha(LocalDate.now());
        consulta.setCosto(costo);

        consultaDAO.insertar(consulta);
        citaDAO.cambiarEstado(cita.getId(), EstadoCita.ATENDIDA);
        cita.setEstado(EstadoCita.ATENDIDA);

        Medico medico = medicoDAO.obtener(cita.getMedicoId());
        String especialidad = medico == null ? "Medicina General" : medico.getEspecialidad();

        Factura factura = new Factura();
        factura.setPacienteId(cita.getPacienteId());
        factura.setFecha(LocalDate.now());
        factura.setTipo(TipoFactura.CONSULTA);
        factura.setEstado(EstadoFactura.PENDIENTE);
        factura.setSubtotal(costo);
        factura.setIgv(Dinero.igv(costo));
        factura.setTotal(Dinero.total(costo));
        factura.getDetalles().add(new DetalleFactura("Consulta de " + especialidad, 1, costo));
        facturacionDAO.insertar(factura);
        return factura;
    }
}
