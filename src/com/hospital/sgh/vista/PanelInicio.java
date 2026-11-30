package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.EstadoCama;
import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.servicio.ServicioCitas;
import com.hospital.sgh.servicio.ServicioFarmacia;
import com.hospital.sgh.servicio.ServicioHospitalizacion;
import com.hospital.sgh.servicio.ServicioReportes;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.Tarjeta;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de control con los indicadores principales del hospital.
 *
 * @author Equipo SGH
 */
public class PanelInicio extends JPanel implements Recargable {

    private final ServicioReportes reportes = new ServicioReportes();
    private final ServicioCitas citas = new ServicioCitas();
    private final ServicioHospitalizacion hospitalizacion = new ServicioHospitalizacion();
    private final ServicioFarmacia farmacia = new ServicioFarmacia();

    private final JLabel lblSaludo = Ui.titulo(" ");
    private final JLabel lblFecha = Ui.etiqueta(" ");
    private final JLabel valorPacientes = valorKpi();
    private final JLabel valorCitas = valorKpi();
    private final JLabel valorCamas = valorKpi();
    private final JLabel valorIngresos = valorKpi();
    private final JLabel lblBadgeCitas = Ui.insignia("0", Estilo.PRIMARIO);
    private final JTable tablaCitas = Ui.tablaNueva("Hora", "Paciente", "Médico", "Estado");
    private final DefaultTableModel modeloCitas = (DefaultTableModel) tablaCitas.getModel();
    private final JPanel panelOcupacion = new JPanel();
    private final JPanel panelStock = new JPanel();

    public PanelInicio() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JPanel saludo = new JPanel();
        saludo.setOpaque(false);
        saludo.setLayout(new BoxLayout(saludo, BoxLayout.Y_AXIS));
        lblSaludo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFecha.setAlignmentX(Component.LEFT_ALIGNMENT);
        saludo.add(lblSaludo);
        saludo.add(Box.createVerticalStrut(4));
        saludo.add(lblFecha);
        encabezado.add(saludo, BorderLayout.WEST);

