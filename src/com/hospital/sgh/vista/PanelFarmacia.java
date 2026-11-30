package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.servicio.ServicioFarmacia;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Inventario de farmacia, alertas de stock y venta de medicamentos.
 *
 * @author Equipo SGH
 */
public class PanelFarmacia extends JPanel implements Recargable {

    private final ServicioFarmacia servicio = new ServicioFarmacia();
    private final JTable tabla = Ui.tablaNueva("Código", "Medicamento", "Presentación", "Laboratorio",
            "Precio", "Stock", "Mínimo", "Vencimiento", "Estado");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Medicamento> todos = new ArrayList<>();
    private final List<Medicamento> visibles = new ArrayList<>();
    private final JTextField txtBuscar = Ui.campo(16);
    private final JComboBox<String> cboFiltro = Ui.combo("Todos", "Stock bajo", "Por vencer");
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final Boton btnNuevo = new Boton("Nuevo", Boton.Tipo.PRIMARIO);
    private final Boton btnEditar = new Boton("Editar", Boton.Tipo.SECUNDARIO);
    private final Boton btnEliminar = new Boton("Eliminar", Boton.Tipo.PELIGRO);
    private final Boton btnVender = new Boton("Vender", Boton.Tipo.PRIMARIO);

    public PanelFarmacia() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        JPanel filtros = Ui.fila(Ui.etiqueta("Buscar:"), txtBuscar, cboFiltro);
        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        add(Ui.tarjetaBarra(filtros, btnExportar, btnEliminar, btnEditar, btnVender, btnNuevo), BorderLayout.NORTH);

        Ui.anchos(tabla, 85, 200, 125, 115, 70, 65, 65, 100, 90);
        Ui.columnaMoneda(tabla, 4);
        Ui.columnaEstado(tabla, 8);
        add(Ui.tarjetaTabla(tabla), BorderLayout.CENTER);
        lblResumen.setBorder(new EmptyBorder(0, 6, 0, 0));
        add(lblResumen, BorderLayout.SOUTH);

        boolean edita = Sesion.puedeEditar(Sesion.FARMACIA);
        btnNuevo.setEnabled(edita);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnVender.setEnabled(edita);

        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> abrirFormulario(seleccionado()));
        btnEliminar.addActionListener(e -> eliminar());
        btnVender.addActionListener(e -> vender());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "inventario_farmacia"));
        cboFiltro.addActionListener(e -> aplicarFiltro());
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltro();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> {
            boolean hay = seleccionado() != null;
            btnEditar.setEnabled(edita && hay);
            btnEliminar.setEnabled(edita && hay);
        });
    }

    @Override
    public void recargar() {
        todos.clear();
        todos.addAll(servicio.listar());
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        visibles.clear();
        for (Medicamento medicamento : todos) {
            String texto = (medicamento.getNombre() + " " + medicamento.getCodigo() + " "
                    + medicamento.getLaboratorio() + " " + medicamento.getPresentacion()).toLowerCase();
            String buscar = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
            boolean coincideTexto = buscar.isEmpty() || texto.contains(buscar);
            boolean coincideFiltro = true;
            String filtro = (String) cboFiltro.getSelectedItem();
            if ("Stock bajo".equals(filtro)) {
                coincideFiltro = medicamento.isStockBajo();
            } else if ("Por vencer".equals(filtro)) {
                coincideFiltro = medicamento.isPorVencer();
            }
            if (coincideTexto && coincideFiltro) {
                visibles.add(medicamento);
            }
        }
        modelo.setRowCount(0);
        for (Medicamento medicamento : visibles) {
            modelo.addRow(new Object[]{
                medicamento.getCodigo(),
                medicamento.getNombre(),
                medicamento.getPresentacion(),
                medicamento.getLaboratorio(),
                medicamento.getPrecio(),
                medicamento.getStock(),
                medicamento.getStockMinimo(),
                Fechas.fecha(medicamento.getVencimiento()),
                estado(medicamento)
            });
        }
        lblResumen.setText(todos.size() + " medicamento(s) · " + servicio.listarStockBajo().size()
                + " con stock bajo · Inventario valorizado: " + Dinero.formato(servicio.valorInventario()));
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
    }

    private String estado(Medicamento medicamento) {
        if (medicamento.getDiasParaVencer() < 0) {
            return "Vencido";
        }
        if (medicamento.isStockBajo()) {
            return "Stock bajo";
        }
        if (medicamento.isPorVencer()) {
            return "Por vencer";
        }
        return "OK";
    }

    private Medicamento seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < visibles.size() ? visibles.get(fila) : null;
    }

    private void abrirFormulario(Medicamento medicamento) {
        if (!Sesion.puedeEditar(Sesion.FARMACIA)) {
            Ui.error(this, "Su rol no tiene permiso para modificar el inventario.");
            return;
        }
        new DialogoMedicamento(SwingUtilities.getWindowAncestor(this), medicamento).mostrar();
        recargar();
    }

    private void vender() {
        if (!Sesion.puedeEditar(Sesion.FARMACIA)) {
            Ui.error(this, "Su rol no tiene permiso para registrar ventas.");
            return;
        }
        new DialogoVenta(SwingUtilities.getWindowAncestor(this)).mostrar();
        recargar();
    }

    private void eliminar() {
        Medicamento medicamento = seleccionado();
        if (medicamento == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar " + medicamento.getNombre() + " del inventario?")) {
            return;
        }
        try {
            servicio.eliminar(medicamento.getId());
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
