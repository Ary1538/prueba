package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.modelo.Paciente;
import com.hospital.sgh.servicio.ServicioFarmacia;
import com.hospital.sgh.servicio.ServicioPacientes;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Venta de medicamentos: selección de paciente, líneas de detalle y total.
 *
 * @author Equipo SGH
 */
public class DialogoVenta extends DialogoFormulario {

    private final ServicioFarmacia servicio = new ServicioFarmacia();
    private final JComboBox<Paciente> cboPaciente;
    private final JComboBox<Medicamento> cboMedicamento;
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JTable tabla = Ui.tablaNueva("Medicamento", "Precio", "Cantidad", "Subtotal");
    private final DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    private final JLabel lblTotal = Ui.texto("Total: S/ 0.00", Estilo.SUBTITULO, Estilo.PRIMARIO);
    private final Map<Integer, Integer> cantidades = new LinkedHashMap<>();
    private final Map<Integer, Medicamento> catalogo = new LinkedHashMap<>();

    public DialogoVenta(Window propietario) {
        super(propietario, "Venta de farmacia", "Agregue los medicamentos y registre el cobro.");
        setTextoGuardar("Cobrar venta");
        List<Paciente> pacientes = new ServicioPacientes().listar();
        List<Medicamento> medicamentos = servicio.listar();
        cboPaciente = Ui.combo(pacientes);
        cboMedicamento = Ui.combo(medicamentos);

        agregar(Ui.campoConEtiqueta("Paciente", cboPaciente, 480));

        JPanel agregado = new JPanel(new java.awt.GridLayout(1, 3, 10, 0));
        agregado.setOpaque(false);
        agregado.add(Ui.campoConEtiqueta("Medicamento", cboMedicamento, 240));
        agregado.add(Ui.campoConEtiqueta("Cantidad", spnCantidad, 70));
        Boton btnAgregar = new Boton("Agregar", Boton.Tipo.SECUNDARIO);
        btnAgregar.setMaximumSize(new Dimension(110, 34));
        JPanel contenedorBoton = Ui.transparente(new BorderLayout());
        contenedorBoton.add(btnAgregar, BorderLayout.SOUTH);
        agregado.add(contenedorBoton);
        agregar(agregado);

        JScrollPane scrollTabla = Ui.scroll(tabla);
        scrollTabla.setPreferredSize(new Dimension(480, 168));
        scrollTabla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 168));
        scrollTabla.setBorder(javax.swing.BorderFactory.createLineBorder(Estilo.BORDE));
        Ui.anchos(tabla, 240, 80, 70, 90);
        agregar(scrollTabla);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(lblTotal, BorderLayout.EAST);
        Boton btnQuitar = new Boton("Quitar línea", Boton.Tipo.PLANO);
        btnQuitar.addActionListener(e -> quitarSeleccion());
        pie.add(btnQuitar, BorderLayout.WEST);
        agregar(pie);

        btnAgregar.addActionListener(e -> agregarLinea());
        setAccionGuardar(this::cobrar);
    }

    private void agregarLinea() {
        Medicamento medicamento = (Medicamento) cboMedicamento.getSelectedItem();
        if (medicamento == null) {
            Ui.error(this, "Seleccione un medicamento.");
            return;
        }
        int cantidad = ((Number) spnCantidad.getValue()).intValue();
        int acumulado = cantidades.getOrDefault(medicamento.getId(), 0) + cantidad;
        if (acumulado > medicamento.getStock()) {
            Ui.error(this, "Stock insuficiente de " + medicamento.getNombre()
                    + ". Disponible: " + medicamento.getStock() + " unidad(es).");
            return;
        }
        cantidades.put(medicamento.getId(), acumulado);
        catalogo.put(medicamento.getId(), medicamento);
        refrescar();
    }

    private void quitarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        List<Integer> claves = new ArrayList<>(cantidades.keySet());
        if (fila < claves.size()) {
            cantidades.remove(claves.get(fila));
            catalogo.remove(claves.get(fila));
            refrescar();
        }
    }

    private void refrescar() {
        modelo.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            Medicamento medicamento = catalogo.get(entrada.getKey());
            BigDecimal subtotal = medicamento.getPrecio().multiply(BigDecimal.valueOf(entrada.getValue()));
            modelo.addRow(new Object[]{
                medicamento.getNombre(),
                medicamento.getPrecio(),
                entrada.getValue(),
                subtotal
            });
            total = total.add(subtotal);
        }
        lblTotal.setText("Total: " + Dinero.formato(total));
    }

    private void cobrar() {
        Paciente paciente = (Paciente) cboPaciente.getSelectedItem();
        if (paciente == null) {
            throw new ReglaNegocioException("Seleccione el paciente de la venta.");
        }
        Factura factura = servicio.vender(paciente.getId(), cantidades);
        cantidades.clear();
        refrescar();
        Ui.info(this, "Venta registrada correctamente.\n\nFactura generada: "
                + factura.getNumero() + "\nTotal: " + Dinero.formato(factura.getTotal()));
    }
}
