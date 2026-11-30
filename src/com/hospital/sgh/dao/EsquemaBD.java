package com.hospital.sgh.dao;

import com.hospital.sgh.util.Hash;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Creación del esquema de la base de datos y carga de los datos de
 * demostración la primera vez que se ejecuta el sistema.
 *
 * @author Equipo SGH
 */
final class EsquemaBD {

    private static final String[] TABLAS = {
        "CREATE TABLE IF NOT EXISTS usuario ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " usuario TEXT NOT NULL UNIQUE,"
        + " clave_hash TEXT NOT NULL,"
        + " nombre TEXT NOT NULL,"
        + " rol TEXT NOT NULL,"
        + " activo INTEGER NOT NULL DEFAULT 1,"
        + " creado_en TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS especialidad ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " nombre TEXT NOT NULL UNIQUE,"
        + " descripcion TEXT,"
        + " costo_consulta REAL NOT NULL DEFAULT 0)",
        "CREATE TABLE IF NOT EXISTS medico ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " nombres TEXT NOT NULL,"
        + " apellidos TEXT NOT NULL,"
        + " documento TEXT NOT NULL UNIQUE,"
        + " telefono TEXT,"
        + " email TEXT,"
        + " colegiatura TEXT,"
        + " especialidad_id INTEGER NOT NULL,"
        + " activo INTEGER NOT NULL DEFAULT 1,"
        + " FOREIGN KEY (especialidad_id) REFERENCES especialidad(id))",
        "CREATE TABLE IF NOT EXISTS paciente ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " documento TEXT NOT NULL UNIQUE,"
        + " nombres TEXT NOT NULL,"
        + " apellidos TEXT NOT NULL,"
        + " fecha_nacimiento TEXT,"
        + " genero TEXT NOT NULL DEFAULT 'OTRO',"
        + " telefono TEXT,"
        + " email TEXT,"
        + " direccion TEXT,"
        + " tipo_sangre TEXT,"
        + " alergias TEXT,"
        + " asegurado INTEGER NOT NULL DEFAULT 0,"
        + " creado_en TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS cita ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " paciente_id INTEGER NOT NULL,"
        + " medico_id INTEGER NOT NULL,"
        + " fecha TEXT NOT NULL,"
        + " hora TEXT NOT NULL,"
        + " motivo TEXT,"
        + " estado TEXT NOT NULL DEFAULT 'PROGRAMADA',"
        + " creado_en TEXT NOT NULL,"
        + " FOREIGN KEY (paciente_id) REFERENCES paciente(id),"
        + " FOREIGN KEY (medico_id) REFERENCES medico(id))",
        "CREATE INDEX IF NOT EXISTS idx_cita_fecha ON cita(fecha)",
        "CREATE INDEX IF NOT EXISTS idx_cita_medico ON cita(medico_id, fecha, hora)",
        "CREATE TABLE IF NOT EXISTS consulta ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " cita_id INTEGER,"
        + " paciente_id INTEGER NOT NULL,"
        + " medico_id INTEGER NOT NULL,"
        + " fecha TEXT NOT NULL,"
        + " motivo TEXT,"
        + " diagnostico TEXT,"
        + " tratamiento TEXT,"
        + " observaciones TEXT,"
        + " presion_arterial TEXT,"
        + " temperatura REAL,"
        + " peso REAL,"
        + " talla REAL,"
        + " costo REAL NOT NULL DEFAULT 0,"
        + " FOREIGN KEY (cita_id) REFERENCES cita(id),"
        + " FOREIGN KEY (paciente_id) REFERENCES paciente(id),"
        + " FOREIGN KEY (medico_id) REFERENCES medico(id))",
        "CREATE TABLE IF NOT EXISTS medicamento ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " codigo TEXT NOT NULL UNIQUE,"
        + " nombre TEXT NOT NULL,"
        + " presentacion TEXT,"
        + " laboratorio TEXT,"
        + " precio REAL NOT NULL DEFAULT 0,"
        + " stock INTEGER NOT NULL DEFAULT 0,"
        + " stock_minimo INTEGER NOT NULL DEFAULT 0,"
        + " vencimiento TEXT)",
        "CREATE TABLE IF NOT EXISTS cama ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " numero TEXT NOT NULL UNIQUE,"
        + " piso TEXT,"
        + " tipo TEXT,"
        + " estado TEXT NOT NULL DEFAULT 'DISPONIBLE',"
        + " costo_dia REAL NOT NULL DEFAULT 0)",
        "CREATE TABLE IF NOT EXISTS hospitalizacion ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " paciente_id INTEGER NOT NULL,"
        + " cama_id INTEGER NOT NULL,"
        + " medico_id INTEGER NOT NULL,"
        + " fecha_ingreso TEXT NOT NULL,"
        + " fecha_alta TEXT,"
        + " motivo TEXT,"
        + " estado TEXT NOT NULL DEFAULT 'ACTIVA',"
        + " costo_dia REAL NOT NULL DEFAULT 0,"
        + " FOREIGN KEY (paciente_id) REFERENCES paciente(id),"
        + " FOREIGN KEY (cama_id) REFERENCES cama(id),"
        + " FOREIGN KEY (medico_id) REFERENCES medico(id))",
        "CREATE TABLE IF NOT EXISTS factura ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " numero TEXT NOT NULL UNIQUE,"
        + " paciente_id INTEGER NOT NULL,"
        + " fecha TEXT NOT NULL,"
        + " subtotal REAL NOT NULL DEFAULT 0,"
        + " igv REAL NOT NULL DEFAULT 0,"
        + " total REAL NOT NULL DEFAULT 0,"
        + " pagado REAL NOT NULL DEFAULT 0,"
        + " estado TEXT NOT NULL DEFAULT 'PENDIENTE',"
        + " tipo TEXT NOT NULL DEFAULT 'CONSULTA',"
        + " FOREIGN KEY (paciente_id) REFERENCES paciente(id))",
        "CREATE TABLE IF NOT EXISTS factura_detalle ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " factura_id INTEGER NOT NULL,"
        + " descripcion TEXT NOT NULL,"
        + " cantidad INTEGER NOT NULL DEFAULT 1,"
        + " precio_unitario REAL NOT NULL DEFAULT 0,"
        + " FOREIGN KEY (factura_id) REFERENCES factura(id) ON DELETE CASCADE)",
        "CREATE TABLE IF NOT EXISTS pago ("
        + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " factura_id INTEGER NOT NULL,"
        + " fecha TEXT NOT NULL,"
        + " monto REAL NOT NULL,"
        + " metodo TEXT NOT NULL,"
        + " referencia TEXT,"
        + " FOREIGN KEY (factura_id) REFERENCES factura(id) ON DELETE CASCADE)"
    };

