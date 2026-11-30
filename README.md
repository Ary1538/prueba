# SGH · Sistema de Gestión Hospitalaria

Aplicación de escritorio desarrollada en **Java 24** con **Java Swing** para la administración integral de un
hospital: pacientes, agenda de citas, atenciones médicas, hospitalización, farmacia y facturación.

El proyecto está organizado como un **proyecto Java with Ant de NetBeans IDE 25** (`nbproject/`, `build.xml`,
`manifest.mf`), incluye las librerías en `lib/` y una base de datos **SQLite embebida** que se crea y carga con
datos de demostración en el primer arranque.

---

## Contenido

1. [Capturas](#capturas)
2. [Módulos](#módulos)
3. [Requisitos](#requisitos)
4. [Cómo ejecutar](#cómo-ejecutar)
5. [Usuarios y roles](#usuarios-y-roles)
6. [Estructura del proyecto](#estructura-del-proyecto)
7. [Arquitectura](#arquitectura)
8. [Base de datos](#base-de-datos)
9. [Reglas de negocio](#reglas-de-negocio)
10. [Solución de problemas](#solución-de-problemas)
11. [Documentación](#documentación)

---

## Capturas

| Inicio de sesión | Panel de control |
|---|---|
| ![Login](docs/capturas/login.png) | ![Panel de control](docs/capturas/inicio.png) |

| Pacientes | Agenda de citas |
|---|---|
| ![Pacientes](docs/capturas/pacientes.png) | ![Citas](docs/capturas/citas.png) |

| Hospitalización y camas | Facturación |
|---|---|
| ![Hospitalización](docs/capturas/hospitalizacion.png) | ![Facturación](docs/capturas/facturacion.png) |

| Farmacia | Reportes |
|---|---|
| ![Farmacia](docs/capturas/farmacia.png) | ![Reportes](docs/capturas/reportes.png) |

Más capturas en [`docs/capturas`](docs/capturas): atenciones, staff médico, diálogos de registro, atención
médica y venta de farmacia.

---

## Módulos

| Módulo | Funcionalidad principal |
|---|---|
| **Inicio** | Indicadores del día, citas de hoy, ocupación de camas y alertas de stock. |
| **Pacientes** | Alta, edición, búsqueda, eliminación controlada y exportación a CSV. |
| **Citas** | Programación con validación de cruces de horario, reprogramación, cancelación, registro de inasistencias y atención. |
| **Atenciones** | Historia clínica: diagnóstico, tratamiento, signos vitales y factura automática de la consulta. |
| **Hospitalización** | Ingreso a camas, mapa visual de camas y alta con factura por días de estancia. |
| **Farmacia** | Inventario, alertas de stock y vencimiento, venta con descuento de stock y factura. |
| **Facturación** | Comprobantes con IGV (18 %), detalle de líneas, pagos parciales/totales y anulación. |
| **Médicos** | Staff médico y catálogo de especialidades con costo de consulta. |
| **Usuarios** | Cuentas, roles, estado y regeneración de contraseñas (solo administrador). |
| **Reportes** | Series de ingresos, atenciones por especialidad, facturas por tipo y estado de camas. |

Extras: exportación de tablas a CSV, búsquedas en vivo, atajos (`Enter` guarda, `Esc` cierra), doble clic para
editar y menú contextual en la agenda de citas.

---

## Requisitos

- **JDK 24** (probado con OpenJDK 24.0.1).
- **NetBeans IDE 25** (opcional; el proyecto también compila con Ant desde la terminal).
- **Apache Ant 1.10+** (el que incluye NetBeans sirve).
- Sistema operativo con entorno gráfico (la interfaz es Swing).

Las dependencias ya están incluidas en `lib/`, no se descarga nada al compilar:

| Librería | Versión | Licencia |
|---|---|---|
| [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) | 3.54.1.0 | Apache 2.0 |
| [SLF4J API](https://www.slf4j.org/) | 2.0.20 | MIT |
| [SLF4J NOP](https://www.slf4j.org/) | 2.0.20 | MIT |

---

## Cómo ejecutar

### 1. Desde NetBeans IDE 25

1. `File → Open Project…` y seleccione la carpeta `prueba/`.
2. NetBeans reconocerá el proyecto como **Java with Ant** (`GestionHospitalaria`).
3. Verifique que la plataforma Java sea **JDK 24** (`Tools → Java Platforms`).
4. `Clean and Build` (`Shift + F11`) y luego `Run` (`F6`).

> El `build.xml` incluido es autónomo y no depende de `nbproject/build-impl.xml`. Si NetBeans regenera ese
> archivo (lo hace al detectar cambios de configuración), no afecta al proyecto: los objetivos `compile`, `jar`,
> `run`, `clean` y `javadoc` están definidos explícitamente.

### 2. Desde la terminal (Ant)

```bash
export JAVA_HOME="$HOME/.sdkman/candidates/java/current"   # ajuste a su JDK 24
ant clean jar
java --enable-native-access=ALL-UNNAMED -jar dist/GestionHospitalaria.jar
```

`dist/` queda con el JAR ejecutable y `dist/lib/` con las dependencias.

### 3. Ejecución rápida sin empaquetar

```bash
ant run
```

La primera ejecución crea `data/hospital.db` y carga los datos de demostración.

---

## Usuarios y roles

| Usuario | Contraseña | Rol | Alcance |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todos los módulos, incluidos usuarios y configuración. |
| `recepcion` | `recepcion123` | Recepción | Pacientes, citas, hospitalización y facturación. |
| `medico` | `medico123` | Médico | Pacientes, citas, atenciones y hospitalización. |
| `farmacia` | `farmacia123` | Farmacia | Inventario y ventas de farmacia. |

Los permisos se aplican en la barra lateral (los módulos no permitidos no se muestran), en los botones de acción
y también en la capa de servicio.

En el inicio de sesión hay botones de **acceso rápido** para los tres perfiles más usados.

---

## Estructura del proyecto

```text
prueba/
├── build.xml                       # Script Ant autónomo (compile, jar, run, clean, javadoc)
├── manifest.mf                     # Manifiesto del JAR
├── nbproject/
│   ├── project.xml                 # Definición del proyecto Java with Ant
│   ├── project.properties          # Clase principal, classpath, nivel de Java 24
│   └── genfiles.properties        # Huellas del script de compilación
├── lib/                            # sqlite-jdbc, slf4j-api y slf4j-nop
├── src/com/hospital/sgh/
│   ├── Principal.java              # Punto de entrada (main)
│   ├── modelo/                     # 19 entidades y enumerados
│   ├── dao/                        # 13 clases de acceso a SQLite
│   ├── servicio/                   # 10 servicios con las reglas de negocio
│   ├── vista/                      # 24 clases Swing (frames, paneles y diálogos)
│   └── util/                       # 14 utilidades (estilo, validación, hash, CSV, gráficos)
├── docs/
│   ├── capturas/                   # Capturas reales de la aplicación
│   ├── esquema.sql                 # DDL completo de la base de datos
│   ├── arquitectura.md             # Decisiones de diseño y modelo de datos
│   └── manual_usuario.md           # Manual de uso por módulo y por rol
└── data/                           # Se crea en tiempo de ejecución (hospital.db)
```

81 archivos fuente, sin dependencias de interfaz externas (todo el estilo visual está implementado con Java2D
y el Look and Feel Nimbus).

---

## Arquitectura

```text
┌──────────────────────────────────────────────────────────────┐
│  Vista (Swing)                                               │
│  LoginFrame · PrincipalFrame · Paneles por módulo · Diálogos │
└──────────────────────────────┬───────────────────────────────┘
                               │ llama servicios, nunca SQL
┌──────────────────────────────▼───────────────────────────────┐
│  Servicio (reglas de negocio y validaciones)                 │
│  Sesión · Autenticación · Pacientes · Citas · Atención ·     │
│  Hospitalización · Farmacia · Facturación · Reportes         │
└──────────────────────────────┬───────────────────────────────┘
                               │
┌──────────────────────────────▼───────────────────────────────┐
│  DAO (JDBC + SQLite)                                         │
│  Usuario · Paciente · Médico · Cita · Consulta · Cama ·      │
│  Hospitalización · Medicamento · Facturación                 │
└──────────────────────────────┬───────────────────────────────┘
                               │
                    data/hospital.db (SQLite)
```

Detalle completo en [`docs/arquitectura.md`](docs/arquitectura.md).

---

## Base de datos

- Motor: **SQLite** embebido (JDBC `org.sqlite.JDBC`), sin servidor ni instalación adicional.
- Archivo: `data/hospital.db` (relativo al directorio desde donde se ejecuta).
- Ruta configurable: `java -Dsgh.db=/ruta/hospital.db -jar dist/GestionHospitalaria.jar`.
- El esquema y los datos de demostración se generan en el primer arranque (`EsquemaBD`).
- Para reiniciar la demostración: cierre la aplicación y elimine `data/hospital.db`.

Tablas: `usuario`, `especialidad`, `medico`, `paciente`, `cita`, `consulta`, `medicamento`, `cama`,
`hospitalizacion`, `factura`, `factura_detalle` y `pago`. El DDL comentado está en
[`docs/esquema.sql`](docs/esquema.sql).

Datos de demostración: 12 pacientes, 6 médicos, 6 especialidades, 12 camas, 12 medicamentos, 12 citas,
5 atenciones, 3 hospitalizaciones, 7 facturas y sus pagos.

---

## Reglas de negocio

- **Contraseñas**: PBKDF2-HMAC-SHA256 con sal aleatoria por usuario y 120 000 iteraciones; nunca se almacena la
  clave en texto plano.
- **Citas**: no se permiten fechas pasadas, horarios fuera de 07:00–19:00 ni dos citas del mismo médico a la
  misma fecha y hora.
- **Atención**: solo citas en estado `PROGRAMADA`; al registrarla se marca `ATENDIDA`, se guarda la consulta y
  se emite la factura con el costo de la especialidad.
- **Facturación**: IGV del 18 %, numeración correlativa `F001-00000001`, pagos parciales y anulación solo si no
  existen pagos registrados; una factura pagada no se puede volver a cobrar.
- **Hospitalización**: un paciente no puede tener dos internamientos activos; el alta libera la cama y factura
  los días de estancia (mínimo 1 día).
- **Farmacia**: la venta valida stock, descuenta unidades y genera la factura; se marcan los medicamentos con
  stock bajo o próximos a vencer.
- **Integridad**: se impide eliminar pacientes con movimientos, médicos con citas, especialidades con médicos y
  el último administrador activo.

---

## Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `ClassNotFoundException: org.sqlite.JDBC` | Falta la librería en el classpath | Verifique `lib/sqlite-jdbc-3.54.1.0.jar` y el classpath del IDE. |
| La ventana no abre en Linux sin escritorio | Entorno sin servidor gráfico | Ejecute en una sesión con entorno gráfico (o Xvfb). |
| Aviso *restricted method … native access* en Java 24 | SQLite carga una librería nativa | Use `--enable-native-access=ALL-UNNAMED` (ya configurado para `ant run` y el manifiesto del JAR). |
| Los datos de demostración tienen fechas antiguas | Las fechas se generan al crear la base | Elimine `data/hospital.db` y vuelva a iniciar. |
| NetBeans marca referencias rotas | Plataforma Java distinta de JDK 24 | `Tools → Java Platforms` y fije JDK 24 como plataforma del proyecto. |

---

## Documentación

- [Manual de usuario](docs/manual_usuario.md)
- [Arquitectura y modelo de datos](docs/arquitectura.md)
- [Esquema SQL](docs/esquema.sql)

---

**Proyecto académico** · Java 24 · Swing · SQLite · NetBeans IDE 25 · 2026
