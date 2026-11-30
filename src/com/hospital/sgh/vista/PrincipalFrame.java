package com.hospital.sgh.vista;

import com.hospital.sgh.dao.ConexionBD;
import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.servicio.ServicioAutenticacion;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Avatar;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.IconoApp;
import com.hospital.sgh.util.LogoSGH;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Ventana principal del sistema: barra lateral de navegación, barra superior
 * con el usuario activo y área de contenido con los módulos.
 *
 * @author Equipo SGH
 */
public class PrincipalFrame extends JFrame {

    private static final String[][] MODULOS = {
        {Sesion.INICIO, "Inicio", "Panel de control", "Resumen general del hospital"},
        {Sesion.PACIENTES, "Pacientes", "Pacientes", "Registro y administración de pacientes"},
        {Sesion.CITAS, "Citas", "Agenda de citas", "Programación y seguimiento de citas médicas"},
        {Sesion.ATENCIONES, "Atenciones", "Atenciones médicas", "Historia clínica y consultas registradas"},
        {Sesion.HOSPITALIZACION, "Hospitalización", "Hospitalización", "Control de camas e internamientos"},
        {Sesion.FARMACIA, "Farmacia", "Farmacia", "Inventario de medicamentos y ventas"},
        {Sesion.FACTURACION, "Facturación", "Facturación", "Comprobantes, pagos y cobranza"},
        {Sesion.MEDICOS, "Médicos", "Staff médico", "Médicos y especialidades del hospital"},
        {Sesion.USUARIOS, "Usuarios", "Usuarios", "Cuentas de acceso al sistema"},
        {Sesion.REPORTES, "Reportes", "Reportes", "Indicadores y estadísticas del hospital"}
    };

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final Map<String, JComponent> paneles = new LinkedHashMap<>();
    private final Map<String, Boton> navegacion = new LinkedHashMap<>();
    private final JLabel lblTitulo = new JLabel(" ");
    private final JLabel lblSubtitulo = new JLabel(" ");
    private final JLabel lblReloj = new JLabel(" ");

    public PrincipalFrame() {
        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            throw new IllegalStateException("No hay una sesión activa.");
        }
        setTitle("SGH · Sistema de Gestión Hospitalaria");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(IconoApp.crear(64));

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(construirBarraLateral(usuario), BorderLayout.WEST);
        raiz.add(construirCentro(usuario), BorderLayout.CENTER);
        raiz.add(construirPie(usuario), BorderLayout.SOUTH);
        setContentPane(raiz);
        setJMenuBar(construirMenu());

        setSize(1340, 840);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        mostrarModulo(Sesion.INICIO);

