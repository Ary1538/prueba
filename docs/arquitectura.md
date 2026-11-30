# Arquitectura · SGH

## 1. Objetivo

Documentar la organización interna del Sistema de Gestión Hospitalaria, las decisiones de diseño y el modelo de
datos, de modo que el proyecto pueda mantenerse y ampliarse sin conocer previamente el código.

## 2. Tecnologías

| Elemento | Elección | Motivo |
|---|---|---|
| Lenguaje | Java 24 | Requisito del curso y versión instalada en el entorno. |
| Interfaz | Java Swing + Java2D | Sin dependencias externas; control total del estilo. |
| Look and Feel | Nimbus con paleta propia | Aspecto uniforme en Windows, Linux y macOS. |
| Persistencia | SQLite 3 (JDBC) | Base embebida, sin servidor, ideal para una demo reproducible. |
| Seguridad | PBKDF2-HMAC-SHA256 | Hash con sal; no se almacenan contraseñas en claro. |
| Build | Apache Ant (`build.xml`) | Formato nativo de los proyectos Java with Ant de NetBeans. |
| Gráficos | Java2D (`GraficoBarras`) | Series de reportes sin librerías de terceros. |

## 3. Capas

```text
vista ──► servicio ──► dao ──► SQLite
  │           │          │
  └─ util ◄───┴──────────┘
```

| Capa | Paquete | Responsabilidad | No debe |
|---|---|---|---|
| Vista | `com.hospital.sgh.vista` | Componer pantallas, capturar eventos, mostrar errores. | Escribir SQL ni decidir reglas de negocio. |
| Servicio | `com.hospital.sgh.servicio` | Validar, aplicar reglas y coordinar varios DAO. | Construir componentes Swing. |
| DAO | `com.hospital.sgh.dao` | Traducir objetos a SQL y viceversa. | Validar reglas de negocio. |
| Modelo | `com.hospital.sgh.modelo` | Entidades y enumerados del dominio. | Conocer la base de datos o la vista. |
| Util | `com.hospital.sgh.util` | Estilo, validaciones, fechas, dinero, hash, CSV, gráficos. | Depender de la vista o del DAO. |

### 3.1 Vista

- `LoginFrame`: autenticación y acceso rápido de demostración.
- `PrincipalFrame`: barra lateral, barra superior, menú, reloj y navegación por `CardLayout`. Los paneles se crean
  de forma diferida y se refrescan mediante la interfaz `Recargable`.
- `Panel*`: un panel por módulo; reutiliza `Ui` (fábrica de componentes), `Tarjeta` (contenedor redondeado) y
  `Boton` (botón plano con estados).
- `DialogoFormulario`: base de todos los formularios; aporta encabezado, cuerpo desplazable, botonera
  Guardar/Cancelar, validación de negocio y cierre con `Esc`.
- `Dialogo*`: formularios concretos; construyen la entidad y delegan en el servicio.

### 3.2 Servicio

| Servicio | Responsabilidad |
|---|---|
| `Sesion` | Usuario activo y matriz de permisos por rol. |
| `ServicioAutenticacion` | Login, cierre de sesión y cambio de contraseña. |
| `ServicioPacientes` | Validación y CRUD de pacientes; bloqueo de bajas con movimientos. |
| `ServicioAdministracion` | Médicos, especialidades y usuarios. |
| `ServicioCitas` | Agenda, cruces de horario, cancelación e inasistencias. |
| `ServicioAtencion` | Registro de consulta + factura automática + cambio de estado de la cita. |
| `ServicioHospitalizacion` | Ingreso, alta, liberación de cama y factura por estancia. |
| `ServicioFarmacia` | Inventario, validación de stock, venta y descuento. |
| `ServicioFacturacion` | Pagos, anulación, totales y series. |
| `ServicioReportes` | Indicadores y series para el inicio y los reportes. |

### 3.3 DAO

Cada DAO abre una conexión con `ConexionBD.obtener()`, la cierra en `try-with-resources` y convierte
`SQLException` en `ReglaNegocioException` con un mensaje comprensible. `EsquemaBD` crea las tablas y carga los
datos de demostración solo si la tabla `usuario` está vacía.

`FacturacionDAO.insertar` y `FacturacionDAO.registrarPago` usan transacciones (`autoCommit = false` + `commit` /
`rollback`) porque afectan a varias tablas.

## 4. Flujos clave

### 4.1 Atención de una cita

```text
PanelCitas/ PanelAtenciones
  └─ DialogoAtencion (captura datos)
       └─ ServicioAtencion.registrar(cita, consulta)
            1. valida estado PROGRAMADA y que no exista consulta previa
            2. ConsultaDAO.insertar
            3. CitaDAO.cambiarEstado(ATENDIDA)
            4. FacturacionDAO.insertar(factura con detalle)
            5. devuelve la factura para mostrarla al usuario
```

### 4.2 Alta hospitalaria

```text
PanelHospitalizacion → ServicioHospitalizacion.darAlta(id)
  1. verifica que la hospitalización esté ACTIVA
  2. HospitalizacionDAO.darAlta(fecha de hoy)
  3. CamaDAO.cambiarEstado(DISPONIBLE)
  4. calcula días (mínimo 1) × costo/día
  5. FacturacionDAO.insertar(factura HOSPITALIZACION)
```

