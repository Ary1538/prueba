package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.EstadoCita;
import com.hospital.sgh.servicio.ServicioCitas;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Agenda de citas médicas con filtros por fecha y estado.
 *
 * @author Equipo SGH
 */
public class PanelCitas extends JPanel implements Recargable {

    private final ServicioCitas servicio = new ServicioCitas();
    private final JTable tabla = Ui.tablaNueva("Hora", "Paciente", "Médico", "Motivo", "Estado");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Cita> todos = new ArrayList<>();
    private final List<Cita> visibles = new ArrayList<>();
    private final JTextField txtFecha = Ui.campo(9);
    private final JComboBox<String> cboEstado = Ui.combo("Todos", "Programada", "Atendida", "Cancelada", "No asistió");
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final Boton btnNueva = new Boton("Nueva cita", Boton.Tipo.PRIMARIO);
    private final Boton btnAtender = new Boton("Atender", Boton.Tipo.SECUNDARIO);
    private final Boton btnCancelar = new Boton("Cancelar cita", Boton.Tipo.PELIGRO);

    public PanelCitas() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        txtFecha.setText(Fechas.fecha(LocalDate.now()));

        Boton btnHoy = new Boton("Hoy", Boton.Tipo.PLANO);
        JPanel filtros = Ui.fila(Ui.etiqueta("Fecha:"), txtFecha, btnHoy,
                Ui.etiqueta("Estado:"), cboEstado);
        Boton btnExportar = new Boton("Exportar CSV", Boton.Tipo.PLANO);
        add(Ui.tarjetaBarra(filtros, btnExportar, btnCancelar, btnAtender, btnNueva), BorderLayout.NORTH);

        Ui.anchos(tabla, 70, 250, 250, 260, 110);
        Ui.columnaEstado(tabla, 4);
        add(Ui.tarjetaTabla(tabla), BorderLayout.CENTER);
        lblResumen.setBorder(new EmptyBorder(0, 6, 0, 0));
        add(lblResumen, BorderLayout.SOUTH);

        boolean editaCitas = Sesion.puedeEditar(Sesion.CITAS);
        btnNueva.setEnabled(editaCitas);
        btnAtender.setEnabled(false);
        btnCancelar.setEnabled(false);

        btnNueva.addActionListener(e -> abrirFormulario(null));
        btnAtender.addActionListener(e -> atender());
        btnCancelar.addActionListener(e -> cancelar());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "citas_" + txtFecha.getText().replace('/', '-')));
        btnHoy.addActionListener(e -> {
            txtFecha.setText(Fechas.fecha(LocalDate.now()));
            recargar();
        });
        txtFecha.addActionListener(e -> recargar());
        cboEstado.addActionListener(e -> aplicarFiltro());

        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Cita cita = seleccionada();
                    if (cita != null && cita.getEstado() == EstadoCita.PROGRAMADA
                            && Sesion.puedeEditar(Sesion.CITAS)) {
                        abrirFormulario(cita);
                    }
                }
            }
        });

        JPopupMenu menu = new JPopupMenu();
        JMenuItem reprogramar = new JMenuItem("Reprogramar cita");
        reprogramar.addActionListener(e -> abrirFormulario(seleccionada()));
        JMenuItem noAsistio = new JMenuItem("Marcar como no asistió");
        noAsistio.addActionListener(e -> marcarNoAsistio());
        JMenuItem cancelarItem = new JMenuItem("Cancelar cita");
        cancelarItem.addActionListener(e -> cancelar());
        menu.add(reprogramar);
        menu.add(noAsistio);
        menu.addSeparator();
        menu.add(cancelarItem);
        tabla.setComponentPopupMenu(menu);
    }

    @Override
    public void recargar() {
        LocalDate fecha;
        try {
            fecha = Fechas.parsearFecha(txtFecha.getText());
        } catch (ReglaNegocioException ex) {
            fecha = LocalDate.now();
            txtFecha.setText(Fechas.fecha(fecha));
        }
        todos.clear();
        todos.addAll(servicio.listarPorFecha(fecha));
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String estado = (String) cboEstado.getSelectedItem();
        visibles.clear();
        for (Cita cita : todos) {
            if (estado == null || estado.equals("Todos") || cita.getEstado().getEtiqueta().equals(estado)) {
                visibles.add(cita);
            }
        }
        modelo.setRowCount(0);
        for (Cita cita : visibles) {
            modelo.addRow(new Object[]{
                Fechas.hora(cita.getHora()),
                cita.getPacienteNombre(),
                cita.getMedicoNombre(),
                cita.getMotivo(),
                cita.getEstado().getEtiqueta()
            });
        }
        long programadas = todos.stream().filter(c -> c.getEstado() == EstadoCita.PROGRAMADA).count();
        long atendidas = todos.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count();
        lblResumen.setText(visibles.size() + " cita(s) · " + programadas + " programada(s) · " + atendidas + " atendida(s)");
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
        actualizarBotones();
    }

    private Cita seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < visibles.size() ? visibles.get(fila) : null;
    }

    private void actualizarBotones() {
        Cita cita = seleccionada();
        boolean puedeEditar = Sesion.puedeEditar(Sesion.CITAS);
        boolean puedeAtender = Sesion.puedeEditar(Sesion.ATENCIONES);
        btnAtender.setEnabled(cita != null && cita.getEstado() == EstadoCita.PROGRAMADA && puedeAtender);
        btnCancelar.setEnabled(cita != null && puedeEditar
                && cita.getEstado() != EstadoCita.CANCELADA && cita.getEstado() != EstadoCita.ATENDIDA);
    }

    private void abrirFormulario(Cita cita) {
        if (!Sesion.puedeEditar(Sesion.CITAS)) {
            Ui.error(this, "Su rol no tiene permiso para modificar la agenda.");
            return;
        }
        LocalDate fecha = null;
        try {
            fecha = Fechas.parsearFecha(txtFecha.getText());
        } catch (ReglaNegocioException ignored) {
            fecha = LocalDate.now();
        }
        new DialogoCita(SwingUtilities.getWindowAncestor(this), cita, fecha).mostrar();
        recargar();
    }

    private void atender() {
        Cita cita = seleccionada();
        if (cita == null) {
            return;
        }
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            Ui.error(this, "Solo se pueden atender citas en estado programada.");
            return;
        }
        new DialogoAtencion(SwingUtilities.getWindowAncestor(this), cita).mostrar();
        recargar();
    }

    private void cancelar() {
        Cita cita = seleccionada();
        if (cita == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Cancelar la cita de " + cita.getPacienteNombre()
                + " a las " + Fechas.hora(cita.getHora()) + "?")) {
            return;
        }
        try {
            servicio.cancelar(cita);
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void marcarNoAsistio() {
        Cita cita = seleccionada();
        if (cita == null) {
            return;
        }
        try {
            servicio.marcarNoAsistio(cita);
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
