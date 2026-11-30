package com.hospital.sgh.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.LayoutManager;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

/**
 * Fábrica de componentes y utilidades visuales compartidas por todas las
 * pantallas del sistema.
 *
 * @author Equipo SGH
 */
public final class Ui {

    private Ui() {
    }

    /* ------------------------------------------------------------------ */
    /*  Contenedores                                                       */
    /* ------------------------------------------------------------------ */
    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Estilo.FONDO);
        return panel;
    }

    public static JPanel transparente(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel fila(Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (Component componente : componentes) {
            panel.add(componente);
        }
        return panel;
    }

    public static JPanel filaDerecha(Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);
        for (Component componente : componentes) {
            panel.add(componente);
        }
        return panel;
    }

    /* ------------------------------------------------------------------ */
    /*  Etiquetas                                                          */
    /* ------------------------------------------------------------------ */
    public static JLabel texto(String texto) {
        return texto(texto, Estilo.BASE, Estilo.TEXTO);
    }

    public static JLabel texto(String texto, Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    public static JLabel titulo(String texto) {
        return texto(texto, Estilo.TITULO, Estilo.TEXTO);
    }

    public static JLabel subtitulo(String texto) {
        return texto(texto, Estilo.SUBTITULO, Estilo.TEXTO);
    }

    public static JLabel etiqueta(String texto) {
        return texto(texto, Estilo.ETIQUETA, Estilo.TEXTO_SUAVE);
    }

    public static JLabel insignia(String texto, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Estilo.PEQUENA.deriveFont(Font.BOLD));
        etiqueta.setForeground(color);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(mezclar(color, Color.WHITE, 0.88));
        etiqueta.setBorder(new EmptyBorder(3, 9, 3, 9));
        return etiqueta;
    }

    public static JPanel cabecera(String titulo, String subtitulo) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel tituloLabel = titulo(titulo);
        panel.add(tituloLabel);
        if (subtitulo != null && !subtitulo.isBlank()) {
            panel.add(Box.createVerticalStrut(4));
            panel.add(etiqueta(subtitulo));
        }
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    /* ------------------------------------------------------------------ */
    /*  Campos de entrada                                                  */
    /* ------------------------------------------------------------------ */
    public static JTextField campo(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setFont(Estilo.BASE);
        campo.setBackground(Color.WHITE);
        campo.setPreferredSize(new Dimension(Math.max(120, columnas * 8), 32));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                new EmptyBorder(6, 10, 6, 10)));
        return campo;
    }

    public static JPasswordField clave(int columnas) {
        JPasswordField campo = new JPasswordField(columnas);
        campo.setFont(Estilo.BASE);
        campo.setBackground(Color.WHITE);
        campo.setPreferredSize(new Dimension(Math.max(120, columnas * 8), 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                new EmptyBorder(6, 10, 6, 10)));
        return campo;
    }

    public static JTextArea area(int filas, int columnas) {
        JTextArea area = new JTextArea(filas, columnas);
        area.setFont(Estilo.BASE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                new EmptyBorder(8, 8, 8, 8)));
        return area;
    }

    public static JComboBox<String> combo(String... opciones) {
        JComboBox<String> combo = new JComboBox<>(opciones);
        combo.setFont(Estilo.BASE);
        combo.setBackground(Color.WHITE);
        return combo;
    }

    public static <T> JComboBox<T> combo(List<T> opciones) {
        JComboBox<T> combo = new JComboBox<>();
        for (T opcion : opciones) {
            combo.addItem(opcion);
        }
        combo.setFont(Estilo.BASE);
        combo.setBackground(Color.WHITE);
        return combo;
    }

    public static JPanel campoConEtiqueta(String etiqueta, JComponent campo) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = etiqueta(etiqueta);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(campo);
        return panel;
    }

    public static JPanel campoConEtiqueta(String etiqueta, JComponent campo, int ancho) {
        JPanel panel = campoConEtiqueta(etiqueta, campo);
        campo.setPreferredSize(new Dimension(ancho, 32));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        return panel;
    }

    /* ------------------------------------------------------------------ */
    /*  Tablas                                                             */
    /* ------------------------------------------------------------------ */
    public static JScrollPane scroll(Component vista) {
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static void tabla(JTable tabla) {
        tabla.setRowHeight(34);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(Estilo.TEXTO);
        tabla.setFont(Estilo.BASE);
        tabla.setAutoCreateRowSorter(false);
        tabla.setDefaultRenderer(Object.class, new RendererCelda());

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(cabecera.getPreferredSize().width, 36));
        cabecera.setDefaultRenderer(new RendererCabecera());
    }

    public static void anchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            TableColumn columna = tabla.getColumnModel().getColumn(i);
            if (anchos[i] <= 0) {
                columna.setMinWidth(0);
                columna.setMaxWidth(0);
                columna.setPreferredWidth(0);
            } else {
                columna.setPreferredWidth(anchos[i]);
                columna.setMinWidth(Math.max(46, (int) (anchos[i] * 0.72)));
            }
        }
    }

    public static void columnaMoneda(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new RendererMoneda());
    }

    public static void columnaEstado(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new RendererEstado());
    }

    public static void columnaDerecha(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new RendererDerecha());
    }

    /* ------------------------------------------------------------------ */
    /*  Diálogos                                                           */
    /* ------------------------------------------------------------------ */
    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar acción",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void espera(Component componente) {
        componente.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    }

    public static void normal(Component componente) {
        componente.setCursor(Cursor.getDefaultCursor());
    }

    /* ------------------------------------------------------------------ */
    /*  Utilidades de color                                                */
    /* ------------------------------------------------------------------ */
    public static Color mezclar(Color base, Color con, double proporcion) {
        double p = Math.max(0, Math.min(1, proporcion));
        int r = (int) (base.getRed() * (1 - p) + con.getRed() * p);
        int g = (int) (base.getGreen() * (1 - p) + con.getGreen() * p);
        int b = (int) (base.getBlue() * (1 - p) + con.getBlue() * p);
        return new Color(r, g, b);
    }

    public static JComponent separador() {
        JPanel linea = new JPanel();
        linea.setBackground(Estilo.BORDE);
        linea.setPreferredSize(new Dimension(1, 1));
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return linea;
    }

    /* ------------------------------------------------------------------ */
    /*  Tablas y encabezados de módulo                                     */
    /* ------------------------------------------------------------------ */
    public static javax.swing.table.DefaultTableModel modelo(String... columnas) {
        return new javax.swing.table.DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tablaNueva(String... columnas) {
        JTable tabla = new JTable(modelo(columnas));
        tabla(tabla);
        return tabla;
    }

    /** Envuelve una tabla en una tarjeta blanca con desplazamiento. */
    public static JPanel tarjetaTabla(JTable tabla) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        tarjeta.add(scroll(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    /** Encabezado estándar de módulo: título a la izquierda y acciones a la derecha. */
    public static JPanel encabezado(String titulo, String subtitulo, JComponent... acciones) {
        JPanel panel = transparente(new BorderLayout());
        panel.add(cabecera(titulo, subtitulo), BorderLayout.WEST);
        JPanel derecha = filaDerecha(acciones);
        derecha.setBorder(new EmptyBorder(6, 0, 0, 0));
        panel.add(derecha, BorderLayout.EAST);
        return panel;
    }

    /** Barra de herramientas blanca con controles a la izquierda y botones a la derecha. */
    public static JPanel tarjetaBarra(JComponent izquierda, JComponent... acciones) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(12, 0));
        tarjeta.setBorder(new EmptyBorder(12, 16, 12, 16));
        if (izquierda != null) {
            tarjeta.add(izquierda, BorderLayout.WEST);
        }
        tarjeta.add(filaDerecha(acciones), BorderLayout.EAST);
        return tarjeta;
    }

    public static JPanel espacioVertical(int alto) {
        JPanel espacio = new JPanel();
        espacio.setOpaque(false);
        espacio.setPreferredSize(new Dimension(1, alto));
        espacio.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        return espacio;
    }

    /* ------------------------------------------------------------------ */
    /*  Renderers                                                          */
    /* ------------------------------------------------------------------ */
    private static class RendererCelda extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            Component componente = super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(new EmptyBorder(0, 6, 0, 6));
            setFont(Estilo.BASE);
            if (!seleccionada) {
                componente.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                componente.setForeground(Estilo.TEXTO);
            }
            return componente;
        }
    }

    private static class RendererMoneda extends RendererCelda {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            Object mostrado = valor instanceof BigDecimal ? Dinero.numero((BigDecimal) valor) : valor;
            Component componente = super.getTableCellRendererComponent(tabla, mostrado, seleccionada, foco, fila, columna);
            setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
            return componente;
        }
    }

    private static class RendererDerecha extends RendererCelda {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            Component componente = super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
            return componente;
        }
    }

    private static class RendererEstado extends RendererCelda {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            Component componente = super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            String texto = valor == null ? "" : valor.toString();
            if (!seleccionada) {
                componente.setForeground(colorEstado(texto));
            }
            setFont(Estilo.PEQUENA.deriveFont(Font.BOLD));
            return componente;
        }
    }

    private static class RendererCabecera extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(new Color(0xF8FAFC));
            etiqueta.setForeground(Estilo.TEXTO_SUAVE);
            etiqueta.setFont(Estilo.ETIQUETA.deriveFont(Font.BOLD));
            etiqueta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE),
                    new EmptyBorder(8, 8, 8, 8)));
            return etiqueta;
        }
    }

    public static Color colorEstado(String estado) {
        if (estado == null) {
            return Estilo.TEXTO;
        }
        String valor = estado.toUpperCase(java.util.Locale.ROOT);
        switch (valor) {
            case "ATENDIDA":
            case "PAGADA":
            case "ACTIVA":
            case "DISPONIBLE":
            case "ALTA":
            case "ACTIVO":
            case "SI":
                return Estilo.EXITO;
            case "PROGRAMADA":
            case "PENDIENTE":
                return Estilo.ALERTA;
            case "CANCELADA":
            case "NO ASISTIÓ":
            case "NO_ASISTIO":
            case "ANULADA":
            case "MANTENIMIENTO":
            case "INACTIVO":
            case "NO":
                return Estilo.PELIGRO;
            case "OCUPADA":
                return Estilo.INFO;
            case "OK":
                return Estilo.EXITO;
            case "STOCK BAJO":
            case "POR VENCER":
                return Estilo.ALERTA;
            case "VENCIDO":
                return Estilo.PELIGRO;
            default:
                return Estilo.TEXTO;
        }
    }
}
