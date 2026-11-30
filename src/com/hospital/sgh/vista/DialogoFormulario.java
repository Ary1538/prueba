package com.hospital.sgh.vista;

import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;

/**
 * Diálogo base para formularios de alta y edición: encabezado, cuerpo
 * desplazable y botonera estándar.
 *
 * @author Equipo SGH
 */
public class DialogoFormulario extends JDialog {

    private final JPanel cuerpo = new JPanel();
    private final Boton btnGuardar = new Boton("Guardar", Boton.Tipo.PRIMARIO);
    private final Boton btnCancelar = new Boton("Cancelar", Boton.Tipo.SECUNDARIO);
    private Runnable accionGuardar;
    private String textoGuardar = "Guardar";

    public DialogoFormulario(Window propietario, String titulo, String subtitulo) {
        super(propietario, titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(new EmptyBorder(22, 26, 18, 26));

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);
        JLabel tituloLabel = Ui.titulo(titulo);
        tituloLabel.setFont(Estilo.TITULO.deriveFont(19f));
        encabezado.add(tituloLabel);
        if (subtitulo != null && !subtitulo.isBlank()) {
            encabezado.add(Box.createVerticalStrut(4));
            encabezado.add(Ui.etiqueta(subtitulo));
        }
        encabezado.setBorder(new EmptyBorder(0, 0, 18, 0));

        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBorder(new EmptyBorder(2, 2, 6, 2));

        JScrollPane scroll = Ui.scroll(cuerpo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        JPanel pie = Ui.filaDerecha(btnCancelar, btnGuardar);
        pie.setBorder(new EmptyBorder(14, 0, 0, 0));

        raiz.add(encabezado, BorderLayout.NORTH);
        raiz.add(scroll, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);

        getRootPane().setDefaultButton(btnGuardar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void setAccionGuardar(Runnable accionGuardar) {
        this.accionGuardar = accionGuardar;
    }

    public void setTextoGuardar(String texto) {
        this.textoGuardar = texto;
        btnGuardar.setText(texto);
    }

    public void setVisibleGuardar(boolean visible) {
        btnGuardar.setVisible(visible);
    }

    public Boton getBotonGuardar() {
        return btnGuardar;
    }

    protected JPanel getCuerpo() {
        return cuerpo;
    }

    protected void agregar(JComponent componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuerpo.add(componente);
        cuerpo.add(Box.createVerticalStrut(13));
    }

    /** Agrega una etiqueta y un campo que ocupa todo el ancho del formulario. */
    protected void agregarCampo(String etiqueta, JComponent campo) {
        agregarCampo(etiqueta, campo, 34);
    }

    protected void agregarCampo(String etiqueta, JComponent campo, int alto) {
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        campo.setPreferredSize(new Dimension(480, alto));
        agregar(Ui.campoConEtiqueta(etiqueta, campo));
    }

    /** Agrega una sección con título dentro del formulario. */
    protected void agregarSeccion(String titulo) {
        JLabel label = Ui.texto(titulo, Estilo.NEGRITA, Estilo.PRIMARIO);
        label.setBorder(new EmptyBorder(6, 0, 8, 0));
        agregar(label);
    }

    /** Distribuye varias celdas (etiqueta + campo) en una fila de igual ancho. */
    protected JPanel rejilla(Component... celdas) {
        JPanel fila = new JPanel(new GridLayout(1, celdas.length, 14, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        for (Component celda : celdas) {
            fila.add(celda);
        }
        return fila;
    }

    public void mostrar() {
        pack();
        int ancho = Math.max(getWidth(), 560);
        if (getHeight() > 720) {
            setSize(ancho, 720);
        } else {
            setSize(ancho, getHeight());
        }
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void guardar() {
        if (accionGuardar == null) {
            dispose();
            return;
        }
        btnGuardar.setEnabled(false);
        try {
            accionGuardar.run();
            dispose();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Ui.error(this, "Ocurrió un error inesperado: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            btnGuardar.setEnabled(true);
        }
    }
}