### 4.3 Venta de farmacia

```text
DialogoVenta → ServicioFarmacia.vender(pacienteId, cantidades)
  1. valida cada medicamento y su stock
  2. arma los detalles y los totales (IGV 18 %)
  3. FacturacionDAO.insertar(factura FARMACIA)
  4. MedicamentoDAO.descontarStock por cada línea
```

## 5. Modelo de datos

```text
especialidad 1 ─── n medico 1 ─── n cita n ─── 1 paciente
                                   │
                                   └── 1 consulta (0..1 por cita)

paciente 1 ─── n hospitalizacion n ─── 1 cama
paciente 1 ─── n factura 1 ─── n factura_detalle
factura 1 ─── n pago
medicamento (independiente; se descuenta al vender)
```

Entidades principales y campos relevantes:

- **paciente**: documento único, nombres, apellidos, fecha de nacimiento, género, contacto, tipo de sangre,
  alergias, seguro.
- **medico**: documento único, colegiatura, especialidad, estado.
- **cita**: paciente, médico, fecha, hora, motivo, estado (`PROGRAMADA`, `ATENDIDA`, `CANCELADA`, `NO_ASISTIO`).
- **consulta**: cita, paciente, médico, fecha, diagnóstico, tratamiento, signos vitales, costo.
- **hospitalizacion**: paciente, cama, médico, ingreso, alta, estado, costo por día.
- **cama**: número único, piso, tipo, estado, costo por día.
- **medicamento**: código único, presentación, laboratorio, precio, stock, stock mínimo, vencimiento.
- **factura**: número único, paciente, fecha, subtotal, IGV, total, pagado, estado, tipo.
- **factura_detalle**: descripción, cantidad, precio unitario.
- **pago**: factura, fecha, monto, método, referencia.

El DDL completo está en [`esquema.sql`](esquema.sql).

## 6. Permisos

`Sesion.puedeVer(modulo)` controla qué aparece en la navegación y `Sesion.puedeEditar(modulo)` qué acciones se
habilitan. La comprobación se repite en los servicios críticos para que una llamada directa no salte las
restricciones de la interfaz.

| Módulo | Administrador | Recepción | Médico | Farmacia |
|---|---|---|---|---|
| Inicio | ✔ | ✔ | ✔ | ✔ |
| Pacientes | ✔ | ✔ | ✔ | — |
| Citas | ✔ | ✔ | ✔ | — |
| Atenciones | ✔ | — | ✔ | — |
| Hospitalización | ✔ | ✔ | ✔ | — |
| Farmacia | ✔ | — | — | ✔ |
| Facturación | ✔ | ✔ | — | — |
| Médicos | ✔ (edita) | ver | ver | — |
| Usuarios | ✔ | — | — | — |
| Reportes | ✔ | ✔ | ✔ | — |

## 7. Decisiones de diseño

1. **SQLite en lugar de MySQL**: elimina la instalación y configuración de un servidor, lo que hace la demo
   reproducible en cualquier equipo; el acceso está aislado en los DAO, por lo que migrar a MySQL solo requiere
   cambiar `ConexionBD` y el controlador JDBC.
2. **Dinero con `BigDecimal`**: evita errores de redondeo en el IGV y los saldos. En SQLite se persiste como
   `REAL` y se redondea a dos decimales al leer.
3. **Fechas con `java.time`**: `LocalDate`/`LocalTime` se almacenan como texto ISO 8601, lo que permite ordenar y
   comparar con SQL estándar.
4. **Sin librería de estilos externa**: se usó Nimbus más componentes propios (`Boton`, `Tarjeta`, `GraficoBarras`)
   para mantener el proyecto liviano y sin dependencias de interfaz.
5. **Validación en el servicio**: los formularios construyen objetos y llaman al servicio; si algo no cumple, se
   lanza `ReglaNegocioException` y `DialogoFormulario` la muestra al usuario sin cerrar el diálogo.
6. **Paneles bajo demanda**: solo se crea el panel del módulo que se visita; el arranque es más rápido y el
   consumo de memoria menor.
7. **Permisos en dos niveles**: la interfaz oculta lo que no corresponde y los servicios vuelven a comprobar el
   rol en operaciones sensibles.

## 8. Convenciones

- Paquetes en singular (`modelo`, `dao`, `servicio`, `vista`, `util`).
- Clases y métodos en español, `camelCase`; constantes en mayúsculas.
- Nombres de tablas y columnas en `snake_case`.
- DAO: métodos `listar`, `buscar`, `obtener`, `insertar`, `actualizar`, `eliminar`.
- Todo texto visible al usuario está en español.
- Las excepciones de negocio llevan mensajes accionables, sin jerga técnica.

## 9. Extensiones sugeridas

- Roles con permisos configurables en base de datos.
- Historial de auditoría de cambios (quién y cuándo).
- Recordatorios de citas por correo o SMS.
- Impresión de la factura en PDF (JavaFX o librería externa).
- Migración a MySQL/PostgreSQL y respaldos automáticos.
- Pruebas unitarias con JUnit sobre los servicios y una base temporal.
