package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cama;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.servicio.ServicioHospitalizacion;
import com.hospital.sgh.servicio.ServicioPacientes;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextArea;

/**
 * Formulario de ingreso hospitalario.
 *
 * @author Equipo SGH
 */
public class DialogoIngreso extends DialogoFormulario {

    private final ServicioHospitalizacion servicio = new ServicioHospitalizacion();
    private final JComboBox<Paciente> cboPaciente;
    private final JComboBox<Medico> cboMedico;
    private final JComboBox<Cama> cboCama;
    private final JTextArea txtMotivo = Ui.area(3, 34);
    private final JLabel lblCosto = Ui.texto(" ", Estilo.NEGRITA, Estilo.PRIMARIO);

    public DialogoIngreso(Window propietario) {
        super(propietario, "Nuevo ingreso hospitalario",
                "El paciente ocupará una cama disponible hasta que se registre el alta.");
        setTextoGuardar("Registrar ingreso");

        List<Paciente> pacientes = new ServicioPacientes().listar();
        List<Medico> medicos = new ServicioAdministracion().listarMedicosActivos();
        List<Cama> camas = servicio.camasDisponibles();
        cboPaciente = Ui.combo(pacientes);
        cboMedico = Ui.combo(medicos);
        cboCama = Ui.combo(camas);

        agregar(Ui.campoConEtiqueta("Paciente", cboPaciente, 480));
        agregar(Ui.campoConEtiqueta("Médico responsable", cboMedico, 480));
        agregar(Ui.campoConEtiqueta("Cama disponible", cboCama, 480));
        agregarCampo("Motivo de hospitalización", txtMotivo, 82);
        agregar(lblCosto);

        cboCama.addActionListener(e -> actualizarCosto());
        actualizarCosto();

        if (camas.isEmpty()) {
            lblCosto.setText("No hay camas disponibles en este momento.");
            lblCosto.setForeground(Estilo.PELIGRO);
            getBotonGuardar().setEnabled(false);
        }
        setAccionGuardar(this::guardar);
    }

    private void actualizarCosto() {
        Cama cama = (Cama) cboCama.getSelectedItem();
        if (cama == null) {
            lblCosto.setText(" ");
            return;
        }
        lblCosto.setText("Costo por día: " + Dinero.formato(cama.getCostoDia()));
    }

    private void guardar() {
        Paciente paciente = (Paciente) cboPaciente.getSelectedItem();
        Medico medico = (Medico) cboMedico.getSelectedItem();
        Cama cama = (Cama) cboCama.getSelectedItem();
        if (paciente == null || medico == null || cama == null) {
            throw new ReglaNegocioException("Seleccione paciente, médico y cama.");
        }
        servicio.ingresar(paciente.getId(), cama.getId(), medico.getId(), txtMotivo.getText());
    }
}
