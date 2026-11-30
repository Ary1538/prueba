package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.DetalleFactura;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Pago;
import com.hospital.sgh.servicio.ServicioFacturacion;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Tarjeta;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Facturación: comprobantes, detalle de líneas, pagos y anulación.
 *
 * @author Equipo SGH
 */
public class PanelFacturacion extends JPanel implements Recargable {

    private final ServicioFacturacion servicio = new ServicioFacturacion();
    private final JTable tabla = Ui.tablaNueva("Número", "Fecha", "Paciente", "Tipo", "Total", "Pagado", "Saldo", "Estado");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final JTable tablaDetalle = Ui.tablaNueva("Descripción", "Cant.", "Precio", "Subtotal");
    private final DefaultTableModel modeloDetalle = (DefaultTableModel) tablaDetalle.getModel();
    private final List<Factura> todos = new ArrayList<>();
    private final List<Factura> visibles = new ArrayList<>();
    private final JTextField txtBuscar = Ui.campo(16);
    private final JComboBox<String> cboEstado = Ui.combo("Todos", "Pendiente", "Pagada", "Anulada");
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final JLabel lblTituloDetalle = Ui.texto("Detalle de factura", Estilo.NEGRITA, Estilo.TEXTO);
    private final JLabel lblPaciente = Ui.etiqueta("—");
    private final JLabel lblSubtotal = Ui.etiqueta("—");
    private final JLabel lblIgv = Ui.etiqueta("—");
    private final JLabel lblTotal = Ui.texto("—", Estilo.NEGRITA, Estilo.TEXTO);
    private final JLabel lblPagado = Ui.etiqueta("—");
    private final JLabel lblSaldo = Ui.texto("—", Estilo.NEGRITA, Estilo.PELIGRO);
    private final JLabel lblPagos = Ui.etiqueta(" ");
    private final Boton btnPagar = new Boton("Registrar pago", Boton.Tipo.PRIMARIO);
    private final Boton btnAnular = new Boton("Anular", Boton.Tipo.PELIGRO);
    private JSplitPane divisor;
    private boolean divisorAjustado;

    public PanelFacturacion() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        JPanel filtros = Ui.fila(Ui.etiqueta("Buscar:"), txtBuscar, cboEstado);
        add(Ui.tarjetaBarra(filtros, btnExportar, btnAnular, btnPagar), BorderLayout.NORTH);

        Ui.anchos(tabla, 110, 85, 220, 120, 90, 85, 85, 85);
        Ui.columnaMoneda(tabla, 4);
        Ui.columnaMoneda(tabla, 5);
        Ui.columnaMoneda(tabla, 6);
        Ui.columnaEstado(tabla, 7);

        Tarjeta detalle = new Tarjeta(new BorderLayout(18, 0));
        detalle.setPreferredSize(new Dimension(0, 230));

        JPanel lineas = new JPanel(new BorderLayout(0, 8));
        lineas.setOpaque(false);
        JPanel cabeceraDetalle = new JPanel(new BorderLayout());
        cabeceraDetalle.setOpaque(false);
        cabeceraDetalle.add(lblTituloDetalle, BorderLayout.WEST);
        cabeceraDetalle.add(lblPaciente, BorderLayout.EAST);
        lineas.add(cabeceraDetalle, BorderLayout.NORTH);
        Ui.anchos(tablaDetalle, 300, 65, 85, 90);
        Ui.columnaMoneda(tablaDetalle, 2);
        Ui.columnaMoneda(tablaDetalle, 3);
        lineas.add(Ui.scroll(tablaDetalle), BorderLayout.CENTER);

        JPanel resumen = new JPanel();
        resumen.setOpaque(false);
        resumen.setLayout(new BoxLayout(resumen, BoxLayout.Y_AXIS));
        resumen.setPreferredSize(new Dimension(240, 0));
        resumen.add(filaResumen("Subtotal", lblSubtotal));
        resumen.add(filaResumen("IGV (18%)", lblIgv));
        resumen.add(filaResumen("Total", lblTotal));
        resumen.add(filaResumen("Pagado", lblPagado));
        resumen.add(filaResumen("Saldo", lblSaldo));
        resumen.add(Box.createVerticalStrut(8));
        resumen.add(lblPagos);

        detalle.add(lineas, BorderLayout.CENTER);
        detalle.add(resumen, BorderLayout.EAST);

