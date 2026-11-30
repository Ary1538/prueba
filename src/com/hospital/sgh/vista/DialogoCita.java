package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.EstadoCita;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.servicio.ServicioCitas;
import com.hospital.sgh.servicio.ServicioPacientes;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Formulario de programación y reprogramación de citas.
 *
 * @author Equipo SGH
 */
public class DialogoCita extends DialogoFormulario {

    private final ServicioCitas servicio = new ServicioCitas();
    private final Cita original;

    private final JComboBox<Paciente> cboPaciente;
    private final JComboBox<Medico> cboMedico;
    private final JTextField txtFecha = Ui.campo(10);
    private final JTextField txtHora = Ui.campo(6);
    private final JTextField txtMotivo = Ui.campo(24);

    public DialogoCita(Window propietario, Cita cita, LocalDate fechaSugerida) {
        super(propietario, cita == null ? "Nueva cita" : "Reprogramar cita",
                "El horario de atención es de 07:00 a 19:00 horas.");
        this.original = cita;

        List<Paciente> pacientes = new ServicioPacientes().listar();
        List<Medico> medicos = new ServicioAdministracion().listarMedicosActivos();
        cboPaciente = Ui.combo(pacientes);
        cboMedico = Ui.combo(medicos);

        agregar(Ui.campoConEtiqueta("Paciente", cboPaciente, 480));
        agregar(Ui.campoConEtiqueta("Médico", cboMedico, 480));
        agregar(rejilla(
                Ui.campoConEtiqueta("Fecha (dd/MM/yyyy)", txtFecha, 200),
                Ui.campoConEtiqueta("Hora (HH:mm)", txtHora, 120)));
        agregarCampo("Motivo de la cita", txtMotivo);

        if (cita != null) {
            for (Paciente paciente : pacientes) {
                if (paciente.getId() == cita.getPacienteId()) {
                    cboPaciente.setSelectedItem(paciente);
                }
            }
            for (Medico medico : medicos) {
                if (medico.getId() == cita.getMedicoId()) {
                    cboMedico.setSelectedItem(medico);
                }
            }
            txtFecha.setText(Fechas.fecha(cita.getFecha()));
            txtHora.setText(Fechas.hora(cita.getHora()));
            txtMotivo.setText(cita.getMotivo());
        } else {
            txtFecha.setText(Fechas.fecha(fechaSugerida == null ? LocalDate.now() : fechaSugerida));
            txtHora.setText("09:00");
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        Cita cita = new Cita();
        cita.setId(original == null ? 0 : original.getId());
        Paciente paciente = (Paciente) cboPaciente.getSelectedItem();
        Medico medico = (Medico) cboMedico.getSelectedItem();
        if (paciente == null) {
            throw new com.hospital.sgh.util.ReglaNegocioException("Debe seleccionar un paciente.");
        }
        if (medico == null) {
            throw new com.hospital.sgh.util.ReglaNegocioException("Debe seleccionar un médico.");
        }
        cita.setPacienteId(paciente.getId());
        cita.setMedicoId(medico.getId());
        cita.setFecha(Fechas.parsearFecha(txtFecha.getText()));
        cita.setHora(Fechas.parsearHora(txtHora.getText()));
        cita.setMotivo(txtMotivo.getText());
        cita.setEstado(original == null ? EstadoCita.PROGRAMADA : original.getEstado());
        servicio.guardar(cita);
    }
}