    private EsquemaBD() {
    }

    static void crear(Connection conexion) throws SQLException {
        try (Statement sentencia = conexion.createStatement()) {
            for (String sql : TABLAS) {
                sentencia.execute(sql);
            }
        }
        if (estaVacia(conexion)) {
            cargarDatosDemostracion(conexion);
        }
    }

    private static boolean estaVacia(Connection conexion) throws SQLException {
        try (Statement sentencia = conexion.createStatement();
                ResultSet rs = sentencia.executeQuery("SELECT COUNT(*) FROM usuario")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void cargarDatosDemostracion(Connection conexion) throws SQLException {
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            cargarUsuarios(conexion);
            cargarEspecialidades(conexion);
            cargarMedicos(conexion);
            cargarPacientes(conexion);
            cargarCamas(conexion);
            cargarMedicamentos(conexion);
            cargarCitas(conexion);
            cargarConsultas(conexion);
            cargarHospitalizaciones(conexion);
            cargarFacturas(conexion);
            cargarPagos(conexion);
            conexion.commit();
            System.out.println("[SGH] Datos de demostración cargados correctamente.");
        } catch (SQLException ex) {
            conexion.rollback();
            throw ex;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private static void cargarUsuarios(Connection con) throws SQLException {
        String sql = "INSERT INTO usuario (id, usuario, clave_hash, nombre, rol, activo, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, 1, ?)";
        creado(con, sql, 1, "admin", "Administrador del Sistema", "ADMINISTRADOR", "admin123");
        creado(con, sql, 2, "recepcion", "Rosa Martínez León", "RECEPCION", "recepcion123");
        creado(con, sql, 3, "medico", "Dr. Juan Carlos Pérez Rojas", "MEDICO", "medico123");
        creado(con, sql, 4, "farmacia", "Luis Paredes Soto", "FARMACIA", "farmacia123");
    }

    private static void creado(Connection con, String sql, int id, String usuario, String nombre,
            String rol, String clave) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, usuario);
            ps.setString(3, Hash.crear(clave));
            ps.setString(4, nombre);
            ps.setString(5, rol);
            ps.setString(6, LocalDateTime.now().toString());
            ps.executeUpdate();
        }
    }