        Timer reloj = new Timer(1000, e -> actualizarReloj());
        reloj.start();
        actualizarReloj();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                reloj.stop();
            }
        });
    }

    /* ------------------------------------------------------------------ */
    /*  Barra lateral                                                      */
    /* ------------------------------------------------------------------ */
    private JPanel construirBarraLateral(Usuario usuario) {
        JPanel barra = new JPanel();
        barra.setBackground(Estilo.SIDEBAR);
        barra.setPreferredSize(new Dimension(252, 0));
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBorder(new EmptyBorder(22, 16, 16, 16));

        JPanel marca = new JPanel(new BorderLayout(10, 0));
        marca.setOpaque(false);
        LogoSGH logo = new LogoSGH(38);
        logo.setColores(Color.WHITE, Estilo.PRIMARIO);
        marca.add(logo, BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel siglas = new JLabel("SGH");
        siglas.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 17));
        siglas.setForeground(Color.WHITE);
        siglas.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel detalle = new JLabel("Gestión Hospitalaria");
        detalle.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 10));
        detalle.setForeground(new Color(0x9FC2BE));
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(siglas);
        textos.add(detalle);
        marca.add(textos, BorderLayout.CENTER);
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        barra.add(marca);
        barra.add(Box.createVerticalStrut(28));

        JLabel menu = new JLabel("MENÚ PRINCIPAL");
        menu.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 9));
        menu.setForeground(new Color(0x6E9A95));
        menu.setBorder(new EmptyBorder(0, 6, 8, 0));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.add(menu);

        for (String[] modulo : MODULOS) {
            if (!Sesion.puedeVer(modulo[0])) {
                continue;
            }
            Boton boton = new Boton(modulo[1], Boton.Tipo.NAV);
            boton.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 12));
            boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            boton.setAlignmentX(Component.LEFT_ALIGNMENT);
            boton.addActionListener(e -> mostrarModulo(modulo[0]));
            navegacion.put(modulo[0], boton);
            barra.add(boton);
            barra.add(Box.createVerticalStrut(3));
        }

        barra.add(Box.createVerticalGlue());

        JPanel separador = new JPanel();
        separador.setBackground(new Color(0x14524D));
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setPreferredSize(new Dimension(1, 1));
        barra.add(separador);
        barra.add(Box.createVerticalStrut(12));

        JPanel usuarioPanel = new JPanel(new BorderLayout(10, 0));
        usuarioPanel.setOpaque(false);
        Avatar avatar = new Avatar(34);
        avatar.setIniciales(usuario.getIniciales());
        avatar.setFondo(Estilo.PRIMARIO_CLARO);
        usuarioPanel.add(avatar, BorderLayout.WEST);
        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(usuario.getNombre());
        nombre.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 11));
        nombre.setForeground(Color.WHITE);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel rol = new JLabel(usuario.getRol().getEtiqueta());
        rol.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 10));
        rol.setForeground(new Color(0x9FC2BE));
        rol.setAlignmentX(Component.LEFT_ALIGNMENT);
        datos.add(nombre);
        datos.add(rol);
        usuarioPanel.add(datos, BorderLayout.CENTER);
        usuarioPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usuarioPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.add(usuarioPanel);
        barra.add(Box.createVerticalStrut(8));

        Boton salir = new Boton("Cerrar sesión", Boton.Tipo.NAV);
        salir.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 11));
        salir.setForeground(new Color(0xE7B4B4));
        salir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        salir.setAlignmentX(Component.LEFT_ALIGNMENT);
        salir.addActionListener(e -> cerrarSesion());
        barra.add(salir);

        return barra;
    }

    /* ------------------------------------------------------------------ */
    /*  Centro: barra superior + contenido                                 */
    /* ------------------------------------------------------------------ */
    private JPanel construirCentro(Usuario usuario) {
        lblTitulo.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 18));
        lblTitulo.setForeground(Estilo.TEXTO);
        lblSubtitulo.setFont(Estilo.PEQUENA);
        lblSubtitulo.setForeground(Estilo.TEXTO_SUAVE);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulos.add(lblTitulo);
        titulos.add(Box.createVerticalStrut(2));
        titulos.add(lblSubtitulo);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setOpaque(false);
        lblReloj.setFont(Estilo.PEQUENA);
        lblReloj.setForeground(Estilo.TEXTO_SUAVE);
        derecha.add(lblReloj);

        Avatar avatar = new Avatar(40);
        avatar.setIniciales(usuario.getIniciales());
        avatar.setFondo(Estilo.PRIMARIO);
        derecha.add(avatar);

        JPanel datosUsuario = new JPanel();
        datosUsuario.setOpaque(false);
        datosUsuario.setLayout(new BoxLayout(datosUsuario, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(usuario.getNombre());
        nombre.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 12));
        nombre.setForeground(Estilo.TEXTO);
        nombre.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel rol = new JLabel(usuario.getRol().getEtiqueta());
        rol.setFont(Estilo.PEQUENA);
        rol.setForeground(Estilo.PRIMARIO);
        rol.setAlignmentX(Component.RIGHT_ALIGNMENT);
        datosUsuario.add(nombre);
        datosUsuario.add(rol);
        derecha.add(datosUsuario);

        JPanel superior = new JPanel(new BorderLayout());
        superior.setBackground(Color.WHITE);
        superior.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Estilo.BORDE),
                new EmptyBorder(13, 26, 13, 26)));
        superior.add(titulos, BorderLayout.WEST);
        superior.add(derecha, BorderLayout.EAST);

        contenido.setBackground(Estilo.FONDO);
        contenido.setBorder(new EmptyBorder(20, 26, 16, 26));

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Estilo.FONDO);
        centro.add(superior, BorderLayout.NORTH);
        centro.add(contenido, BorderLayout.CENTER);
        return centro;
    }

    private JPanel construirPie(Usuario usuario) {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Estilo.BORDE),
                new EmptyBorder(6, 26, 6, 26)));
        pie.add(Ui.texto("SQLite · " + ConexionBD.getRuta(), Estilo.PEQUENA, Estilo.TEXTO_SUAVE), BorderLayout.WEST);
        pie.add(Ui.texto("SGH 1.0 · Sesión: " + usuario.getUsuario() + " · " + usuario.getRol().getEtiqueta(),
                Estilo.PEQUENA, Estilo.TEXTO_SUAVE), BorderLayout.EAST);
        return pie;
    }

    private JMenuBar construirMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu archivo = new JMenu("Archivo");
        JMenuItem salir = new JMenuItem("Salir");
        salir.setAccelerator(KeyStroke.getKeyStroke("control Q"));
        salir.addActionListener(e -> System.exit(0));
        archivo.add(salir);

        JMenu sesion = new JMenu("Sesión");
        JMenuItem cerrar = new JMenuItem("Cerrar sesión");
        cerrar.addActionListener(e -> cerrarSesion());
        sesion.add(cerrar);

        JMenu ayuda = new JMenu("Ayuda");
        JMenuItem acerca = new JMenuItem("Acerca de SGH");
        acerca.addActionListener(e -> mostrarAcerca());
        JMenuItem bd = new JMenuItem("Ubicación de la base de datos");
        bd.addActionListener(e -> Ui.info(this, "Archivo SQLite:\n" + ConexionBD.getRuta()));
        ayuda.add(acerca);
        ayuda.add(bd);

        barra.add(archivo);
        barra.add(sesion);
        barra.add(ayuda);
        return barra;
    }

    private void mostrarAcerca() {
        Usuario usuario = Sesion.getUsuario();
        String mensaje = "<html><body style='width:320px'>"
                + "<h3>SGH · Sistema de Gestión Hospitalaria</h3>"
                + "<p>Versión 1.0</p>"
                + "<p>Java 24 · Swing · SQLite<br>"
                + "Proyecto Java with Ant · NetBeans IDE 25</p>"
                + "<p><b>Sesión:</b> " + (usuario == null ? "—" : usuario.getNombre())
                + "<br><b>Rol:</b> " + (usuario == null ? "—" : usuario.getRol().getEtiqueta()) + "</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, mensaje, "Acerca de SGH", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cerrarSesion() {
        if (!Ui.confirmar(this, "¿Desea cerrar la sesión actual?")) {
            return;
        }
        new ServicioAutenticacion().cerrarSesion();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void actualizarReloj() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEE d MMM yyyy · HH:mm", Fechas.ES);
        String texto = LocalDateTime.now().format(formato);
        lblReloj.setText(texto.substring(0, 1).toUpperCase() + texto.substring(1));
    }

    /* ------------------------------------------------------------------ */
    /*  Navegación                                                         */
    /* ------------------------------------------------------------------ */
    private void mostrarModulo(String modulo) {
        String[] info = null;
        for (String[] candidato : MODULOS) {
            if (candidato[0].equals(modulo)) {
                info = candidato;
                break;
            }
        }
        if (info == null) {
            return;
        }
        if (!paneles.containsKey(modulo)) {
            JComponent panel = crearPanel(modulo);
            paneles.put(modulo, panel);
            contenido.add(panel, modulo);
        }
        JComponent panel = paneles.get(modulo);
        if (panel instanceof Recargable) {
            try {
                ((Recargable) panel).recargar();
            } catch (RuntimeException ex) {
                Ui.error(this, "No se pudieron cargar los datos del módulo:\n" + ex.getMessage());
            }
        }
        tarjetas.show(contenido, modulo);
        lblTitulo.setText(info[2]);
        lblSubtitulo.setText(info[3]);
        for (Map.Entry<String, Boton> entrada : navegacion.entrySet()) {
            entrada.getValue().setActivo(entrada.getKey().equals(modulo));
        }
    }

    private JComponent crearPanel(String modulo) {
        switch (modulo) {
            case Sesion.INICIO:
                return new PanelInicio();
            case Sesion.PACIENTES:
                return new PanelPacientes();
            case Sesion.CITAS:
                return new PanelCitas();
            case Sesion.ATENCIONES:
                return new PanelAtenciones();
            case Sesion.HOSPITALIZACION:
                return new PanelHospitalizacion();
            case Sesion.FARMACIA:
                return new PanelFarmacia();
            case Sesion.FACTURACION:
                return new PanelFacturacion();
            case Sesion.MEDICOS:
                return new PanelMedicos();
            case Sesion.USUARIOS:
                return new PanelUsuarios();
            case Sesion.REPORTES:
                return new PanelReportes();
            default:
                JPanel vacio = new JPanel();
                vacio.setBackground(Estilo.FONDO);
                return vacio;
        }
    }
}
