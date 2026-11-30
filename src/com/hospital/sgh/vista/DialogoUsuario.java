package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Rol;
import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.util.Arrays;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Formulario de alta y edición de usuarios del sistema.
 *
 * @author Equipo SGH
 */
public class DialogoUsuario extends DialogoFormulario {

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Usuario original;

    private final JTextField txtUsuario = Ui.campo(14);
    private final JTextField txtNombre = Ui.campo(24);
    private final JComboBox<Rol> cboRol = Ui.combo(Arrays.asList(Rol.values()));
    private final JCheckBox chkActivo = new JCheckBox("Usuario activo");
    private final JPasswordField txtClave = Ui.clave(14);
    private final JPasswordField txtConfirmar = Ui.clave(14);

    public DialogoUsuario(Window propietario, Usuario usuario) {
        super(propietario,
                usuario == null ? "Nuevo usuario" : "Editar usuario",
                usuario == null ? "Cree las credenciales de acceso al sistema."
                        : "Deje las contraseñas vacías para conservar la actual.");
        this.original = usuario;

        chkActivo.setOpaque(false);
        chkActivo.setFont(Estilo.BASE);
        chkActivo.setSelected(true);
        cboRol.setSelectedItem(Rol.RECEPCION);

        agregar(rejilla(
                Ui.campoConEtiqueta("Nombre de usuario", txtUsuario, 200),
                Ui.campoConEtiqueta("Rol", cboRol, 200)));
        agregarCampo("Nombre completo", txtNombre);
        agregar(rejilla(
                Ui.campoConEtiqueta(usuario == null ? "Contraseña" : "Nueva contraseña", txtClave, 200),
                Ui.campoConEtiqueta("Confirmar contraseña", txtConfirmar, 200)));
        JLabel ayuda = Ui.etiqueta("Mínimo 6 caracteres. En edición puede dejarse vacío.");
        ayuda.setBorder(new javax.swing.border.EmptyBorder(0, 0, 8, 0));
        agregar(ayuda);
        agregar(chkActivo);

        if (usuario != null) {
            txtUsuario.setText(usuario.getUsuario());
            txtNombre.setText(usuario.getNombre());
            cboRol.setSelectedItem(usuario.getRol());
            chkActivo.setSelected(usuario.isActivo());
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        String clave = new String(txtClave.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());
        if (!clave.equals(confirmar)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden.");
        }
        Usuario usuario = new Usuario();
        usuario.setId(original == null ? 0 : original.getId());
        usuario.setUsuario(txtUsuario.getText().trim());
        usuario.setNombre(txtNombre.getText());
        usuario.setRol((Rol) cboRol.getSelectedItem());
        usuario.setActivo(chkActivo.isSelected());
        servicio.guardarUsuario(usuario, clave);
    }
}