    private static void cargarEspecialidades(Connection con) throws SQLException {
        String sql = "INSERT INTO especialidad (id, nombre, descripcion, costo_consulta) VALUES (?, ?, ?, ?)";
        insertar(con, sql, 1, "Medicina General", "Atención primaria y control de enfermedades comunes", 60.0);
        insertar(con, sql, 2, "Pediatría", "Atención integral de niños y adolescentes", 80.0);
        insertar(con, sql, 3, "Cardiología", "Diagnóstico y tratamiento de enfermedades cardiovasculares", 120.0);
        insertar(con, sql, 4, "Ginecología", "Salud reproductiva y control de la mujer", 90.0);
        insertar(con, sql, 5, "Traumatología", "Lesiones del sistema músculo esquelético", 100.0);
        insertar(con, sql, 6, "Dermatología", "Diagnóstico y tratamiento de enfermedades de la piel", 70.0);
    }

    private static void cargarMedicos(Connection con) throws SQLException {
        String sql = "INSERT INTO medico (id, nombres, apellidos, documento, telefono, email, colegiatura,"
                + " especialidad_id, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
        insertar(con, sql, 1, "Juan Carlos", "Pérez Rojas", "10234567", "987112233",
                "jperez@hospital.gob.pe", "CMP 12345", 1);
        insertar(con, sql, 2, "Patricia Elena", "Gómez Lucero", "10345678", "987223344",
                "pgomez@hospital.gob.pe", "CMP 23456", 2);
        insertar(con, sql, 3, "Ricardo Alonso", "Vargas Pinto", "10456789", "987334455",
                "rvargas@hospital.gob.pe", "CMP 34567", 3);
        insertar(con, sql, 4, "Silvia María", "Delgado Núñez", "10567890", "987445566",
                "sdelgado@hospital.gob.pe", "CMP 45678", 4);
        insertar(con, sql, 5, "Fernando José", "Ríos Calderón", "10678901", "987556677",
                "frios@hospital.gob.pe", "CMP 56789", 5);
        insertar(con, sql, 6, "Claudia Beatriz", "Rojas Vega", "10789012", "987667788",
                "crojas@hospital.gob.pe", "CMP 67890", 6);
    }

