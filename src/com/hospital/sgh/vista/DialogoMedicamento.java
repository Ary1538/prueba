package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.servicio.ServicioFarmacia;
import com.hospital.sgh.util.Fechas;
import com.hospital.sgh.util.Ui;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JTextField;

/**
 * Formulario de alta y edición de medicamentos.
 *
 * @author Equipo SGH
 */
public class DialogoMedicamento extends DialogoFormulario {

    private final ServicioFarmacia servicio = new ServicioFarmacia();
    private final Medicamento original;

    private final JTextField txtCodigo = Ui.campo(10);
    private final JTextField txtNombre = Ui.campo(18);
    private final JTextField txtPresentacion = Ui.campo(14);
    private final JTextField txtLaboratorio = Ui.campo(14);
    private final JTextField txtPrecio = Ui.campo(8);
    private final JTextField txtStock = Ui.campo(6);
    private final JTextField txtStockMinimo = Ui.campo(6);
    private final JTextField txtVencimiento = Ui.campo(10);

    public DialogoMedicamento(Window propietario, Medicamento medicamento) {
        super(propietario,
                medicamento == null ? "Nuevo medicamento" : "Editar medicamento",
                "Registre los datos del medicamento y su stock en almacén.");
        this.original = medicamento;

        agregar(rejilla(
                Ui.campoConEtiqueta("Código", txtCodigo, 160),
                Ui.campoConEtiqueta("Nombre", txtNombre, 240)));
        agregar(rejilla(
                Ui.campoConEtiqueta("Presentación", txtPresentacion, 180),
                Ui.campoConEtiqueta("Laboratorio", txtLaboratorio, 180)));
        agregar(rejilla(
                Ui.campoConEtiqueta("Precio unitario", txtPrecio, 110),
                Ui.campoConEtiqueta("Stock actual", txtStock, 90),
                Ui.campoConEtiqueta("Stock mínimo", txtStockMinimo, 90)));
        agregarCampo("Vencimiento (dd/MM/yyyy)", txtVencimiento);

        if (medicamento != null) {
            txtCodigo.setText(medicamento.getCodigo());
            txtNombre.setText(medicamento.getNombre());
            txtPresentacion.setText(medicamento.getPresentacion());
            txtLaboratorio.setText(medicamento.getLaboratorio());
            txtPrecio.setText(String.valueOf(medicamento.getPrecio()));
            txtStock.setText(String.valueOf(medicamento.getStock()));
            txtStockMinimo.setText(String.valueOf(medicamento.getStockMinimo()));
            txtVencimiento.setText(Fechas.fecha(medicamento.getVencimiento()));
        } else {
            txtCodigo.setText("MED-");
            txtStock.setText("0");
            txtStockMinimo.setText("10");
            txtPrecio.setText("0.00");
            txtVencimiento.setText(Fechas.fecha(LocalDate.now().plusYears(1)));
        }
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        Medicamento medicamento = new Medicamento();
        medicamento.setId(original == null ? 0 : original.getId());
        medicamento.setCodigo(txtCodigo.getText());
        medicamento.setNombre(txtNombre.getText());
        medicamento.setPresentacion(txtPresentacion.getText());
        medicamento.setLaboratorio(txtLaboratorio.getText());
        medicamento.setPrecio(com.hospital.sgh.util.Validacion.decimal(txtPrecio.getText(), "Precio", 0, 100000));
        medicamento.setStock(com.hospital.sgh.util.Validacion.entero(txtStock.getText(), "Stock", 0, 1000000));
        medicamento.setStockMinimo(com.hospital.sgh.util.Validacion.entero(txtStockMinimo.getText(), "Stock mínimo", 0, 1000000));
        medicamento.setVencimiento(Fechas.parsearFecha(txtVencimiento.getText()));
        servicio.guardar(medicamento);
    }
}
