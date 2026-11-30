package com.hospital.sgh.dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Punto único de acceso a la base de datos SQLite del sistema.
 * <p>
 * La ruta del archivo se puede redefinir con la propiedad de sistema
 * {@code -Dsgh.db=/ruta/hospital.db}; por defecto se usa
 * {@code data/hospital.db} dentro del directorio del proyecto.
 *
 * @author Equipo SGH
 */
public final class ConexionBD {

    private static final String RUTA = System.getProperty("sgh.db", "data/hospital.db");
    private static boolean inicializada;
    private static String url;

    private ConexionBD() {
    }

    /**
     * Abre una conexión nueva, habilitando las llaves foráneas y el tiempo de
     * espera ante bloqueos.
     */
    public static synchronized Connection obtener() throws SQLException {
        iniciar();
        Connection conexion = DriverManager.getConnection(url);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
            sentencia.execute("PRAGMA busy_timeout = 5000");
        }
        return conexion;
    }

    public static String getRuta() {
        return Paths.get(RUTA).toAbsolutePath().toString();
    }

    private static void iniciar() {
        if (inicializada) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            Path ruta = Paths.get(RUTA).toAbsolutePath();
            if (ruta.getParent() != null) {
                Files.createDirectories(ruta.getParent());
            }
            url = "jdbc:sqlite:" + ruta;
            try (Connection conexion = DriverManager.getConnection(url)) {
                EsquemaBD.crear(conexion);
            }
            inicializada = true;
            System.out.println("[SGH] Base de datos lista en: " + ruta);
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("No se encontró el controlador SQLite. Verifique la carpeta lib/.", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo crear la carpeta de datos: " + ex.getMessage(), ex);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo abrir la base de datos: " + ex.getMessage(), ex);
        }
    }
}