    private static void cargarPacientes(Connection con) throws SQLException {
        String sql = "INSERT INTO paciente (id, documento, nombres, apellidos, fecha_nacimiento, genero,"
                + " telefono, email, direccion, tipo_sangre, alergias, asegurado, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();
        insertar(con, sql, 1, "45872136", "María Elena", "Quispe Huamán", "1985-04-12", "FEMENINO",
                "987654321", "mquispe@gmail.com", "Av. Los Álamos 245, San Juan de Lurigancho", "O+", "Penicilina", 1, hoy.minusYears(3).toString());
        insertar(con, sql, 2, "40215896", "José Luis", "Ramírez Torres", "1978-11-03", "MASCULINO",
                "986512478", "jlramirez@hotmail.com", "Jr. Puno 812, Cercado de Lima", "O+", "Ninguna", 1, hoy.minusYears(2).toString());
        insertar(con, sql, 3, "74581236", "Ana Lucía", "Flores Mendoza", "1998-06-25", "FEMENINO",
                "954123687", "ana.flores@gmail.com", "Av. Universitaria 1520, Los Olivos", "A+", "Ninguna", 0, hoy.minusMonths(8).toString());
        insertar(con, sql, 4, "12345678", "Carlos Alberto", "Mendoza Ríos", "1965-02-14", "MASCULINO",
                "912345678", "cmendoza@gmail.com", "Calle Las Begonias 340, Miraflores", "B+", "Aspirina", 1, hoy.minusYears(5).toString());
        insertar(con, sql, 5, "78965412", "Rosa Amelia", "Vargas Sánchez", "1990-09-30", "FEMENINO",
                "934567812", "rvargas@outlook.com", "Av. Arequipa 2450, Lince", "AB+", "Ninguna", 0, hoy.minusYears(1).toString());
        insertar(con, sql, 6, "45698712", "Jorge Andrés", "Castillo Paredes", "2001-01-19", "MASCULINO",
                "945678123", "jcastillo@gmail.com", "Jr. Amazonas 678, Breña", "O-", "Ninguna", 0, hoy.minusMonths(7).toString());
        insertar(con, sql, 7, "36521478", "Lucía Fernanda", "Rojas Campos", "2010-03-08", "FEMENINO",
                "956781234", "familia.rojas@gmail.com", "Av. Canadá 1120, La Victoria", "A-", "Ninguna", 1, hoy.minusMonths(4).toString());
        insertar(con, sql, 8, "58963214", "Pedro Pablo", "Silva Chávez", "1955-12-05", "MASCULINO",
                "967812345", "psilva@yahoo.com", "Calle Los Cedros 145, Surco", "O+", "Sulfas", 1, hoy.minusYears(6).toString());
        insertar(con, sql, 9, "69874521", "Carmen Rosa", "Huanca Apaza", "1972-07-17", "FEMENINO",
                "978123456", "chuanca@gmail.com", "Av. Túpac Amaru 2340, Comas", "B-", "Ninguna", 1, hoy.minusYears(2).toString());
        insertar(con, sql, 10, "41236587", "Luis Miguel", "Torres Aguilar", "1988-05-22", "MASCULINO",
                "989234567", "ltorres@gmail.com", "Jr. Cusco 456, Jesús María", "A+", "Ninguna", 0, hoy.minusMonths(11).toString());
        insertar(con, sql, 11, "74581299", "Sofía Isabel", "García Ponce", "1995-08-11", "FEMENINO",
                "990345678", "sgarcia@hotmail.com", "Av. Brasil 1188, Magdalena", "O+", "Látex", 1, hoy.minusYears(1).toString());
        insertar(con, sql, 12, "32145698", "Ricardo", "Núñez Salas", "1949-10-02", "MASCULINO",
                "901456789", "rnunez@gmail.com", "Calle San Martín 220, Pueblo Libre", "AB-", "Penicilina", 1, hoy.minusYears(7).toString());
    }

    private static void cargarCamas(Connection con) throws SQLException {
        String sql = "INSERT INTO cama (id, numero, piso, tipo, estado, costo_dia) VALUES (?, ?, ?, ?, ?, ?)";
        insertar(con, sql, 1, "101", "1er piso", "Individual", "OCUPADA", 180.0);
        insertar(con, sql, 2, "102", "1er piso", "Compartida", "OCUPADA", 120.0);
        insertar(con, sql, 3, "103", "1er piso", "Individual", "DISPONIBLE", 150.0);
        insertar(con, sql, 4, "201", "2do piso", "Compartida", "DISPONIBLE", 130.0);
        insertar(con, sql, 5, "202", "2do piso", "UCI", "DISPONIBLE", 450.0);
        insertar(con, sql, 6, "203", "2do piso", "UCI", "MANTENIMIENTO", 450.0);
        insertar(con, sql, 7, "301", "3er piso", "Individual", "DISPONIBLE", 220.0);
        insertar(con, sql, 8, "302", "3er piso", "Compartida", "DISPONIBLE", 140.0);
        insertar(con, sql, 9, "303", "3er piso", "Individual", "DISPONIBLE", 200.0);
        insertar(con, sql, 10, "401", "4to piso", "Compartida", "DISPONIBLE", 120.0);
        insertar(con, sql, 11, "402", "4to piso", "Individual", "DISPONIBLE", 190.0);
        insertar(con, sql, 12, "403", "4to piso", "UCI", "DISPONIBLE", 480.0);
    }

