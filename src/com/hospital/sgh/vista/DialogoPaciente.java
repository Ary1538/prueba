package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Genero;
import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.servicio.ServicioPacientes;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/**
 * Formulario de alta y edición de pacientes.
 *
 * @author Equipo SGH
 */
public class DialogoPaciente extends DialogoFormulario {

    private final ServicioPacientes servicio = new ServicioPacientes();
    private final Paciente original;

    private final JTextField txtDocumento = Ui.campo(10);
    private final JTextField txtNombres = Ui.campo(18);
    private final JTextField txtApellidos = Ui.campo(18);
    private final JTextField txtFecha = Ui.campo(10);
    private final JComboBox<String> cboGenero = Ui.combo("Masculino", "Femenino", "Otro");
    private final JComboBox<String> cboSangre = Ui.combo("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-");
    private final JTextField txtTelefono = Ui.campo(12);
    private final JTextField txtEmail = Ui.campo(18);
    private final JTextField txtDireccion = Ui.campo(24);
    private final JTextField txtAlergias = Ui.campo(18);
    private final JCheckBox chkAsegurado = new JCheckBox("Paciente asegurado");

    public DialogoPaciente(Window propietario, Paciente paciente) {
        super(propietario,
                paciente == null ? "Nuevo paciente" : "Editar paciente",
                paciente == null ? "Complete la ficha del paciente." : "Actualice los datos del paciente.");
        this.original = paciente;

        chkAsegurado.setOpaque(false);
        chkAsegurado.setFont(Estilo.BASE);

        agregar(rejilla(
                Ui.campoConEtiqueta("Documento (DNI)", txtDocumento, 200),
                Ui.campoConEtiqueta("Fecha de nacimiento (dd/MM/yyyy)", txtFecha, 200)));
        agregar(rejilla(
                Ui.campoConEtiqueta("Nombres", txtNombres, 220),
                Ui.campoConEtiqueta("Apellidos", txtApellidos, 220)));
        agregar(rejilla(
                Ui.campoConEtiqueta("Género", cboGenero, 160),
                Ui.campoConEtiqueta("Tipo de sangre", cboSangre, 120),
                Ui.campoConEtiqueta("Teléfono", txtTelefono, 160)));
        agregarCampo("Correo electrónico", txtEmail);
        agregarCampo("Dirección", txtDireccion);
        agregarCampo("Alergias conocidas", txtAlergias);
        agregar(chkAsegurado);

        if (paciente != null) {
            txtDocumento.setText(paciente.getDocumento());
            txtNombres.setText(paciente.getNombres());
            txtApellidos.setText(paciente.getApellidos());
            txtFecha.setText(Fechas.fecha(paciente.getFechaNacimiento()));
            cboGenero.setSelectedItem(paciente.getGenero().getEtiqueta());
            cboSangre.setSelectedItem(paciente.getTipoSangre());
            txtTelefono.setText(paciente.getTelefono());
            txtEmail.setText(paciente.getEmail());
            txtDireccion.setText(paciente.getDireccion());
            txtAlergias.setText(paciente.getAlergias());
            chkAsegurado.setSelected(paciente.isAsegurado());
        } else {
            txtFecha.setText(Fechas.fecha(LocalDate.now().minusYears(30)));
            txtAlergias.setText("Ninguna");
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        Paciente paciente = new Paciente();
        paciente.setId(original == null ? 0 : original.getId());
        paciente.setDocumento(txtDocumento.getText());
        paciente.setNombres(txtNombres.getText());
        paciente.setApellidos(txtApellidos.getText());
        paciente.setFechaNacimiento(Fechas.parsearFecha(txtFecha.getText()));
        paciente.setGenero(Genero.desde((String) cboGenero.getSelectedItem()));
        paciente.setTipoSangre((String) cboSangre.getSelectedItem());
        paciente.setTelefono(txtTelefono.getText());
        paciente.setEmail(txtEmail.getText());
        paciente.setDireccion(txtDireccion.getText());
        paciente.setAlergias(txtAlergias.getText());
        paciente.setAsegurado(chkAsegurado.isSelected());
        paciente.setCreadoEn(original == null ? LocalDate.now() : original.getCreadoEn());
        servicio.guardar(paciente);
    }
}
