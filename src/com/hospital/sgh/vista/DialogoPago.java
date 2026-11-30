package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.servicio.ServicioFacturacion;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Registro de un pago (total o parcial) sobre una factura.
 *
 * @author Equipo SGH
 */
public class DialogoPago extends DialogoFormulario {

    private final ServicioFacturacion servicio = new ServicioFacturacion();
    private final Factura factura;
    private final JTextField txtMonto = Ui.campo(10);
    private final JComboBox<String> cboMetodo = Ui.combo("Efectivo", "Tarjeta", "Transferencia", "Yape", "Plin");
    private final JTextField txtReferencia = Ui.campo(16);

    public DialogoPago(Window propietario, Factura factura) {
        super(propietario, "Registrar pago", "Factura " + factura.getNumero() + " · " + factura.getPacienteNombre());
        this.factura = factura;
        setTextoGuardar("Registrar pago");

        JPanel resumen = new JPanel(new GridLayout(0, 2, 12, 4));
        resumen.setOpaque(false);
        resumen.add(Ui.etiqueta("Total de la factura"));
        resumen.add(Ui.texto(Dinero.formato(factura.getTotal()), Estilo.BASE, Estilo.TEXTO));
        resumen.add(Ui.etiqueta("Pagado"));
        resumen.add(Ui.texto(Dinero.formato(factura.getPagado()), Estilo.BASE, Estilo.TEXTO));
        resumen.add(Ui.etiqueta("Saldo pendiente"));
        resumen.add(Ui.texto(Dinero.formato(factura.getSaldo()), Estilo.NEGRITA, Estilo.PELIGRO));
        agregar(resumen);

        txtMonto.setText(factura.getSaldo().toPlainString());
        agregar(rejilla(
                Ui.campoConEtiqueta("Monto a pagar (S/)", txtMonto, 160),
                Ui.campoConEtiqueta("Método de pago", cboMetodo, 200)));
        agregarCampo("Referencia / operación (opcional)", txtReferencia);
        setAccionGuardar(this::guardar);
    }

    private void guardar() {
        servicio.pagar(factura, txtMonto.getText(), (String) cboMetodo.getSelectedItem(), txtReferencia.getText());
    }
}