    private static void cargarMedicamentos(Connection con) throws SQLException {
        String sql = "INSERT INTO medicamento (id, codigo, nombre, presentacion, laboratorio, precio, stock,"
                + " stock_minimo, vencimiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();
        insertar(con, sql, 1, "MED-001", "Paracetamol 500 mg", "Tableta", "Genfar", 2.50, 120, 30, hoy.plusMonths(8).toString());
        insertar(con, sql, 2, "MED-002", "Ibuprofeno 400 mg", "Tableta", "Medifarma", 3.80, 90, 25, hoy.plusMonths(6).toString());
        insertar(con, sql, 3, "MED-003", "Amoxicilina 500 mg", "Cápsula", "Genfar", 4.20, 18, 20, hoy.plusMonths(4).toString());
        insertar(con, sql, 4, "MED-004", "Omeprazol 20 mg", "Cápsula", "Portugal", 2.90, 60, 20, hoy.plusMonths(10).toString());
        insertar(con, sql, 5, "MED-005", "Suero fisiológico 0.9%", "Bolsa 1 L", "Baxter", 12.50, 35, 15, hoy.plusMonths(12).toString());
        insertar(con, sql, 6, "MED-006", "Ketorolaco 30 mg", "Ampolla", "Medifarma", 6.80, 12, 15, hoy.plusMonths(3).toString());
        insertar(con, sql, 7, "MED-007", "Dexametasona 4 mg", "Ampolla", "Genfar", 5.40, 45, 10, hoy.plusMonths(7).toString());
        insertar(con, sql, 8, "MED-008", "Losartán 50 mg", "Tableta", "Farmindustria", 3.10, 80, 25, hoy.plusMonths(9).toString());
        insertar(con, sql, 9, "MED-009", "Salbutamol inhalador", "Inhalador 100 mcg", "GSK", 28.90, 14, 10, hoy.plusMonths(11).toString());
        insertar(con, sql, 10, "MED-010", "Insulina glargina", "Vial 100 UI", "Sanofi", 89.90, 6, 8, hoy.plusMonths(5).toString());
        insertar(con, sql, 11, "MED-011", "Metformina 850 mg", "Tableta", "Farmindustria", 2.20, 150, 30, hoy.plusMonths(14).toString());
        insertar(con, sql, 12, "MED-012", "Enalapril 10 mg", "Tableta", "Portugal", 1.90, 5, 20, hoy.plusMonths(1).toString());
    }

    private static void cargarCitas(Connection con) throws SQLException {
        String sql = "INSERT INTO cita (id, paciente_id, medico_id, fecha, hora, motivo, estado, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();
        String ahora = LocalDateTime.now().toString();
        insertar(con, sql, 1, 1, 1, hoy.toString(), "08:30", "Control de presión arterial", "PROGRAMADA", ahora);
        insertar(con, sql, 2, 2, 2, hoy.toString(), "09:00", "Fiebre y dolor de garganta", "ATENDIDA", ahora);
        insertar(con, sql, 3, 3, 1, hoy.toString(), "10:00", "Chequeo general", "PROGRAMADA", ahora);
        insertar(con, sql, 4, 4, 3, hoy.toString(), "11:00", "Dolor en el pecho", "PROGRAMADA", ahora);
        insertar(con, sql, 5, 5, 4, hoy.minusDays(1).toString(), "09:30", "Control ginecológico", "ATENDIDA", ahora);
        insertar(con, sql, 6, 6, 1, hoy.minusDays(1).toString(), "10:30", "Dolor abdominal", "NO_ASISTIO", ahora);
        insertar(con, sql, 7, 7, 2, hoy.plusDays(1).toString(), "08:00", "Control pediátrico", "PROGRAMADA", ahora);
        insertar(con, sql, 8, 8, 3, hoy.minusDays(3).toString(), "11:30", "Control de diabetes", "ATENDIDA", ahora);
        insertar(con, sql, 9, 9, 5, hoy.minusDays(2).toString(), "15:00", "Luxación de tobillo", "ATENDIDA", ahora);
        insertar(con, sql, 10, 10, 1, hoy.plusDays(1).toString(), "09:00", "Control post-operatorio", "PROGRAMADA", ahora);
        insertar(con, sql, 11, 12, 1, hoy.minusDays(6).toString(), "16:00", "Control adulto mayor", "ATENDIDA", ahora);
        insertar(con, sql, 12, 11, 4, hoy.plusDays(2).toString(), "10:30", "Control prenatal", "PROGRAMADA", ahora);
    }

