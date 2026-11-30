package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cama;
import com.hospital.sgh.modelo.Hospitalizacion;
import com.hospital.sgh.servicio.ServicioHospitalizacion;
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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Control de internamientos y mapa de camas del hospital.
 *
 * @author Equipo SGH
 */
public class PanelHospitalizacion extends JPanel implements Recargable {

    private final ServicioHospitalizacion servicio = new ServicioHospitalizacion();
    private final JTable tabla = Ui.tablaNueva("Paciente", "Cama", "Médico responsable", "Ingreso",
            "Días", "Estimado");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final List<Hospitalizacion> datos = new ArrayList<>();
    private final JPanel camasPanel = new JPanel(new GridLayout(0, 2, 8, 8));
    private final JLabel lblResumen = Ui.etiqueta(" ");
    private final Boton btnAlta = new Boton("Dar de alta", Boton.Tipo.SECUNDARIO);
    private final Boton btnIngreso = new Boton("Nuevo ingreso", Boton.Tipo.PRIMARIO);

    public PanelHospitalizacion() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        camasPanel.setOpaque(false);

        Boton btnExportar = new Boton("Exportar CSV", Boton.Tipo.PLANO);
        add(Ui.tarjetaBarra(lblResumen, btnExportar, btnAlta, btnIngreso), BorderLayout.NORTH);

        Ui.anchos(tabla, 165, 55, 165, 90, 50, 85);
        Ui.columnaMoneda(tabla, 5);

        Tarjeta tarjetaCamas = new Tarjeta(new BorderLayout(0, 10));
        tarjetaCamas.add(Ui.texto("Mapa de camas", Estilo.NEGRITA, Estilo.TEXTO), BorderLayout.NORTH);
        JScrollPane scrollCamas = Ui.scroll(camasPanel);
        scrollCamas.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        tarjetaCamas.add(scrollCamas, BorderLayout.CENTER);
        tarjetaCamas.setPreferredSize(new Dimension(300, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, Ui.tarjetaTabla(tabla), tarjetaCamas);
        split.setBorder(null);
        split.setOpaque(false);
        split.setResizeWeight(0.72);
        split.setDividerSize(10);
        add(split, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> split.setDividerLocation(0.72));

        boolean edita = Sesion.puedeEditar(Sesion.HOSPITALIZACION);
        btnIngreso.setEnabled(edita);
        btnAlta.setEnabled(false);

        btnIngreso.addActionListener(e -> {
            new DialogoIngreso(SwingUtilities.getWindowAncestor(this)).mostrar();
            recargar();
        });
        btnAlta.addActionListener(e -> darAlta());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tabla, "hospitalizaciones"));
        tabla.getSelectionModel().addListSelectionListener(e -> {
            Hospitalizacion hospitalizacion = seleccionada();
            btnAlta.setEnabled(edita && hospitalizacion != null);
        });
    }

    @Override
    public void recargar() {
        datos.clear();
        datos.addAll(servicio.listarActivas());
        modelo.setRowCount(0);
        for (Hospitalizacion hospitalizacion : datos) {
            modelo.addRow(new Object[]{
                hospitalizacion.getPacienteNombre(),
                hospitalizacion.getCamaNumero(),
                hospitalizacion.getMedicoNombre(),
                Fechas.fecha(hospitalizacion.getFechaIngreso()),
                hospitalizacion.getDias(),
                hospitalizacion.getCostoEstimado()
            });
        }
        List<Cama> camas = servicio.listarCamas();
        camasPanel.removeAll();
        for (Cama cama : camas) {
            camasPanel.add(chipCama(cama));
        }
        camasPanel.revalidate();
        camasPanel.repaint();
        lblResumen.setText(datos.size() + " paciente(s) internado(s) · "
                + servicio.camasOcupadas() + " de " + servicio.camasTotal() + " camas ocupadas · "
                + servicio.camasDisponibles().size() + " disponibles");
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
        btnAlta.setEnabled(Sesion.puedeEditar(Sesion.HOSPITALIZACION) && seleccionada() != null);
    }

    private JPanel chipCama(Cama cama) {
        Color acento;
        switch (cama.getEstado()) {
            case OCUPADA:
                acento = Estilo.INFO;
                break;
            case MANTENIMIENTO:
                acento = Estilo.PELIGRO;
                break;
            default:
                acento = Estilo.EXITO;
        }
        JPanel chip = new JPanel();
        chip.setLayout(new javax.swing.BoxLayout(chip, javax.swing.BoxLayout.Y_AXIS));
        chip.setBackground(Ui.mezclar(acento, Color.WHITE, 0.92));
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.mezclar(acento, Color.WHITE, 0.55)),
                new EmptyBorder(8, 10, 8, 10)));

        JLabel numero = Ui.texto("Cama " + cama.getNumero(), Estilo.NEGRITA, Estilo.TEXTO);
        numero.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        chip.add(numero);

        JLabel estado = Ui.texto(cama.getEstado().getEtiqueta(),
                Estilo.PEQUENA.deriveFont(java.awt.Font.BOLD), acento);
        estado.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        chip.add(estado);
        chip.add(javax.swing.Box.createVerticalStrut(3));

        JLabel tipo = Ui.texto(cama.getTipo() + " · " + cama.getPiso(), Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
        tipo.setFont(Estilo.PEQUENA.deriveFont(10f));
        tipo.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        chip.add(tipo);

        JLabel costo = Ui.texto(Dinero.formato(cama.getCostoDia()) + " por día",
                Estilo.PEQUENA.deriveFont(10f), Estilo.TEXTO_SUAVE);
        costo.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        chip.add(costo);

        chip.setToolTipText("Cama " + cama.getNumero() + ": " + cama.getEstado().getEtiqueta());
        return chip;
    }

    private Hospitalizacion seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < datos.size() ? datos.get(fila) : null;
    }

    private void darAlta() {
        Hospitalizacion hospitalizacion = seleccionada();
        if (hospitalizacion == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Dar de alta a " + hospitalizacion.getPacienteNombre()
                + " de la cama " + hospitalizacion.getCamaNumero() + "?\n"
                + "Se emitirá la factura por " + hospitalizacion.getDias() + " día(s) de estancia.")) {
            return;
        }
        try {
            com.hospital.sgh.modelo.Factura factura = servicio.darAlta(hospitalizacion.getId());
            Ui.info(this, "Alta registrada correctamente.\n\nFactura generada: "
                    + factura.getNumero() + "\nTotal: " + Dinero.formato(factura.getTotal()));
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