        Boton agendar = new Boton("Agendar cita", Boton.Tipo.PRIMARIO);
        agendar.setEnabled(Sesion.puedeEditar(Sesion.CITAS));
        agendar.addActionListener(e -> {
            new DialogoCita(SwingUtilities.getWindowAncestor(this), null, LocalDate.now()).mostrar();
            recargar();
        });
        JPanel acciones = Ui.filaDerecha(agendar);
        acciones.setBorder(new javax.swing.border.EmptyBorder(6, 0, 0, 0));
        encabezado.add(acciones, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.setPreferredSize(new Dimension(0, 122));
        kpis.add(tarjetaKpi("Pacientes registrados", valorPacientes, "En la base de datos", Estilo.INFO));
        kpis.add(tarjetaKpi("Citas de hoy", valorCitas, "Programadas o atendidas", Estilo.PRIMARIO));
        kpis.add(tarjetaKpi("Camas ocupadas", valorCamas, "Ocupación actual", Estilo.AMBAR));
        kpis.add(tarjetaKpi("Ingresos del mes", valorIngresos, "Facturación acumulada", Estilo.EXITO));

        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridy = 0;
        restricciones.fill = GridBagConstraints.BOTH;
        restricciones.weighty = 1;

        JPanel inferior = new JPanel(new GridBagLayout());
        inferior.setOpaque(false);
        restricciones.gridx = 0;
        restricciones.weightx = 0.66;
        restricciones.insets = new Insets(0, 0, 0, 16);
        inferior.add(tarjetaCitas(), restricciones);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        JPanel ocupacion = tarjetaOcupacion();
        ocupacion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 268));
        ocupacion.setAlignmentX(Component.LEFT_ALIGNMENT);
        derecha.add(ocupacion);
        derecha.add(Box.createVerticalStrut(16));
        JPanel stock = tarjetaStock();
        stock.setAlignmentX(Component.LEFT_ALIGNMENT);
        derecha.add(stock);
        restricciones.gridx = 1;
        restricciones.weightx = 0.34;
        restricciones.insets = new Insets(0, 0, 0, 0);
        inferior.add(derecha, restricciones);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(kpis, BorderLayout.NORTH);
        centro.add(inferior, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private JLabel valorKpi() {
        return Ui.texto("—", new Font(Estilo.FAMILIA, Font.BOLD, 26), Estilo.TEXTO);
    }

    private JPanel tarjetaKpi(String titulo, JLabel valor, String detalle, Color acento) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new javax.swing.border.EmptyBorder(14, 16, 14, 16));
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        JLabel etiqueta = Ui.texto(titulo.toUpperCase(), new Font(Estilo.FAMILIA, Font.BOLD, 10), Estilo.TEXTO_SUAVE);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        valor.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pie = Ui.texto(detalle, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(etiqueta);
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(valor);
        contenido.add(Box.createVerticalGlue());
        contenido.add(pie);
        tarjeta.add(contenido, BorderLayout.CENTER);

        JPanel barra = new JPanel();
        barra.setBackground(acento);
        barra.setPreferredSize(new Dimension(0, 3));
        tarjeta.add(barra, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel tarjetaCitas() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(Ui.texto("Citas de hoy", Estilo.NEGRITA, Estilo.TEXTO), BorderLayout.WEST);
        cabecera.add(lblBadgeCitas, BorderLayout.EAST);
        tarjeta.add(cabecera, BorderLayout.NORTH);
        Ui.anchos(tablaCitas, 80, 245, 210, 125);
        Ui.columnaEstado(tablaCitas, 3);
        tarjeta.add(Ui.scroll(tablaCitas), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel tarjetaOcupacion() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JLabel titulo = Ui.texto("Ocupación de camas", Estilo.NEGRITA, Estilo.TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(titulo);
        cabecera.add(Box.createVerticalStrut(2));
        JLabel detalle = Ui.etiqueta("Distribución por estado");
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(detalle);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        panelOcupacion.setOpaque(false);
        panelOcupacion.setLayout(new BoxLayout(panelOcupacion, BoxLayout.Y_AXIS));
        tarjeta.add(panelOcupacion, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel tarjetaStock() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10));
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JLabel titulo = Ui.texto("Reposición de farmacia", Estilo.NEGRITA, Estilo.TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(titulo);
        cabecera.add(Box.createVerticalStrut(2));
        JLabel detalle = Ui.etiqueta("Medicamentos que requieren compra");
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(detalle);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        panelStock.setOpaque(false);
        panelStock.setLayout(new BoxLayout(panelStock, BoxLayout.Y_AXIS));
        tarjeta.add(Ui.scroll(panelStock), BorderLayout.CENTER);
        return tarjeta;
    }

    @Override
    public void recargar() {
        String nombre = Sesion.getUsuario() == null ? "" : Sesion.getUsuario().getNombre();
        String primerNombre = nombre.isBlank() ? "bienvenido" : nombre.split("\\s+")[0];
        lblSaludo.setText("Hola, " + primerNombre);
        lblFecha.setText(Fechas.fechaLarga(LocalDate.now()) + " · Hospital Nacional");

        valorPacientes.setText(String.valueOf(reportes.pacientesTotal()));
        valorCitas.setText(String.valueOf(reportes.citasHoy()));
        valorCamas.setText(hospitalizacion.camasOcupadas() + "/" + hospitalizacion.camasTotal());
        valorIngresos.setText(Dinero.formato(reportes.ingresosMes()));

        List<Cita> citasHoy = citas.listarHoy();
        modeloCitas.setRowCount(0);
        for (Cita cita : citasHoy) {
            modeloCitas.addRow(new Object[]{
                Fechas.hora(cita.getHora()),
                cita.getPacienteNombre(),
                cita.getMedicoNombre(),
                cita.getEstado().getEtiqueta()
            });
        }
        lblBadgeCitas.setText(citasHoy.size() + " citas");

        panelOcupacion.removeAll();
        int total = hospitalizacion.camasTotal();
        panelOcupacion.add(filaOcupacion("Disponibles",
                hospitalizacion.listarCamas().stream().filter(c -> c.getEstado() == EstadoCama.DISPONIBLE).count(),
                total, Estilo.EXITO));
        panelOcupacion.add(Box.createVerticalStrut(10));
        panelOcupacion.add(filaOcupacion("Ocupadas", hospitalizacion.camasOcupadas(), total, Estilo.INFO));
        panelOcupacion.add(Box.createVerticalStrut(10));
        panelOcupacion.add(filaOcupacion("Mantenimiento",
                hospitalizacion.listarCamas().stream().filter(c -> c.getEstado() == EstadoCama.MANTENIMIENTO).count(),
                total, Estilo.PELIGRO));
        panelOcupacion.revalidate();
        panelOcupacion.repaint();

        panelStock.removeAll();
        List<Medicamento> bajos = farmacia.listarStockBajo();
        if (bajos.isEmpty()) {
            panelStock.add(Ui.texto("Sin alertas de stock. Inventario valorizado: "
                    + Dinero.formato(farmacia.valorInventario()), Estilo.BASE, Estilo.EXITO));
        } else {
            int limite = Math.min(6, bajos.size());
            for (int i = 0; i < limite; i++) {
                panelStock.add(filaStock(bajos.get(i)));
                panelStock.add(Box.createVerticalStrut(6));
            }
        }
        panelStock.revalidate();
        panelStock.repaint();
    }

    private JPanel filaOcupacion(String etiqueta, long valor, int total, Color color) {
        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.setLayout(new BoxLayout(fila, BoxLayout.Y_AXIS));
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(Ui.texto(etiqueta, Estilo.PEQUENA, Estilo.TEXTO_SUAVE), BorderLayout.WEST);
        JLabel cantidad = Ui.texto(valor + " / " + total, Estilo.PEQUENA.deriveFont(Font.BOLD), Estilo.TEXTO);
        textos.add(cantidad, BorderLayout.EAST);
        textos.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.add(textos);
        fila.add(Box.createVerticalStrut(4));
        JProgressBar barra = new JProgressBar(0, Math.max(total, 1));
        barra.setValue((int) valor);
        barra.setForeground(color);
        barra.setBackground(new Color(0xE8EEF4));
        barra.setBorderPainted(false);
        barra.setPreferredSize(new Dimension(0, 7));
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.add(barra);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return fila;
    }

    private JPanel filaStock(Medicamento medicamento) {
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel nombre = Ui.texto(medicamento.getNombre(), Estilo.PEQUENA.deriveFont(Font.BOLD), Estilo.TEXTO);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel detalle = Ui.etiqueta("Stock " + medicamento.getStock() + " · mínimo " + medicamento.getStockMinimo());
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(nombre);
        textos.add(detalle);
        fila.add(textos, BorderLayout.CENTER);
        fila.add(Ui.insignia(medicamento.getStock() == 0 ? "AGOTADO" : "BAJO", Estilo.PELIGRO), BorderLayout.EAST);
        return fila;
    }
}