    private static void cargarConsultas(Connection con) throws SQLException {
        String sql = "INSERT INTO consulta (id, cita_id, paciente_id, medico_id, fecha, motivo, diagnostico,"
                + " tratamiento, observaciones, presion_arterial, temperatura, peso, talla, costo)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();
        insertar(con, sql, 1, 2, 2, 2, hoy.toString(), "Fiebre y dolor de garganta",
                "Faringoamigdalitis aguda", "Amoxicilina 500 mg cada 8 h por 7 días; paracetamol 500 mg cada 8 h",
                "Control en 7 días o antes si presenta fiebre persistente", "110/70", 38.5, 72.4, 175.0, 80.0);
        insertar(con, sql, 2, 5, 5, 4, hoy.minusDays(1).toString(), "Control ginecológico",
                "Infección vaginal inespecífica", "Óvulos vaginales por 6 noches; higiene íntima",
                "Sin signos de alarma", "100/60", 36.7, 58.2, 162.0, 90.0);
        insertar(con, sql, 3, 8, 8, 3, hoy.minusDays(3).toString(), "Control de diabetes",
                "Diabetes mellitus tipo 2 descompensada", "Metformina 850 mg cada 12 h; dieta hipoglúcida",
                "Solicitar HbA1c y perfil lipídico", "130/85", 36.4, 82.5, 168.0, 120.0);
        insertar(con, sql, 4, 9, 9, 5, hoy.minusDays(2).toString(), "Luxación de tobillo",
                "Esguince de tobillo grado II", "Reposo relativo, hielo 20 min cada 4 h, venda elástica, ketorolaco",
                "Radiografía descarta fractura", "120/80", 37.0, 70.0, 170.0, 100.0);
        insertar(con, sql, 5, 11, 12, 1, hoy.minusDays(6).toString(), "Control adulto mayor",
                "Hipertensión arterial controlada", "Enalapril 10 mg cada 12 h; dieta baja en sodio",
                "Control mensual de presión arterial", "140/90", 36.5, 74.0, 165.0, 60.0);
    }

    private static void cargarHospitalizaciones(Connection con) throws SQLException {
        String sql = "INSERT INTO hospitalizacion (id, paciente_id, cama_id, medico_id, fecha_ingreso,"
                + " fecha_alta, motivo, estado, costo_dia) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();
        insertar(con, sql, 1, 9, 1, 5, hoy.minusDays(2).toString(), null,
                "Observación por esguince severo", "ACTIVA", 180.0);
        insertar(con, sql, 2, 10, 2, 1, hoy.toString(), null,
                "Post operatorio de apendicectomía", "ACTIVA", 120.0);
        insertar(con, sql, 3, 11, 3, 4, hoy.minusDays(6).toString(), hoy.minusDays(1).toString(),
                "Control prenatal con amenaza de parto prematuro", "ALTA", 150.0);
    }

