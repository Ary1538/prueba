# Manual de usuario · SGH

Este manual describe el uso cotidiano del Sistema de Gestión Hospitalaria (SGH) por parte del personal del
hospital. Está organizado por módulos y por roles.

---

## 1. Ingreso al sistema

1. Ejecute la aplicación (NetBeans: **Run**; terminal: `java -jar dist/GestionHospitalaria.jar`).
2. Ingrese su **usuario** y **contraseña**.
3. Pulse **Ingresar al sistema** (o `Enter`).

En la pantalla de acceso encontrará botones de acceso rápido para los perfiles de demostración:

| Perfil | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Recepción | `recepcion` | `recepcion123` |
| Médico | `medico` | `medico123` |
| Farmacia | `farmacia` | `farmacia123` |

Si el usuario está inactivo o las credenciales son incorrectas, aparecerá un mensaje en rojo bajo el campo de
contraseña.

### Cerrar sesión

Use el botón **Cerrar sesión** del pie de la barra lateral o el menú **Sesión → Cerrar sesión**. Se solicita
confirmación y se vuelve a la pantalla de acceso.

### Cambiar de módulo

La barra lateral muestra únicamente los módulos permitidos para su rol. El módulo activo se resalta en color.

---

## 2. Panel de control (Inicio)

Presenta:

- **Indicadores**: pacientes registrados, citas de hoy, camas ocupadas y facturación del mes.
- **Citas de hoy**: hora, paciente, médico y estado.
- **Ocupación de camas**: barras por estado (disponibles, ocupadas, mantenimiento).
- **Reposición de farmacia**: medicamentos con stock igual o inferior al mínimo.

El botón **Agendar cita** abre el formulario de nueva cita con la fecha de hoy precargada.

---

## 3. Pacientes

### Buscar

Escriba en **Buscar** (documento, nombres o apellidos) y pulse `Enter` o **Buscar**. **Limpiar** restaura la
lista completa.

### Registrar un paciente

1. Pulse **Nuevo paciente**.
2. Complete documento (8 a 12 dígitos), nombres, apellidos y fecha de nacimiento (`dd/MM/yyyy`).
3. Seleccione género, tipo de sangre y, si corresponde, marque **Paciente asegurado**.
4. Pulse **Guardar**. Los campos se validan antes de grabar y el documento no puede repetirse.

### Editar o eliminar

Seleccione una fila y use **Editar** o **Eliminar** (también puede hacer doble clic para editar). No se pueden
eliminar pacientes con citas, atenciones, hospitalizaciones o facturas registradas.

### Exportar

**Exportar** genera un archivo CSV (UTF-8, separado por `;`) con las filas visibles, listo para Excel.

---

## 4. Citas

### Consultar la agenda

1. Escriba la fecha en formato `dd/MM/yyyy` (o pulse **Hoy**) y presione `Enter`.
2. Filtre por estado con el selector (**Todos**, **Programada**, **Atendida**, **Cancelada**, **No asistió**).
3. El pie indica cuántas citas hay y cuántas están programadas/atendidas.

### Agendar una cita

1. Pulse **Nueva cita**.
2. Seleccione paciente y médico; indique fecha, hora (`HH:mm`) y motivo.
3. **Guardar**. El sistema valida:
   - que la fecha no sea pasada;
   - que la hora esté entre 07:00 y 19:00;
   - que el médico no tenga otra cita **programada** en la misma fecha y hora.

### Reprogramar, cancelar o registrar inasistencia

- Doble clic sobre una cita **programada** para reprogramarla.
- Clic derecho sobre la fila abre el menú: **Reprogramar cita**, **Marcar como no asistió** y **Cancelar cita**.
- **Cancelar cita** pide confirmación. Una cita atendida no se puede cancelar.

### Atender una cita

1. Seleccione una cita **programada**.
2. Pulse **Atender**; se abre el formulario de atención médica (ver sección 5).

---

## 5. Atenciones médicas

Muestra las consultas registradas con fecha, paciente, médico, especialidad, diagnóstico y costo. El buscador
filtra por paciente, médico, especialidad o diagnóstico.

### Registrar una atención

1. Pulse **Atender cita**.
2. Elija una de las citas **programadas para hoy** en el cuadro de selección.
3. Complete motivo, diagnóstico y tratamiento (obligatorios), observaciones y signos vitales (opcionales).
4. Pulse **Registrar atención**.

Al guardar:

- la cita pasa a **Atendida**;
- se crea la consulta en la historia clínica;
- se emite automáticamente una factura por el costo de la especialidad y se muestra su número y total.

Seleccione una fila para ver el detalle clínico en el panel inferior (diagnóstico, tratamiento y signos
vitales).

---

## 6. Hospitalización

### Ingresar un paciente

