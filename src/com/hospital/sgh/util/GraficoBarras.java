package com.hospital.sgh.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.JComponent;

/**
 * Gráfico de barras simple dibujado con Java2D (sin librerías externas).
 *
 * @author Equipo SGH
 */
public class GraficoBarras extends JComponent {

    private Map<String, Double> datos = new LinkedHashMap<>();
    private Color color = Estilo.PRIMARIO;
    private String prefijo = "";
    private String tituloEjeY = "";

    public GraficoBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(460, 260));
    }

    public void setDatos(Map<String, Double> datos) {
        this.datos = datos == null ? new TreeMap<>() : new LinkedHashMap<>(datos);
        repaint();
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    public void setPrefijo(String prefijo) {
        this.prefijo = prefijo == null ? "" : prefijo;
        repaint();
    }

    public void setTituloEjeY(String tituloEjeY) {
        this.tituloEjeY = tituloEjeY == null ? "" : tituloEjeY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        int margenIzq = 48;
        int margenDer = 16;
        int margenSup = 24;
        int margenInf = 46;
        int areaAncho = Math.max(10, ancho - margenIzq - margenDer);
        int areaAlto = Math.max(10, alto - margenSup - margenInf);

        if (datos.isEmpty()) {
            g2.setColor(Estilo.TEXTO_SUAVE);
            g2.setFont(Estilo.BASE);
            g2.drawString("Sin datos para mostrar", margenIzq, alto / 2);
            g2.dispose();
            return;
        }

        double maximo = 0;
        for (Double valor : datos.values()) {
            maximo = Math.max(maximo, valor == null ? 0 : valor);
        }
        if (maximo <= 0) {
            maximo = 1;
        }
        double escala = Math.pow(10, Math.floor(Math.log10(maximo)));
        double paso = escala;
        int divisiones = 4;
        maximo = Math.ceil(maximo / paso) * paso;
        while (maximo / paso > 6) {
            paso += escala;
            maximo = Math.ceil(maximo / paso) * paso;
        }

        g2.setFont(Estilo.PEQUENA);
        g2.setStroke(new BasicStroke(1f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= divisiones; i++) {
            int y = margenSup + areaAlto - (int) (areaAlto * i / (double) divisiones);
            double valor = maximo * i / divisiones;
            g2.setColor(new Color(0xEDF1F5));
            g2.drawLine(margenIzq, y, margenIzq + areaAncho, y);
            g2.setColor(Estilo.TEXTO_SUAVE);
            String etiqueta = prefijo + abreviar(valor);
            g2.drawString(etiqueta, margenIzq - fm.stringWidth(etiqueta) - 8, y + 4);
        }

        int n = datos.size();
        double espacio = areaAncho / (double) n;
        double anchoBarra = Math.max(10, Math.min(56, espacio * 0.55));
        int indice = 0;
        for (Map.Entry<String, Double> entrada : datos.entrySet()) {
            double valor = entrada.getValue() == null ? 0 : entrada.getValue();
            int alturaBarra = (int) Math.round(areaAlto * (valor / maximo));
            int x = (int) (margenIzq + espacio * indice + (espacio - anchoBarra) / 2);
            int y = margenSup + areaAlto - alturaBarra;
            g2.setColor(color);
            RoundRectangle2D barra = new RoundRectangle2D.Double(x, y, anchoBarra, alturaBarra, 8, 8);
            g2.fill(barra);

            g2.setColor(Estilo.TEXTO);
            g2.setFont(Estilo.PEQUENA.deriveFont(java.awt.Font.BOLD));
            String valorTexto = prefijo + abreviar(valor);
            g2.drawString(valorTexto, x + (int) ((anchoBarra - g2.getFontMetrics().stringWidth(valorTexto)) / 2.0), Math.max(margenSup + 10, y - 6));

            g2.setColor(Estilo.TEXTO_SUAVE);
            g2.setFont(Estilo.PEQUENA);
            String etiqueta = entrada.getKey();
            int anchoEtiqueta = g2.getFontMetrics().stringWidth(etiqueta);
            if (anchoEtiqueta > espacio - 4) {
                etiqueta = etiqueta.substring(0, Math.max(3, etiqueta.length() - 3)) + "…";
                anchoEtiqueta = g2.getFontMetrics().stringWidth(etiqueta);
            }
            g2.drawString(etiqueta, x + (int) ((anchoBarra - anchoEtiqueta) / 2.0), margenSup + areaAlto + 18);
            indice++;
        }

        g2.setColor(Estilo.BORDE);
        g2.drawLine(margenIzq, margenSup + areaAlto, margenIzq + areaAncho, margenSup + areaAlto);
        if (!tituloEjeY.isEmpty()) {
            g2.setColor(Estilo.TEXTO_SUAVE);
            g2.setFont(Estilo.PEQUENA);
            g2.drawString(tituloEjeY, margenIzq, 14);
        }
        g2.dispose();
    }

    private String abreviar(double valor) {
        if (valor >= 1_000_000) {
            return String.format("%.1fM", valor / 1_000_000.0);
        }
        if (valor >= 1_000) {
            return String.format("%.1fk", valor / 1_000.0);
        }
        if (valor == Math.rint(valor)) {
            return String.valueOf((long) valor);
        }
        return String.format("%.1f", valor);
    }
}