    private static void cargarFacturas(Connection con) throws SQLException {
        String sqlFactura = "INSERT INTO factura (id, numero, paciente_id, fecha, subtotal, igv, total, pagado,"
                + " estado, tipo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO factura_detalle (factura_id, descripcion, cantidad, precio_unitario)"
                + " VALUES (?, ?, ?, ?)";
        LocalDate hoy = LocalDate.now();

        factura(con, sqlFactura, 1, "F001-00000001", 2, hoy, "80.00", "PENDIENTE", "CONSULTA", "40.00");
        detalle(con, sqlDetalle, 1, "Consulta de Pediatría", 1, 80.0);

        factura(con, sqlFactura, 2, "F001-00000002", 5, hoy.minusDays(1), "90.00", "PAGADA", "CONSULTA", "106.20");
        detalle(con, sqlDetalle, 2, "Consulta de Ginecología", 1, 90.0);

        factura(con, sqlFactura, 3, "F001-00000003", 8, hoy.minusDays(3), "120.00", "PAGADA", "CONSULTA", "141.60");
        detalle(con, sqlDetalle, 3, "Consulta de Cardiología", 1, 120.0);

        factura(con, sqlFactura, 4, "F001-00000004", 11, hoy.minusDays(1), "750.00", "PAGADA", "HOSPITALIZACION", "885.00");
        detalle(con, sqlDetalle, 4, "Hospitalización 5 días - Cama 103", 5, 150.0);

        factura(con, sqlFactura, 5, "F001-00000005", 3, hoy, "8.80", "PENDIENTE", "FARMACIA", "0.00");
        detalle(con, sqlDetalle, 5, "Paracetamol 500 mg", 2, 2.50);
        detalle(con, sqlDetalle, 5, "Ibuprofeno 400 mg", 1, 3.80);

        factura(con, sqlFactura, 6, "F001-00000006", 9, hoy.minusDays(2), "100.00", "PENDIENTE", "CONSULTA", "0.00");
        detalle(con, sqlDetalle, 6, "Consulta de Traumatología", 1, 100.0);

        factura(con, sqlFactura, 7, "F001-00000007", 12, hoy.minusDays(6), "60.00", "PAGADA", "CONSULTA", "70.80");
        detalle(con, sqlDetalle, 7, "Consulta de Medicina General", 1, 60.0);
    }

    private static void factura(Connection con, String sql, int id, String numero, int pacienteId,
            LocalDate fecha, String subtotal, String estado, String tipo, String pagado) throws SQLException {
        BigDecimal base = new BigDecimal(subtotal);
        BigDecimal igv = base.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = base.add(igv).setScale(2, RoundingMode.HALF_UP);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, numero);
            ps.setInt(3, pacienteId);
            ps.setString(4, fecha.toString());
            ps.setDouble(5, base.doubleValue());
            ps.setDouble(6, igv.doubleValue());
            ps.setDouble(7, total.doubleValue());
            ps.setDouble(8, new BigDecimal(pagado).doubleValue());
            ps.setString(9, estado);
            ps.setString(10, tipo);
            ps.executeUpdate();
        }
    }

    private static void detalle(Connection con, String sql, int facturaId, String descripcion,
            int cantidad, double precio) throws SQLException {
        insertar(con, sql, facturaId, descripcion, cantidad, precio);
    }

    private static void cargarPagos(Connection con) throws SQLException {
        String sql = "INSERT INTO pago (factura_id, fecha, monto, metodo, referencia) VALUES (?, ?, ?, ?, ?)";
        LocalDateTime ahora = LocalDateTime.now();
        insertar(con, sql, 2, ahora.minusDays(1).toString(), 106.20, "Tarjeta", "OP-88231");
        insertar(con, sql, 3, ahora.minusDays(3).toString(), 141.60, "Efectivo", null);
        insertar(con, sql, 4, ahora.minusDays(1).toString(), 885.00, "Transferencia", "BCP-99120");
        insertar(con, sql, 7, ahora.minusDays(6).toString(), 70.80, "Yape", "YP-55210");
        insertar(con, sql, 1, ahora.minusDays(1).toString(), 40.00, "Efectivo", "Adelanto");
    }

    private static void insertar(Connection con, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                if (valores[i] == null) {
                    ps.setNull(i + 1, java.sql.Types.NULL);
                } else {
                    ps.setObject(i + 1, valores[i]);
                }
            }
            ps.executeUpdate();
        }
    }
}
