package com.hospital.sgh.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Círculo con las iniciales del usuario, usado en la barra superior.
 *
 * @author Equipo SGH
 */
public class Avatar extends JComponent {

    private String iniciales = "?";
    private Color fondo = Estilo.PRIMARIO;

    public Avatar(int diametro) {
        setPreferredSize(new Dimension(diametro, diametro));
        setMinimumSize(new Dimension(diametro, diametro));
        setMaximumSize(new Dimension(diametro, diametro));
    }

    public void setIniciales(String iniciales) {
        this.iniciales = iniciales == null || iniciales.isBlank() ? "?" : iniciales;
        repaint();
    }

    public void setFondo(Color fondo) {
        this.fondo = fondo;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int diametro = Math.min(getWidth(), getHeight());
        g2.setColor(fondo);
        g2.fillOval(0, 0, diametro - 1, diametro - 1);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.drawOval(0, 0, diametro - 1, diametro - 1);
        g2.setColor(Color.WHITE);
        g2.setFont(Estilo.NEGRITA.deriveFont(diametro * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        int x = (diametro - fm.stringWidth(iniciales)) / 2;
        int y = (diametro - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(iniciales, x, y);
        g2.dispose();
    }
}
