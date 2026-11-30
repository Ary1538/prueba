package com.hospital.sgh;

import com.hospital.sgh.dao.ConexionBD;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Ui;
import com.hospital.sgh.vista.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del Sistema de Gestión Hospitalaria.
 *
 * @author Equipo SGH
 */
public class Principal {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Estilo.aplicar();
                ConexionBD.obtener().close();
                new LoginFrame().setVisible(true);
            } catch (Throwable ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "No fue posible iniciar el sistema.\n\n" + ex.getMessage()
                        + "\n\nVerifique que la carpeta lib/ contenga sqlite-jdbc, slf4j-api y slf4j-nop.",
                        "Error de inicio", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
