package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.util.Validacion;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Formulario de alta y edición de especialidades médicas.
 *
 * @author Equipo SGH
 */
public class DialogoEspecialidad extends DialogoFormulario {

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Especialidad original;
    private final JTextField txtNombre = Ui.campo(20);
    private final JTextField txtCosto = Ui.campo(10);
    private final JTextArea txtDescripcion = Ui.area(3, 36);

    public DialogoEspecialidad(Window propietario, Especialidad especialidad) {
        super(propietario,
                especialidad == null ? "Nueva especialidad" : "Editar especialidad",
                "El costo de consulta se usa para facturar automáticamente.");
        this.original = especialidad;

        agregarCampo("Nombre", txtNombre);
        agregarCampo("Descripción", txtDescripcion, 76);
        agregarCampo("Costo de consulta (S/)", txtCosto);

        if (especialidad != null) {
            txtNombre.setText(especialidad.getNombre());
            txtDescripcion.setText(especialidad.getDescripcion());
            txtCosto.setText(String.valueOf(especialidad.getCostoConsulta()));
        } else {
            txtCosto.setText("60.00");
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        Especialidad especialidad = new Especialidad();
        especialidad.setId(original == null ? 0 : original.getId());
        especialidad.setNombre(txtNombre.getText());
        especialidad.setDescripcion(txtDescripcion.getText());
        especialidad.setCostoConsulta(Validacion.decimal(txtCosto.getText(), "Costo de consulta", 0, 100000));
        servicio.guardarEspecialidad(especialidad);
    }
}
