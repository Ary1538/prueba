package com.hospital.sgh.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Generación del icono de la aplicación en memoria (sin archivos externos).
 *
 * @author Equipo SGH
 */
public final class IconoApp {

    private IconoApp() {
    }

    public static BufferedImage crear(int lado) {
        BufferedImage imagen = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagen.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0x0B3B38));
        g2.fillRoundRect(0, 0, lado, lado, lado / 4, lado / 4);
        g2.setColor(Color.WHITE);
        int grosor = Math.max(4, lado / 6);
        int largo = (int) (lado * 0.56);
        g2.fillRoundRect((lado - grosor) / 2, (lado - largo) / 2, grosor, largo, grosor, grosor);
        g2.fillRoundRect((lado - largo) / 2, (lado - grosor) / 2, largo, grosor, grosor, grosor);
        g2.setColor(new Color(0x14B8A6));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, lado - 3, lado - 3, lado / 4, lado / 4);
        g2.dispose();
        return imagen;
    }
}
