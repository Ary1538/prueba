package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Administración de las cuentas de acceso al sistema (solo administradores).
 *
 * @author Equipo SGH
 */
public class PanelUsuarios extends JPanel implements Recargable {

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final JTable tabla = Ui.tablaNueva("Usuario", "Nombre completo", "Rol", "Estado", "Creado");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Usuario> datos = new ArrayList<>();
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final Boton btnEditar = new Boton("Editar", Boton.Tipo.SECUNDARIO);
    private final Boton btnEliminar = new Boton("Eliminar", Boton.Tipo.PELIGRO);

    public PanelUsuarios() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Boton btnNuevo = new Boton("Nuevo usuario", Boton.Tipo.PRIMARIO);
        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        JPanel filtros = Ui.fila(Ui.etiqueta("Cuentas registradas en el sistema"));
        add(Ui.tarjetaBarra(filtros, btnExportar, btnEliminar, btnEditar, btnNuevo), BorderLayout.NORTH);

        Ui.anchos(tabla, 120, 240, 130, 80, 140);
        Ui.columnaEstado(tabla, 3);
        add(Ui.tarjetaTabla(tabla), BorderLayout.CENTER);
        lblResumen.setBorder(new EmptyBorder(0, 6, 0, 0));
        add(lblResumen, BorderLayout.SOUTH);

        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);

        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> abrirFormulario(seleccionado()));
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "usuarios"));
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
    }

    @Override
    public void recargar() {
        datos.clear();
        datos.addAll(servicio.listarUsuarios());
        modelo.setRowCount(0);
        for (Usuario usuario : datos) {
            modelo.addRow(new Object[]{
                usuario.getUsuario(),
                usuario.getNombre(),
                usuario.getRol().getEtiqueta(),
                usuario.isActivo() ? "Activo" : "Inactivo",
                Fechas.fechaHora(usuario.getCreadoEn())
            });
        }
        lblResumen.setText(datos.size() + " usuario(s) · Los cambios de contraseña usan PBKDF2-SHA256");
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
        actualizarBotones();
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < datos.size() ? datos.get(fila) : null;
    }

    private void actualizarBotones() {
        boolean hay = seleccionado() != null;
        boolean esActual = hay && Sesion.getUsuario() != null
                && seleccionado().getId() == Sesion.getUsuario().getId();
        btnEditar.setEnabled(hay);
        btnEliminar.setEnabled(hay && !esActual);
    }

    private void abrirFormulario(Usuario usuario) {
        new DialogoUsuario(SwingUtilities.getWindowAncestor(this), usuario).mostrar();
        recargar();
    }

    private void eliminar() {
        Usuario usuario = seleccionado();
        if (usuario == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar la cuenta de " + usuario.getUsuario() + "?")) {
            return;
        }
        try {
            servicio.eliminarUsuario(usuario.getId());
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
