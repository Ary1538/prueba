package com.hospital.sgh.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Isotipo del Sistema de Gestión Hospitalaria: cruz médica sobre cuadrado
 * redondeado.
 *
 * @author Equipo SGH
 */
public class LogoSGH extends JComponent {

    private final int tamano;
    private Color fondo = Color.WHITE;
    private Color cruz = Estilo.PRIMARIO;

    public LogoSGH(int tamano) {
        this.tamano = tamano;
        setPreferredSize(new Dimension(tamano, tamano));
        setMinimumSize(new Dimension(tamano, tamano));
        setMaximumSize(new Dimension(tamano, tamano));
    }

    public void setColores(Color fondo, Color cruz) {
        this.fondo = fondo;
        this.cruz = cruz;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int lado = Math.min(getWidth(), getHeight());
        int radio = lado / 4;
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, lado - 1, lado - 1, radio, radio);

        int grosor = Math.max(4, (int) (lado * 0.18));
        int largo = (int) (lado * 0.52);
        int centro = lado / 2;
        g2.setColor(cruz);
        g2.fillRoundRect(centro - grosor / 2, centro - largo / 2, grosor, largo, grosor, grosor);
        g2.fillRoundRect(centro - largo / 2, centro - grosor / 2, largo, grosor, grosor, grosor);

        g2.setColor(new Color(255, 255, 255, 40));
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawRoundRect(0, 0, lado - 1, lado - 1, radio, radio);
        g2.dispose();
    }
}
