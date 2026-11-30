package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.servicio.ServicioAutenticacion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.IconoApp;
import com.hospital.sgh.util.LogoSGH;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla de inicio de sesión del sistema.
 *
 * @author Equipo SGH
 */
public class LoginFrame extends JFrame {

    private final ServicioAutenticacion autenticacion = new ServicioAutenticacion();
    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtClave = new JPasswordField(20);
    private final JLabel lblError = new JLabel(" ");
    private final Boton btnIngresar = new Boton("Ingresar al sistema", Boton.Tipo.PRIMARIO);

    public LoginFrame() {
        setTitle("SGH · Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(IconoApp.crear(64));
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(construirMarca(), BorderLayout.WEST);
        raiz.add(construirAcceso(), BorderLayout.CENTER);
        setContentPane(raiz);

        setSize(940, 600);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnIngresar);
        txtUsuario.requestFocusInWindow();
    }

    private JPanel construirMarca() {
        JPanel marca = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x082F2C), getWidth(), getHeight(), new Color(0x0F766E)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-140, getHeight() - 300, 420, 420);
                g2.fillOval(getWidth() - 210, -110, 340, 340);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.drawLine(0, getHeight() - 150, getWidth(), getHeight() - 240);
                g2.dispose();
            }
        };
        marca.setPreferredSize(new Dimension(410, 0));
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setBorder(new EmptyBorder(46, 44, 34, 44));

        LogoSGH logo = new LogoSGH(58);
        logo.setColores(Color.WHITE, Estilo.PRIMARIO);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(logo);
        marca.add(Box.createVerticalStrut(24));

        JLabel siglas = new JLabel("SGH");
        siglas.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 36));
        siglas.setForeground(Color.WHITE);
        siglas.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(siglas);

        JLabel nombre = new JLabel("Sistema de Gestión Hospitalaria");
        nombre.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 15));
        nombre.setForeground(new Color(0xCFE8E4));
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(Box.createVerticalStrut(4));
        marca.add(nombre);

        marca.add(Box.createVerticalStrut(38));
        marca.add(punto("Registro de pacientes e historias clínicas"));
        marca.add(punto("Agenda de citas y atenciones médicas"));
        marca.add(punto("Control de camas y hospitalización"));
        marca.add(punto("Inventario de farmacia y facturación"));

        marca.add(Box.createVerticalGlue());

        JLabel institucion = new JLabel("Hospital Nacional · Área de Sistemas");
        institucion.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 11));
        institucion.setForeground(new Color(0x8FB7B2));
        institucion.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(institucion);
        marca.add(Box.createVerticalStrut(3));
        JLabel version = new JLabel("Versión 1.0 · 2026");
        version.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 11));
        version.setForeground(new Color(0x8FB7B2));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(version);

        return marca;
    }

    private JLabel punto(String texto) {
        JLabel etiqueta = new JLabel("•   " + texto);
        etiqueta.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, 13));
        etiqueta.setForeground(new Color(0xD7E7E4));
        etiqueta.setBorder(new EmptyBorder(4, 0, 4, 0));
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private JPanel construirAcceso() {
        JPanel acceso = new JPanel();
        acceso.setBackground(Color.WHITE);
        acceso.setLayout(new BoxLayout(acceso, BoxLayout.Y_AXIS));
        acceso.setBorder(new EmptyBorder(48, 62, 32, 56));

        JLabel bienvenida = new JLabel("Bienvenido de nuevo");
        bienvenida.setFont(new Font(Estilo.FAMILIA, Font.BOLD, 25));
        bienvenida.setForeground(Estilo.TEXTO);
        bienvenida.setAlignmentX(Component.LEFT_ALIGNMENT);
        acceso.add(bienvenida);

        JLabel instruccion = new JLabel("Ingrese sus credenciales para acceder al sistema.");
        instruccion.setFont(Estilo.BASE);
        instruccion.setForeground(Estilo.TEXTO_SUAVE);
        instruccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        acceso.add(Box.createVerticalStrut(6));
        acceso.add(instruccion);
        acceso.add(Box.createVerticalStrut(28));

        JLabel rotuloUsuario = Ui.etiqueta("Usuario");
        rotuloUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        acceso.add(rotuloUsuario);
        acceso.add(Box.createVerticalStrut(6));
        prepararCampo(txtUsuario);
        acceso.add(txtUsuario);
        acceso.add(Box.createVerticalStrut(16));

        JPanel filaClave = Ui.transparente(new BorderLayout());
        filaClave.setMaximumSize(new Dimension(390, 20));
        filaClave.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaClave.add(Ui.etiqueta("Contraseña"), BorderLayout.WEST);
        JCheckBox mostrar = new JCheckBox("Mostrar");
        mostrar.setOpaque(false);
        mostrar.setFont(Estilo.PEQUENA);
        mostrar.setForeground(Estilo.TEXTO_SUAVE);
        mostrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mostrar.addActionListener(e -> txtClave.setEchoChar(mostrar.isSelected() ? (char) 0 : '\u2022'));
        filaClave.add(mostrar, BorderLayout.EAST);
        acceso.add(filaClave);
        acceso.add(Box.createVerticalStrut(6));
        prepararCampo(txtClave);
        txtClave.setEchoChar('\u2022');
        txtClave.addActionListener(this::ingresar);
        acceso.add(txtClave);

        lblError.setFont(Estilo.PEQUENA.deriveFont(Font.BOLD));
        lblError.setForeground(Estilo.PELIGRO);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setBorder(new EmptyBorder(8, 0, 2, 0));
        lblError.setMaximumSize(new Dimension(390, 34));
        acceso.add(lblError);

        btnIngresar.setMaximumSize(new Dimension(390, 44));
        btnIngresar.setPreferredSize(new Dimension(390, 44));
        btnIngresar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnIngresar.addActionListener(this::ingresar);
        acceso.add(Box.createVerticalStrut(6));
        acceso.add(btnIngresar);

        acceso.add(Box.createVerticalStrut(30));
        JPanel separador = new JPanel(new BorderLayout());
        separador.setOpaque(false);
        separador.setMaximumSize(new Dimension(390, 18));
        separador.setAlignmentX(Component.LEFT_ALIGNMENT);
        separador.add(Ui.texto("Acceso de demostración", Estilo.PEQUENA, Estilo.TEXTO_SUAVE), BorderLayout.WEST);
        acceso.add(separador);
        acceso.add(Box.createVerticalStrut(8));

        JPanel accesos = new JPanel(new GridLayout(1, 3, 8, 0));
        accesos.setOpaque(false);
        accesos.setMaximumSize(new Dimension(390, 36));
        accesos.setAlignmentX(Component.LEFT_ALIGNMENT);
        accesos.add(accesoRapido("Admin", "admin", "admin123"));
        accesos.add(accesoRapido("Recepción", "recepcion", "recepcion123"));
        accesos.add(accesoRapido("Médico", "medico", "medico123"));
        acceso.add(accesos);

        acceso.add(Box.createVerticalGlue());

        JLabel pie = new JLabel("Clave inicial de administrador: admin / admin123");
        pie.setFont(Estilo.PEQUENA);
        pie.setForeground(Estilo.TEXTO_SUAVE);
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        acceso.add(pie);

        return acceso;
    }

    private Boton accesoRapido(String texto, String usuario, String clave) {
        Boton boton = new Boton(texto, Boton.Tipo.SECUNDARIO);
        boton.setFont(Estilo.PEQUENA.deriveFont(Font.BOLD));
        boton.setMaximumSize(new Dimension(130, 34));
        boton.addActionListener(e -> {
            txtUsuario.setText(usuario);
            txtClave.setText(clave);
            lblError.setText(" ");
            btnIngresar.requestFocusInWindow();
        });
        return boton;
    }

    private void prepararCampo(JTextField campo) {
        campo.setFont(Estilo.BASE.deriveFont(14f));
        campo.setMaximumSize(new Dimension(390, 38));
        campo.setPreferredSize(new Dimension(390, 38));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                new EmptyBorder(7, 12, 7, 12)));
    }

    private void ingresar(ActionEvent evento) {
        lblError.setText(" ");
        btnIngresar.setEnabled(false);
        try {
            Usuario usuario = autenticacion.iniciarSesion(txtUsuario.getText(), new String(txtClave.getPassword()));
            PrincipalFrame principal = new PrincipalFrame();
            principal.setVisible(true);
            dispose();
            System.out.println("[SGH] Sesión iniciada: " + usuario.getUsuario());
        } catch (ReglaNegocioException ex) {
            lblError.setText(ex.getMessage());
            txtClave.selectAll();
            txtClave.requestFocusInWindow();
        } catch (RuntimeException ex) {
            Ui.error(this, "No se pudo iniciar sesión:\n" + ex.getMessage());
            ex.printStackTrace();
        } finally {
            btnIngresar.setEnabled(true);
        }
    }
}