        JPanel tarjetaTabla = Ui.tarjetaTabla(tabla);
        tarjetaTabla.setPreferredSize(new Dimension(600, 390));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tarjetaTabla, detalle);
        split.setBorder(null);
        split.setOpaque(false);
        split.setResizeWeight(0.62);
        split.setDividerSize(10);
        add(split, BorderLayout.CENTER);
        divisor = split;
        split.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (!divisorAjustado && divisor.getHeight() > 200) {
                    divisor.setDividerLocation(0.62);
                    divisorAjustado = true;
                }
            }
        });

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        lblResumen.setBorder(new EmptyBorder(2, 6, 0, 0));
        pie.add(lblResumen, BorderLayout.WEST);
        add(pie, BorderLayout.SOUTH);

        boolean edita = Sesion.puedeEditar(Sesion.FACTURACION);
        btnPagar.setEnabled(false);
        btnAnular.setEnabled(false);
        btnPagar.setToolTipText(edita ? "Registrar un pago sobre la factura seleccionada"
                : "Su rol no permite registrar pagos");

        btnPagar.addActionListener(e -> pagar());
        btnAnular.addActionListener(e -> anular());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "facturas"));
        cboEstado.addActionListener(e -> aplicarFiltro());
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
            mostrarDetalle();
            actualizarBotones();
        });
    }

    @Override
    public void recargar() {
        todos.clear();
        todos.addAll(servicio.listar(300));
        aplicarFiltro();
        lblResumen.setText(todos.size() + " factura(s) · Facturado del mes: "
                + Dinero.formato(servicio.totalFacturadoMes()) + " · Pendiente de cobro: "
                + Dinero.formato(servicio.totalPendiente()));
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String estado = (String) cboEstado.getSelectedItem();
        visibles.clear();
        for (Factura factura : todos) {
            boolean coincideTexto = texto.isEmpty()
                    || factura.getNumero().toLowerCase().contains(texto)
                    || (factura.getPacienteNombre() != null && factura.getPacienteNombre().toLowerCase().contains(texto));
            boolean coincideEstado = estado == null || "Todos".equals(estado)
                    || factura.getEstado().getEtiqueta().equals(estado);
            if (coincideTexto && coincideEstado) {
                visibles.add(factura);
            }
        }
        modelo.setRowCount(0);
        for (Factura factura : visibles) {
            modelo.addRow(new Object[]{
                factura.getNumero(),
                Fechas.fecha(factura.getFecha()),
                factura.getPacienteNombre(),
                factura.getTipo().getEtiqueta(),
                factura.getTotal(),
                factura.getPagado(),
                factura.getSaldo(),
                factura.getEstado().getEtiqueta()
            });
        }
        mostrarDetalle();
        actualizarBotones();
    }

    private Factura seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < visibles.size() ? visibles.get(fila) : null;
    }

    private void actualizarBotones() {
        Factura factura = seleccionada();
        boolean edita = Sesion.puedeEditar(Sesion.FACTURACION);
        btnPagar.setEnabled(edita && factura != null && factura.getEstado() == EstadoFactura.PENDIENTE);
        btnAnular.setEnabled(edita && factura != null
                && factura.getEstado() != EstadoFactura.ANULADA
                && (factura.getPagado() == null || factura.getPagado().compareTo(java.math.BigDecimal.ZERO) == 0));
    }

    private void mostrarDetalle() {
        Factura factura = seleccionada();
        modeloDetalle.setRowCount(0);
        if (factura == null) {
            lblPaciente.setText("—");
            lblSubtotal.setText("—");
            lblIgv.setText("—");
            lblTotal.setText("—");
            lblPagado.setText("—");
            lblSaldo.setText("—");
            lblPagos.setText(" ");
            return;
        }
        Factura completa = servicio.obtener(factura.getId());
        if (completa == null) {
            return;
        }
        lblPaciente.setText(completa.getPacienteNombre() + " · " + completa.getNumero());
        for (DetalleFactura detalle : completa.getDetalles()) {
            modeloDetalle.addRow(new Object[]{
                detalle.getDescripcion(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
            });
        }
        lblSubtotal.setText(Dinero.formato(completa.getSubtotal()));
        lblIgv.setText(Dinero.formato(completa.getIgv()));
        lblTotal.setText(Dinero.formato(completa.getTotal()));
        lblPagado.setText(Dinero.formato(completa.getPagado()));
        lblSaldo.setText(Dinero.formato(completa.getSaldo()));
        List<Pago> pagos = servicio.pagos(completa.getId());
        lblPagos.setText(pagos.size() + " pago(s) registrado(s)");
    }

    private JPanel filaResumen(String etiqueta, JLabel valor) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        fila.add(Ui.etiqueta(etiqueta), BorderLayout.WEST);
        valor.setHorizontalAlignment(JLabel.RIGHT);
        fila.add(valor, BorderLayout.EAST);
        return fila;
    }

    private void pagar() {
        Factura factura = seleccionada();
        if (factura == null) {
            return;
        }
        new DialogoPago(SwingUtilities.getWindowAncestor(this), factura).mostrar();
        recargar();
    }

    private void anular() {
        Factura factura = seleccionada();
        if (factura == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Anular la factura " + factura.getNumero() + "?\nEsta acción no se puede deshacer.")) {
            return;
        }
        try {
            servicio.anular(factura);
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
