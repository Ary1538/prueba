package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.servicio.ServicioPacientes;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo de registro y administración de pacientes.
 *
 * @author Equipo SGH
 */
public class PanelPacientes extends JPanel implements Recargable {

    private final ServicioPacientes servicio = new ServicioPacientes();
    private final JTable tabla = Ui.tablaNueva("Documento", "Paciente", "Edad", "Género", "Teléfono",
            "Sangre", "Alergias", "Seguro");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Paciente> datos = new ArrayList<>();
    private final JTextField txtBuscar = Ui.campo(16);
    private final JLabel lblResultados = Ui.etiqueta(" ");
    private final Boton btnNuevo = new Boton("Nuevo paciente", Boton.Tipo.PRIMARIO);
    private final Boton btnEditar = new Boton("Editar", Boton.Tipo.SECUNDARIO);
    private final Boton btnEliminar = new Boton("Eliminar", Boton.Tipo.PELIGRO);
    private final Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);

    public PanelPacientes() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Boton btnBuscar = new Boton("Buscar", Boton.Tipo.SECUNDARIO);
        Boton btnLimpiar = new Boton("Limpiar", Boton.Tipo.PLANO);
        JPanel filtros = Ui.fila(Ui.etiqueta("Buscar:"), txtBuscar, btnBuscar, btnLimpiar);
        add(Ui.tarjetaBarra(filtros, btnExportar, btnEliminar, btnEditar, btnNuevo), BorderLayout.NORTH);

        Ui.tabla(tabla);
        Ui.anchos(tabla, 100, 230, 85, 95, 115, 80, 165, 75);
        Ui.columnaEstado(tabla, 7);
        add(Ui.tarjetaTabla(tabla), BorderLayout.CENTER);
        lblResultados.setBorder(new EmptyBorder(0, 6, 0, 0));
        add(lblResultados, BorderLayout.SOUTH);

        boolean puedeEditar = Sesion.puedeEditar(Sesion.PACIENTES);
        btnNuevo.setEnabled(puedeEditar);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnNuevo.setToolTipText(puedeEditar ? "Registrar un nuevo paciente"
                : "Su rol no permite modificar pacientes");

        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> abrirFormulario(seleccionado()));
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "pacientes"));
        btnBuscar.addActionListener(e -> buscar());
        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cargar(servicio.listar());
        });
        txtBuscar.addActionListener(e -> buscar());

        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && seleccionado() != null && Sesion.puedeEditar(Sesion.PACIENTES)) {
                    abrirFormulario(seleccionado());
                }
            }
        });
    }

    @Override
    public void recargar() {
        cargar(servicio.listar());
    }

    private void buscar() {
        String texto = txtBuscar.getText();
        if (texto == null || texto.isBlank()) {
            cargar(servicio.listar());
        } else {
            cargar(servicio.buscar(texto));
        }
    }

    private void cargar(List<Paciente> pacientes) {
        datos.clear();
        datos.addAll(pacientes);
        modelo.setRowCount(0);
        for (Paciente paciente : pacientes) {
            modelo.addRow(new Object[]{
                paciente.getDocumento(),
                paciente.getNombreCompleto(),
                paciente.getEdad() + " años",
                paciente.getGenero().getEtiqueta(),
                paciente.getTelefono(),
                paciente.getTipoSangre(),
                paciente.getAlergias(),
                paciente.isAsegurado() ? "Sí" : "No"
            });
        }
        lblResultados.setText(pacientes.size() + " paciente(s) registrado(s)");
        lblResultados.setForeground(Estilo.TEXTO_SUAVE);
        actualizarBotones();
    }

    private Paciente seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < datos.size() ? datos.get(fila) : null;
    }

    private void actualizarBotones() {
        boolean puedeEditar = Sesion.puedeEditar(Sesion.PACIENTES);
        boolean hay = seleccionado() != null;
        btnEditar.setEnabled(puedeEditar && hay);
        btnEliminar.setEnabled(puedeEditar && hay);
    }

    private void abrirFormulario(Paciente paciente) {
        if (!Sesion.puedeEditar(Sesion.PACIENTES)) {
            Ui.error(this, "Su rol no tiene permiso para modificar pacientes.");
            return;
        }
        new DialogoPaciente(SwingUtilities.getWindowAncestor(this), paciente).mostrar();
        recargar();
    }

    private void eliminar() {
        Paciente paciente = seleccionado();
        if (paciente == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar el registro de " + paciente.getNombreCompleto() + "?")) {
            return;
        }
        try {
            servicio.eliminar(paciente.getId());
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
