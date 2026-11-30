package com.hospital.sgh.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Botón plano con bordes redondeados y estados de color propios de la
 * identidad visual del sistema.
 *
 * @author Equipo SGH
 */
public class Boton extends JButton {

    public enum Tipo {
        PRIMARIO, SECUNDARIO, PELIGRO, PLANO, NAV
    }

    private final Tipo tipo;
    private boolean activo;

    public Boton(String texto, Tipo tipo) {
        super(texto);
        this.tipo = tipo;
        setFont(Estilo.BOTON);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        if (tipo == Tipo.NAV) {
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        }
        getModel().addChangeListener(e -> actualizarColores());
        addPropertyChangeListener("enabled", e -> actualizarColores());
        actualizarColores();
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
        actualizarColores();
        repaint();
    }

    public boolean isActivo() {
        return activo;
    }

    private void actualizarColores() {
        super.setForeground(colorTexto());
    }

    private Color colorTexto() {
        if (!isEnabled()) {
            return new Color(0x94A3B8);
        }
        switch (tipo) {
            case PRIMARIO:
            case PELIGRO:
                return Color.WHITE;
            case NAV:
                return activo ? Color.WHITE : new Color(0xB7D3CF);
            case SECUNDARIO:
                return Estilo.PRIMARIO_OSCURO;
            default:
                return Estilo.TEXTO_SUAVE;
        }
    }

    private Color colorFondo() {
        if (!isEnabled()) {
            return new Color(0xE2E8F0);
        }
        ButtonModel modelo = getModel();
        switch (tipo) {
            case PRIMARIO:
                return modelo.isPressed() ? Estilo.PRIMARIO_OSCURO
                        : modelo.isRollover() ? new Color(0x0D6B63) : Estilo.PRIMARIO;
            case PELIGRO:
                return modelo.isPressed() ? new Color(0x991B1B)
                        : modelo.isRollover() ? Estilo.PELIGRO : new Color(0xDC2626);
            case SECUNDARIO:
                return modelo.isPressed() ? new Color(0xCBD5E1)
                        : modelo.isRollover() ? new Color(0xD7E0EA) : new Color(0xE8EEF4);
            case NAV:
                if (activo) {
                    return Estilo.SIDEBAR_ACTIVO;
                }
                return modelo.isRollover() ? new Color(0x0F4D48) : null;
            default:
                return modelo.isRollover() ? new Color(0xE8EEF4) : null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fondo = colorFondo();
        if (fondo != null) {
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
