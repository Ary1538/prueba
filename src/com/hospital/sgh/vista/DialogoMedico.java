package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/**
 * Formulario de alta y edición de médicos.
 *
 * @author Equipo SGH
 */
public class DialogoMedico extends DialogoFormulario {

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Medico original;

    private final JTextField txtNombres = Ui.campo(18);
    private final JTextField txtApellidos = Ui.campo(18);
    private final JTextField txtDocumento = Ui.campo(10);
    private final JTextField txtColegiatura = Ui.campo(10);
    private final JComboBox<Especialidad> cboEspecialidad;
    private final JTextField txtTelefono = Ui.campo(12);
    private final JTextField txtEmail = Ui.campo(18);
    private final JCheckBox chkActivo = new JCheckBox("Médico activo");

    public DialogoMedico(Window propietario, Medico medico, List<Especialidad> especialidades) {
        super(propietario,
                medico == null ? "Nuevo médico" : "Editar médico",
                "Datos del profesional y su especialidad.");
        this.original = medico;
        cboEspecialidad = Ui.combo(especialidades);
        chkActivo.setOpaque(false);
        chkActivo.setFont(Estilo.BASE);
        chkActivo.setSelected(true);

        agregar(rejilla(
                Ui.campoConEtiqueta("Nombres", txtNombres, 220),
                Ui.campoConEtiqueta("Apellidos", txtApellidos, 220)));
        agregar(rejilla(
                Ui.campoConEtiqueta("Documento (DNI)", txtDocumento, 160),
                Ui.campoConEtiqueta("Colegiatura (CMP)", txtColegiatura, 160)));
        agregarCampo("Especialidad", cboEspecialidad);
        agregar(rejilla(
                Ui.campoConEtiqueta("Teléfono", txtTelefono, 160),
                Ui.campoConEtiqueta("Correo electrónico", txtEmail, 240)));
        agregar(chkActivo);

        if (medico != null) {
            txtNombres.setText(medico.getNombres());
            txtApellidos.setText(medico.getApellidos());
            txtDocumento.setText(medico.getDocumento());
            txtColegiatura.setText(medico.getColegiatura());
            txtTelefono.setText(medico.getTelefono());
            txtEmail.setText(medico.getEmail());
            chkActivo.setSelected(medico.isActivo());
            for (Especialidad especialidad : especialidades) {
                if (especialidad.getId() == medico.getEspecialidadId()) {
                    cboEspecialidad.setSelectedItem(especialidad);
                }
            }
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        Medico medico = new Medico();
        medico.setId(original == null ? 0 : original.getId());
        medico.setNombres(txtNombres.getText());
        medico.setApellidos(txtApellidos.getText());
        medico.setDocumento(txtDocumento.getText());
        medico.setColegiatura(txtColegiatura.getText());
        Especialidad especialidad = (Especialidad) cboEspecialidad.getSelectedItem();
        medico.setEspecialidadId(especialidad == null ? 0 : especialidad.getId());
        medico.setTelefono(txtTelefono.getText());
        medico.setEmail(txtEmail.getText());
        medico.setActivo(chkActivo.isSelected());
        servicio.guardarMedico(medico);
    }
}
