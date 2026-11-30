package com.hospital.sgh.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Paleta de colores, tipografías y configuración visual del sistema.
 *
 * @author Equipo SGH
 */
public final class Estilo {

    /* ------------------------------------------------------------------ */
    /*  Paleta corporativa                                                 */
    /* ------------------------------------------------------------------ */
    public static final Color PRIMARIO = new Color(0x0F766E);
    public static final Color PRIMARIO_CLARO = new Color(0x14B8A6);
    public static final Color PRIMARIO_OSCURO = new Color(0x0B4F4A);
    public static final Color SIDEBAR = new Color(0x0B3B38);
    public static final Color SIDEBAR_ACTIVO = new Color(0x115E59);
    public static final Color FONDO = new Color(0xF1F5F9);
    public static final Color TARJETA = Color.WHITE;
    public static final Color TEXTO = new Color(0x0F172A);
    public static final Color TEXTO_SUAVE = new Color(0x64748B);
    public static final Color BORDE = new Color(0xE2E8F0);
    public static final Color INFO = new Color(0x0284C7);
    public static final Color EXITO = new Color(0x15803D);
    public static final Color ALERTA = new Color(0xB45309);
    public static final Color PELIGRO = new Color(0xB91C1C);
    public static final Color AMBAR = new Color(0xF59E0B);
    public static final Color SELECCION = new Color(0xCCFBF1);

    /* ------------------------------------------------------------------ */
    /*  Tipografías                                                        */
    /* ------------------------------------------------------------------ */
    public static final String FAMILIA = elegirFamilia();
    public static final Font BASE = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.BOLD, 15);
    public static final Font ETIQUETA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font NUMERO = new Font(FAMILIA, Font.BOLD, 28);
    public static final Font BOTON = new Font(FAMILIA, Font.BOLD, 12);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);

    private Estilo() {
    }

    private static String elegirFamilia() {
        String[] candidatas = {"Inter", "Segoe UI", "Cantarell", "Noto Sans", "DejaVu Sans", "Ubuntu", "SansSerif"};
        try {
            List<String> disponibles = new ArrayList<>();
            for (String nombre : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ROOT)) {
                disponibles.add(nombre.toLowerCase(Locale.ROOT));
            }
            for (String candidata : candidatas) {
                if (disponibles.contains(candidata.toLowerCase(Locale.ROOT))) {
                    return candidata;
                }
            }
        } catch (RuntimeException ignored) {
            // Sin entorno gráfico disponible: se usa la fuente lógica SansSerif.
        }
        return Font.SANS_SERIF;
    }

    /**
     * Instala el Look and Feel (Nimbus) y aplica la identidad visual del SGH.
     * Debe invocarse antes de crear cualquier componente Swing.
     */
    public static void aplicar() {
        Locale.setDefault(Locale.forLanguageTag("es-PE"));
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        configurarPredeterminados();
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Se mantiene el Look and Feel por defecto.
        }
        configurarPredeterminados();
        aplicarTipografiaGlobal();
    }

    private static void configurarPredeterminados() {
        UIManager.put("nimbusBase", PRIMARIO);
        UIManager.put("nimbusBlueGrey", new Color(0xE2E8F0));
        UIManager.put("nimbusSelection", PRIMARIO);
        UIManager.put("nimbusSelectionBackground", PRIMARIO);
        UIManager.put("nimbusFocus", PRIMARIO_CLARO);
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("nimbusOrange", AMBAR);
        UIManager.put("control", new Color(0xF8FAFC));
        UIManager.put("info", FONDO);
        UIManager.put("text", TEXTO);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.alternateRowColor", new Color(0xF8FAFC));
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.selectionBackground", SELECCION);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("TableHeader.background", new Color(0xF8FAFC));
        UIManager.put("TableHeader.foreground", TEXTO_SUAVE);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("Viewport.background", Color.WHITE);
        UIManager.put("SplitPane.background", FONDO);
        UIManager.put("SplitPane.dividerSize", 6);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("FormattedTextField.background", Color.WHITE);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("TabbedPane.background", FONDO);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("ToolTip.background", new Color(0x0F172A));
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }

    private static void aplicarTipografiaGlobal() {
        List<Object> claves = new ArrayList<>();
        for (Enumeration<Object> e = UIManager.getDefaults().keys(); e.hasMoreElements();) {
            Object clave = e.nextElement();
            if (clave != null && clave.toString().endsWith(".font")) {
                claves.add(clave);
            }
        }
        FontUIResource fuente = new FontUIResource(BASE);
        for (Object clave : claves) {
            UIManager.put(clave, fuente);
        }
        UIManager.put("Table.font", new FontUIResource(BASE));
        UIManager.put("TableHeader.font", new FontUIResource(ETIQUETA.deriveFont(Font.BOLD)));
        UIManager.put("OptionPane.messageFont", new FontUIResource(BASE));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(BOTON));
        UIManager.put("TitledBorder.font", new FontUIResource(NEGRITA));
        UIManager.put("MenuBar.font", new FontUIResource(BASE.deriveFont(Font.BOLD)));
        UIManager.put("Menu.font", new FontUIResource(BASE));
        UIManager.put("MenuItem.font", new FontUIResource(BASE));
    }
}
