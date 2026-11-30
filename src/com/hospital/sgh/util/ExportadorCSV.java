package com.hospital.sgh.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Exportación de las tablas del sistema a archivos CSV (UTF-8 con BOM para
 * que Excel reconozca las tildes).
 *
 * @author Equipo SGH
 */
public final class ExportadorCSV {

    private ExportadorCSV() {
    }

    public static void exportar(java.awt.Component padre, JTable tabla, String nombreArchivo) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File(nombreArchivo.endsWith(".csv") ? nombreArchivo : nombreArchivo + ".csv"));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = selector.getSelectedFile().toPath();
        if (!destino.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) {
            destino = destino.resolveSibling(destino.getFileName() + ".csv");
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            escritor.write('\uFEFF');
            StringBuilder linea = new StringBuilder();
            for (int columna = 0; columna < tabla.getColumnCount(); columna++) {
                if (columna > 0) {
                    linea.append(';');
                }
                linea.append(escapar(tabla.getColumnName(columna)));
            }
            escritor.write(linea.toString());
            escritor.newLine();
            for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                linea.setLength(0);
                for (int columna = 0; columna < tabla.getColumnCount(); columna++) {
                    if (columna > 0) {
                        linea.append(';');
                    }
                    Object valor = tabla.getValueAt(fila, columna);
                    linea.append(escapar(valor == null ? "" : valor.toString()));
                }
                escritor.write(linea.toString());
                escritor.newLine();
            }
            JOptionPane.showMessageDialog(padre,
                    "Se exportaron " + tabla.getRowCount() + " registros en:\n" + destino,
                    "Exportación completada", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            Ui.error(padre, "No se pudo escribir el archivo:\n" + ex.getMessage());
        }
    }

    private static String escapar(String valor) {
        String limpio = valor.replace("\r", " ").replace("\n", " ");
        if (limpio.contains(";") || limpio.contains("\"") || limpio.contains(",")) {
            return "\"" + limpio.replace("\"", "\"\"") + "\"";
        }
        return limpio;
    }
}
