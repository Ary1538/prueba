package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.Consulta;
import com.hospital.sgh.modelo.EstadoCita;
import com.hospital.sgh.servicio.ServicioAtencion;
import com.hospital.sgh.servicio.ServicioCitas;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.Tarjeta;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo de atenciones médicas: consultas registradas y detalle clínico.
 *
 * @author Equipo SGH
 */
public class PanelAtenciones extends JPanel implements Recargable {

    private final ServicioAtencion servicio = new ServicioAtencion();
    private final ServicioCitas servicioCitas = new ServicioCitas();
    private final JTable tabla = Ui.tablaNueva("Fecha", "Paciente", "Médico", "Especialidad", "Diagnóstico", "Costo");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Consulta> todos = new ArrayList<>();
    private final List<Consulta> visibles = new ArrayList<>();
    private final JTextField txtBuscar = Ui.campo(20);
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final JTextArea txtDiagnostico = areaDetalle();
    private final JTextArea txtTratamiento = areaDetalle();
    private final JTextArea txtSignos = areaDetalle();

    public PanelAtenciones() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Boton btnAtender = new Boton("Atender cita", Boton.Tipo.PRIMARIO);
        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        JPanel filtros = Ui.fila(Ui.etiqueta("Buscar:"), txtBuscar);
        btnAtender.setEnabled(Sesion.puedeEditar(Sesion.ATENCIONES));
        add(Ui.tarjetaBarra(filtros, btnExportar, btnAtender), BorderLayout.NORTH);

        Ui.anchos(tabla, 100, 220, 210, 140, 250, 85);
        Ui.columnaMoneda(tabla, 5);
        add(Ui.tarjetaTabla(tabla), BorderLayout.CENTER);

        Tarjeta detalle = new Tarjeta(new BorderLayout());
        detalle.setPreferredSize(new Dimension(0, 168));
        JPanel columnas = new JPanel(new GridLayout(1, 3, 18, 0));
        columnas.setOpaque(false);
        columnas.add(columnaDetalle("Diagnóstico", txtDiagnostico));
        columnas.add(columnaDetalle("Tratamiento / indicaciones", txtTratamiento));
        columnas.add(columnaDetalle("Signos vitales y datos", txtSignos));
        detalle.add(columnas, BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        lblResumen.setText("Seleccione una atención para ver el detalle clínico.");
        lblResumen.setBorder(new EmptyBorder(0, 6, 0, 0));
        sur.add(lblResumen, BorderLayout.NORTH);
        sur.add(detalle, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        btnAtender.addActionListener(e -> atenderCita());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "atenciones"));
        txtBuscar.addActionListener(e -> aplicarFiltro());
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltro();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDetalle());
    }

    @Override
    public void recargar() {
        todos.clear();
        todos.addAll(servicio.listarRecientes(300));
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        visibles.clear();
        for (Consulta consulta : todos) {
            String texto = (consulta.getPacienteNombre() + " " + consulta.getMedicoNombre() + " "
                    + consulta.getEspecialidad() + " " + consulta.getDiagnostico()).toLowerCase();
            if (filtro.isEmpty() || texto.contains(filtro)) {
                visibles.add(consulta);
            }
        }
        modelo.setRowCount(0);
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (Consulta consulta : visibles) {
            modelo.addRow(new Object[]{
                Fechas.fecha(consulta.getFecha()),
                consulta.getPacienteNombre(),
                consulta.getMedicoNombre(),
                consulta.getEspecialidad(),
                consulta.getDiagnostico(),
                consulta.getCosto()
            });
            total = total.add(consulta.getCosto() == null ? java.math.BigDecimal.ZERO : consulta.getCosto());
        }
        lblResumen.setText(visibles.size() + " atención(es) · Total consultas: " + Dinero.formato(total));
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            txtDiagnostico.setText("Seleccione una atención de la lista para ver el diagnóstico.");
            txtTratamiento.setText("—");
            txtSignos.setText("—");
            return;
        }
        Consulta consulta = visibles.get(fila);
        txtDiagnostico.setText("Motivo: " + consulta.getMotivo() + "\n\n" + consulta.getDiagnostico());
        String tratamiento = consulta.getTratamiento() == null ? "—" : consulta.getTratamiento();
        if (consulta.getObservaciones() != null && !consulta.getObservaciones().isBlank()) {
            tratamiento += "\n\nObservaciones: " + consulta.getObservaciones();
        }
        txtTratamiento.setText(tratamiento);
        txtSignos.setText("Fecha: " + Fechas.fecha(consulta.getFecha())
                + "\nPresión arterial: " + valor(consulta.getPresionArterial())
                + "\nTemperatura: " + valor(consulta.getTemperatura() == null ? null : consulta.getTemperatura() + " °C")
                + "\nPeso: " + valor(consulta.getPeso() == null ? null : consulta.getPeso() + " kg")
                + "\nTalla: " + valor(consulta.getTalla() == null ? null : consulta.getTalla() + " cm")
                + "\nCosto: " + Dinero.formato(consulta.getCosto()));
    }

    private String valor(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }

    private void atenderCita() {
        List<Cita> programadas = new ArrayList<>();
        for (Cita cita : servicioCitas.listarPorFecha(LocalDate.now())) {
            if (cita.getEstado() == EstadoCita.PROGRAMADA) {
                programadas.add(cita);
            }
        }
        if (programadas.isEmpty()) {
            Ui.info(this, "No hay citas programadas para hoy.\nAgende una cita en el módulo Citas.");
            return;
        }
        String[] opciones = new String[programadas.size()];
        for (int i = 0; i < programadas.size(); i++) {
            Cita cita = programadas.get(i);
            opciones[i] = Fechas.hora(cita.getHora()) + " · " + cita.getPacienteNombre()
                    + " · " + cita.getMedicoNombre();
        }
        Object seleccion = JOptionPane.showInputDialog(this,
                "Seleccione la cita que desea atender:", "Atender cita",
                JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (seleccion == null) {
            return;
        }
        int indice = Arrays.asList(opciones).indexOf(seleccion);
        if (indice < 0) {
            return;
        }
        new DialogoAtencion(SwingUtilities.getWindowAncestor(this), programadas.get(indice)).mostrar();
        recargar();
    }

    private JTextArea areaDetalle() {
        JTextArea area = Ui.area(4, 30);
        area.setEditable(false);
        area.setBackground(java.awt.Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    private JPanel columnaDetalle(String titulo, JTextArea area) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = Ui.texto(titulo, Estilo.PEQUENA.deriveFont(java.awt.Font.BOLD), Estilo.PRIMARIO);
        label.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        javax.swing.JScrollPane scroll = Ui.scroll(area);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(scroll);
        return panel;
    }
}
