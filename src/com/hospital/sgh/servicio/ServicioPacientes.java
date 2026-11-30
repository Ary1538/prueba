package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.PacienteDAO;
import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de negocio para el registro y mantenimiento de pacientes.
 *
 * @author Equipo SGH
 */
public class ServicioPacientes {

    private final PacienteDAO pacienteDAO = new PacienteDAO();

    public List<Paciente> listar() {
        return pacienteDAO.listar();
    }

    public List<Paciente> buscar(String filtro) {
        return pacienteDAO.buscar(filtro);
    }

    public Paciente obtener(int id) {
        return pacienteDAO.obtener(id);
    }

    public int contar() {
        return pacienteDAO.contar();
    }

    /**
     * Registra o actualiza un paciente aplicando las validaciones de negocio.
     */
    public Paciente guardar(Paciente paciente) {
        if (paciente == null) {
            throw new ReglaNegocioException("No hay datos del paciente para guardar.");
        }
        Validacion.requerido(paciente.getNombres(), "Nombres");
        Validacion.requerido(paciente.getApellidos(), "Apellidos");
        paciente.setDocumento(Validacion.texto(paciente.getDocumento()));
        Validacion.documento(paciente.getDocumento());
        paciente.setNombres(paciente.getNombres().trim());
        paciente.setApellidos(paciente.getApellidos().trim());
        if (paciente.getFechaNacimiento() == null) {
            throw new ReglaNegocioException("La fecha de nacimiento es obligatoria.");
        }
        if (paciente.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de nacimiento no puede ser posterior a hoy.");
        }
        Validacion.telefono(paciente.getTelefono());
        Validacion.email(paciente.getEmail());
        if (pacienteDAO.existeDocumento(paciente.getDocumento(), paciente.getId())) {
            throw new ReglaNegocioException("Ya existe un paciente registrado con el documento "
                    + paciente.getDocumento() + ".");
        }
        if (paciente.getId() == 0) {
            paciente.setCreadoEn(LocalDate.now());
            pacienteDAO.insertar(paciente);
        } else {
            pacienteDAO.actualizar(paciente);
        }
        return paciente;
    }

    public void eliminar(int id) {
        if (pacienteDAO.tieneMovimientos(id)) {
            throw new ReglaNegocioException("No se puede eliminar el paciente porque tiene citas,"
                    + " atenciones, hospitalizaciones o facturas registradas.");
        }
        pacienteDAO.eliminar(id);
    }
}
