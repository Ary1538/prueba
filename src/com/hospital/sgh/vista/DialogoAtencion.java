package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Cita;
import com.hospital.sgh.modelo.Consulta;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.servicio.ServicioAtencion;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Ui;
import com.hospital.sgh.util.Validacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Window;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Registro de la atención médica de una cita: diagnóstico, tratamiento y
 * signos vitales. Al guardar se emite la factura de la consulta.
 *
 * @author Equipo SGH
 */
public class DialogoAtencion extends DialogoFormulario {

    private final ServicioAtencion servicio = new ServicioAtencion();
    private final Cita cita;

    private final JTextArea txtDiagnostico = Ui.area(3, 40);
    private final JTextArea txtTratamiento = Ui.area(3, 40);
    private final JTextArea txtObservaciones = Ui.area(2, 40);
    private final JTextArea txtMotivo = Ui.area(2, 40);
    private final JTextField txtPresion = Ui.campo(10);
    private final JTextField txtTemperatura = Ui.campo(6);
    private final JTextField txtPeso = Ui.campo(6);
    private final JTextField txtTalla = Ui.campo(6);

    public DialogoAtencion(Window propietario, Cita cita) {
        super(propietario, "Registrar atención médica", "El costo de la consulta se calcula según la especialidad.");
        this.cita = cita;
        setTextoGuardar("Registrar atención");

        Medico medico = new ServicioAdministracion().obtenerMedico(cita.getMedicoId());
        String especialidad = medico == null ? "—" : medico.getEspecialidad();
        BigDecimal costo = servicio.costoConsulta(cita.getMedicoId());

        JPanel resumen = new JPanel(new GridLayout(0, 2, 12, 4));
        resumen.setOpaque(false);
        resumen.setBorder(new EmptyBorder(0, 0, 14, 0));
        resumen.add(rotulo("Paciente"));
        resumen.add(Ui.texto(cita.getPacienteNombre(), com.hospital.sgh.util.Estilo.NEGRITA,
                com.hospital.sgh.util.Estilo.TEXTO));
        resumen.add(rotulo("Médico"));
        resumen.add(Ui.texto(cita.getMedicoNombre(), com.hospital.sgh.util.Estilo.BASE,
                com.hospital.sgh.util.Estilo.TEXTO));
        resumen.add(rotulo("Especialidad"));
        resumen.add(Ui.texto(especialidad, com.hospital.sgh.util.Estilo.BASE,
                com.hospital.sgh.util.Estilo.TEXTO));
        resumen.add(rotulo("Costo de consulta"));
        resumen.add(Ui.texto(Dinero.formato(costo), com.hospital.sgh.util.Estilo.NEGRITA,
                com.hospital.sgh.util.Estilo.PRIMARIO));
        agregar(resumen);

        txtMotivo.setRows(2);
        txtMotivo.setText(cita.getMotivo() == null ? "" : cita.getMotivo());
        agregarCampo("Motivo de consulta", envolver(txtMotivo, 52), 52);

        javax.swing.JPanel diagnosticos = new javax.swing.JPanel(new GridLayout(1, 2, 14, 0));
        diagnosticos.setOpaque(false);
        diagnosticos.setAlignmentX(LEFT_ALIGNMENT);
        diagnosticos.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 160));
        diagnosticos.add(Ui.campoConEtiqueta("Diagnóstico", envolver(txtDiagnostico, 132)));
        diagnosticos.add(Ui.campoConEtiqueta("Tratamiento / receta", envolver(txtTratamiento, 132)));
        agregar(diagnosticos);
        agregarCampo("Observaciones", envolver(txtObservaciones, 52), 52);

        agregarSeccion("Signos vitales");
        agregar(rejilla(
                Ui.campoConEtiqueta("Presión arterial", txtPresion, 120),
                Ui.campoConEtiqueta("Temperatura (°C)", txtTemperatura, 100),
                Ui.campoConEtiqueta("Peso (kg)", txtPeso, 90),
                Ui.campoConEtiqueta("Talla (cm)", txtTalla, 90)));

        setAccionGuardar(this::guardar);
    }

    private JLabel rotulo(String texto) {
        return Ui.etiqueta(texto);
    }

    private JPanel envolver(JTextArea area, int alto) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder());
        javax.swing.JScrollPane scroll = Ui.scroll(area);
        scroll.setPreferredSize(new java.awt.Dimension(240, alto));
        panel.add(scroll, BorderLayout.CENTER);
        panel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, alto));
        return panel;
    }

    private void guardar() {
        Consulta consulta = new Consulta();
        consulta.setMotivo(txtMotivo.getText());
        consulta.setDiagnostico(txtDiagnostico.getText());
        consulta.setTratamiento(txtTratamiento.getText());
        consulta.setObservaciones(txtObservaciones.getText());
        consulta.setPresionArterial(Validacion.texto(txtPresion.getText()));
        consulta.setTemperatura(Validacion.decimalOpcional(txtTemperatura.getText(), "Temperatura", 30, 45));
        consulta.setPeso(Validacion.decimalOpcional(txtPeso.getText(), "Peso", 0.5, 400));
        consulta.setTalla(Validacion.decimalOpcional(txtTalla.getText(), "Talla", 20, 250));

        Factura factura = servicio.registrar(cita, consulta);
        Ui.info(this, "Atención registrada correctamente.\n\n"
                + "Factura generada: " + factura.getNumero()
                + "\nTotal a pagar: " + Dinero.formato(factura.getTotal()));
    }
}