1. Pulse **Nuevo ingreso**.
2. Seleccione paciente, médico responsable y una cama **disponible**.
3. Indique el motivo y confirme. El costo por día se muestra bajo el selector de cama.
4. Al registrar, la cama pasa a **Ocupada**.

Un paciente no puede tener dos hospitalizaciones activas al mismo tiempo.

### Dar de alta

1. Seleccione la fila del paciente internado.
2. Pulse **Dar de alta** y confirme.
3. El sistema libera la cama, registra la fecha de alta y emite la factura por los días de estancia
   (mínimo un día).

### Mapa de camas

El panel derecho muestra las 12 camas agrupadas por estado:

- **Verde**: disponible.
- **Azul**: ocupada.
- **Rojo**: en mantenimiento.

---

## 7. Farmacia

### Inventario

La tabla muestra código, medicamento, presentación, laboratorio, precio, stock, stock mínimo, vencimiento y
estado calculado (**OK**, **Stock bajo**, **Por vencer**, **Vencido**). Puede filtrar por **Stock bajo** o
**Por vencer** y buscar por nombre, código o laboratorio.

### Alta y edición

**Nuevo** y **Editar** permiten registrar o actualizar medicamentos. El código es único y la fecha de
vencimiento no puede ser anterior a hoy.

### Vender

1. Pulse **Vender**.
2. Seleccione el paciente y el medicamento, indique la cantidad y pulse **Agregar**.
3. Repita para más productos; puede quitar una línea con **Quitar línea**.
4. Pulse **Cobrar venta**. Se valida el stock, se descuenta y se emite la factura de farmacia.

### Alertas

El encabezado resume el total de medicamentos, cuántos tienen stock bajo y el valor del inventario. El panel de
inicio también muestra los productos que requieren reposición.

---

## 8. Facturación

### Consultar comprobantes

Filtre por número o paciente y por estado (**Todos**, **Pendiente**, **Pagada**, **Anulada**). El pie muestra
las facturas del mes y el saldo pendiente total.

### Ver el detalle

Al seleccionar una factura se muestran sus líneas (descripción, cantidad, precio y subtotal) y los totales:
subtotal, IGV (18 %), total, pagado y saldo.

### Registrar un pago

1. Seleccione una factura **pendiente**.
2. Pulse **Registrar pago**.
3. El monto se precarga con el saldo; ajuste si es un pago parcial, elija el método (efectivo, tarjeta,
   transferencia, Yape o Plin) y agregue una referencia si lo desea.
4. Confirme. Si el pago cubre el total, la factura pasa a **Pagada**.

### Anular

Solo se pueden anular facturas sin pagos registrados. La anulación no borra el comprobante: cambia su estado a
**Anulada**.

---

## 9. Staff médico

Dos pestañas:

- **Médicos**: documento, nombre, especialidad, colegiatura, teléfono, correo y estado. Alta, edición y baja
  (solo administrador). No se puede eliminar un médico con citas o atenciones.
- **Especialidades**: nombre, descripción y costo de consulta. El costo se usa para facturar las atenciones.

---

## 10. Usuarios (solo administrador)

Permite crear cuentas, asignar rol (**Administrador**, **Recepción**, **Médico**, **Farmacia**), activarlas o
desactivarlas y cambiar contraseñas.

- El nombre de usuario debe tener entre 4 y 20 caracteres (letras, números, punto, guion o guion bajo).
- La contraseña debe tener al menos 6 caracteres.
- En edición, deje las contraseñas vacías para conservar la actual.
- No puede eliminar su propio usuario ni el último administrador activo.

---

## 11. Reportes

Cuatro indicadores y cuatro gráficos:

1. **Ingresos facturados** de los últimos seis meses.
2. **Atenciones por especialidad**.
3. **Facturas por tipo de servicio** (consulta, hospitalización, farmacia).
4. **Camas por estado**.

El botón **Actualizar** vuelve a consultar la base de datos.

---

## 12. Preguntas frecuentes

**No veo un módulo en la barra lateral.**
Su rol no tiene permiso para ese módulo. Inicie sesión con un usuario administrador si necesita acceso total.

**¿Dónde se guardan los datos?**
En `data/hospital.db`, junto al proyecto. La ruta aparece en la barra inferior de la ventana principal.

**¿Cómo reinicio los datos de demostración?**
Cierre la aplicación y elimine `data/hospital.db`; se volverá a crear con la carga inicial.

**¿Puedo exportar lo que veo?**
Sí. Los módulos con botón **Exportar** generan un CSV con las filas visibles en ese momento.

**¿Qué significan los colores de estado?**
Verde: correcto (atendida, pagada, disponible, activa). Ámbar: pendiente o programada. Rojo: cancelada, anulada,
no asistió, mantenimiento o vencido. Azul: ocupada.

**¿Cómo salgo rápido de un formulario?**
`Esc` cierra el diálogo sin guardar; `Enter` guarda.
