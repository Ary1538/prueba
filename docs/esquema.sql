-- =====================================================================
--  SGH · Sistema de Gestión Hospitalaria
--  Esquema de la base de datos SQLite (v1.0)
--
--  El archivo real se crea automáticamente en data/hospital.db la primera
--  vez que se ejecuta la aplicación. Este script documenta el DDL y puede
--  usarse para inspeccionar o recrear la estructura con la herramienta
--  sqlite3:
--
--      sqlite3 hospital.db < docs/esquema.sql
--
--  Los datos de demostración los inserta EsquemaBD (con contraseñas
--  hasheadas con PBKDF2), por lo que no se incluyen aquí.
-- =====================================================================

PRAGMA foreign_keys = ON;

-- Usuarios que inician sesión ------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario     TEXT    NOT NULL UNIQUE,
    clave_hash  TEXT    NOT NULL,          -- iteraciones:salBase64:hashBase64
    nombre      TEXT    NOT NULL,
    rol         TEXT    NOT NULL,          -- ADMINISTRADOR | RECEPCION | MEDICO | FARMACIA
    activo      INTEGER NOT NULL DEFAULT 1,
    creado_en   TEXT    NOT NULL           -- ISO-8601
);

-- Catálogo de especialidades -------------------------------------------
CREATE TABLE IF NOT EXISTS especialidad (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre         TEXT    NOT NULL UNIQUE,
    descripcion    TEXT,
    costo_consulta REAL    NOT NULL DEFAULT 0
);

-- Staff médico ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS medico (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    nombres         TEXT    NOT NULL,
    apellidos       TEXT    NOT NULL,
    documento       TEXT    NOT NULL UNIQUE,
    telefono        TEXT,
    email           TEXT,
    colegiatura     TEXT,
    especialidad_id INTEGER NOT NULL,
    activo          INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (especialidad_id) REFERENCES especialidad(id)
);

-- Pacientes ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS paciente (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    documento        TEXT    NOT NULL UNIQUE,
    nombres          TEXT    NOT NULL,
    apellidos        TEXT    NOT NULL,
    fecha_nacimiento TEXT,
    genero           TEXT    NOT NULL DEFAULT 'OTRO',
    telefono         TEXT,
    email            TEXT,
    direccion        TEXT,
    tipo_sangre      TEXT,
    alergias         TEXT,
    asegurado        INTEGER NOT NULL DEFAULT 0,
    creado_en        TEXT    NOT NULL
);

-- Agenda de citas ------------------------------------------------------
CREATE TABLE IF NOT EXISTS cita (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    paciente_id INTEGER NOT NULL,
    medico_id   INTEGER NOT NULL,
    fecha       TEXT    NOT NULL,          -- yyyy-MM-dd
    hora        TEXT    NOT NULL,          -- HH:mm
    motivo      TEXT,
    estado      TEXT    NOT NULL DEFAULT 'PROGRAMADA',
    creado_en   TEXT    NOT NULL,
    FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    FOREIGN KEY (medico_id)   REFERENCES medico(id)
);

CREATE INDEX IF NOT EXISTS idx_cita_fecha  ON cita(fecha);
CREATE INDEX IF NOT EXISTS idx_cita_medico ON cita(medico_id, fecha, hora);

-- Historia clínica -----------------------------------------------------
CREATE TABLE IF NOT EXISTS consulta (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    cita_id         INTEGER,
    paciente_id     INTEGER NOT NULL,
    medico_id       INTEGER NOT NULL,
    fecha           TEXT    NOT NULL,
    motivo          TEXT,
    diagnostico     TEXT,
    tratamiento     TEXT,
    observaciones   TEXT,
    presion_arterial TEXT,
    temperatura     REAL,
    peso            REAL,
    talla           REAL,
    costo           REAL    NOT NULL DEFAULT 0,
    FOREIGN KEY (cita_id)     REFERENCES cita(id),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    FOREIGN KEY (medico_id)   REFERENCES medico(id)
);

-- Inventario de farmacia -----------------------------------------------
CREATE TABLE IF NOT EXISTS medicamento (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo        TEXT    NOT NULL UNIQUE,
    nombre        TEXT    NOT NULL,
    presentacion  TEXT,
    laboratorio   TEXT,
    precio        REAL    NOT NULL DEFAULT 0,
    stock         INTEGER NOT NULL DEFAULT 0,
    stock_minimo  INTEGER NOT NULL DEFAULT 0,
    vencimiento   TEXT
);

-- Camas hospitalarias --------------------------------------------------
CREATE TABLE IF NOT EXISTS cama (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    numero    TEXT    NOT NULL UNIQUE,
    piso      TEXT,
    tipo      TEXT,
    estado    TEXT    NOT NULL DEFAULT 'DISPONIBLE',  -- DISPONIBLE | OCUPADA | MANTENIMIENTO
    costo_dia REAL    NOT NULL DEFAULT 0
);

-- Internamientos -------------------------------------------------------
CREATE TABLE IF NOT EXISTS hospitalizacion (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    paciente_id   INTEGER NOT NULL,
    cama_id       INTEGER NOT NULL,
    medico_id     INTEGER NOT NULL,
    fecha_ingreso TEXT    NOT NULL,
    fecha_alta    TEXT,
    motivo        TEXT,
    estado        TEXT    NOT NULL DEFAULT 'ACTIVA',  -- ACTIVA | ALTA | ANULADA
    costo_dia     REAL    NOT NULL DEFAULT 0,
    FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    FOREIGN KEY (cama_id)     REFERENCES cama(id),
    FOREIGN KEY (medico_id)   REFERENCES medico(id)
);

-- Facturación ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS factura (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    numero      TEXT    NOT NULL UNIQUE,   -- F001-00000001
    paciente_id INTEGER NOT NULL,
    fecha       TEXT    NOT NULL,
    subtotal    REAL    NOT NULL DEFAULT 0,
    igv         REAL    NOT NULL DEFAULT 0,
    total       REAL    NOT NULL DEFAULT 0,
    pagado      REAL    NOT NULL DEFAULT 0,
    estado      TEXT    NOT NULL DEFAULT 'PENDIENTE',
    tipo        TEXT    NOT NULL DEFAULT 'CONSULTA',
    FOREIGN KEY (paciente_id) REFERENCES paciente(id)
);

CREATE TABLE IF NOT EXISTS factura_detalle (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    factura_id      INTEGER NOT NULL,
    descripcion     TEXT    NOT NULL,
    cantidad        INTEGER NOT NULL DEFAULT 1,
    precio_unitario REAL    NOT NULL DEFAULT 0,
    FOREIGN KEY (factura_id) REFERENCES factura(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS pago (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    factura_id INTEGER NOT NULL,
    fecha      TEXT    NOT NULL,
    monto      REAL    NOT NULL,
    metodo     TEXT    NOT NULL,
    referencia TEXT,
    FOREIGN KEY (factura_id) REFERENCES factura(id) ON DELETE CASCADE
);
