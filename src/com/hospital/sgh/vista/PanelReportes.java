package com.hospital.sgh.vista;

import com.hospital.sgh.servicio.ServicioReportes;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.GraficoBarras;
import com.hospital.sgh.util.Tarjeta;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Reportes e indicadores estadísticos del hospital.
 *
 * @author Equipo SGH
 */
public class PanelReportes extends JPanel implements Recargable {

    private final ServicioReportes servicio = new ServicioReportes();
    private final JLabel valorFacturado = valorKpi();
    private final JLabel valorCobrado = valorKpi();
    private final JLabel valorPendiente = valorKpi();
    private final JLabel valorOcupacion = valorKpi();
    private final GraficoBarras graficoIngresos = new GraficoBarras();
    private final GraficoBarras graficoEspecialidades = new GraficoBarras();
    private final GraficoBarras graficoFacturas = new GraficoBarras();
    private final GraficoBarras graficoCamas = new GraficoBarras();

    public PanelReportes() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.setPreferredSize(new Dimension(0, 118));
        kpis.add(tarjetaKpi("Facturado este mes", valorFacturado, "Servicios no anulados", Estilo.PRIMARIO));
        kpis.add(tarjetaKpi("Cobrado este mes", valorCobrado, "Pagos registrados", Estilo.EXITO));
        kpis.add(tarjetaKpi("Pendiente de cobro", valorPendiente, "Saldo de facturas pendientes", Estilo.PELIGRO));
        kpis.add(tarjetaKpi("Ocupación de camas", valorOcupacion, "Porcentaje de ocupación", Estilo.AMBAR));

        graficoIngresos.setPrefijo("S/ ");
        graficoIngresos.setColor(Estilo.PRIMARIO);
        graficoEspecialidades.setColor(Estilo.INFO);
        graficoFacturas.setColor(Estilo.EXITO);
        graficoCamas.setColor(Estilo.AMBAR);

        JPanel graficos = new JPanel(new GridLayout(2, 2, 16, 16));
        graficos.setOpaque(false);
        graficos.add(tarjetaGrafico("Ingresos facturados", "Últimos 6 meses", graficoIngresos));
        graficos.add(tarjetaGrafico("Atenciones por especialidad", "Consultas registradas", graficoEspecialidades));
        graficos.add(tarjetaGrafico("Facturas por tipo de servicio", "Comprobantes emitidos", graficoFacturas));
        graficos.add(tarjetaGrafico("Camas por estado", "Distribución actual", graficoCamas));

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(kpis, BorderLayout.NORTH);
        centro.add(graficos, BorderLayout.CENTER);

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        superior.add(Ui.cabecera("Indicadores del hospital",
                "Resumen estadístico generado a partir de las atenciones y la facturación."), BorderLayout.WEST);
        Boton actualizar = new Boton("Actualizar", Boton.Tipo.SECUNDARIO);
        actualizar.addActionListener(e -> recargar());
        superior.add(Ui.filaDerecha(actualizar), BorderLayout.EAST);
        add(superior, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void recargar() {
        valorFacturado.setText(Dinero.formato(servicio.ingresosMes()));
        valorCobrado.setText(Dinero.formato(servicio.cobradoMes()));
        valorPendiente.setText(Dinero.formato(servicio.pendienteCobro()));
        valorOcupacion.setText(String.format("%.0f %%", servicio.ocupacionCamas()));

        graficoIngresos.setDatos(servicio.ingresosUltimosMeses(6));
        graficoEspecialidades.setDatos(aDoubles(servicio.atencionesPorEspecialidad()));
        graficoFacturas.setDatos(aDoubles(servicio.facturasPorTipo()));
        graficoCamas.setDatos(aDoubles(servicio.camasPorEstado()));
    }

    private Map<String, Double> aDoubles(Map<String, Integer> datos) {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entrada : datos.entrySet()) {
            resultado.put(entrada.getKey(), entrada.getValue().doubleValue());
        }
        return resultado;
    }

    private JLabel valorKpi() {
        return Ui.texto("—", new Font(Estilo.FAMILIA, Font.BOLD, 24), Estilo.TEXTO);
    }

    private JPanel tarjetaKpi(String titulo, JLabel valor, String detalle, Color acento) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.setBorder(new javax.swing.border.EmptyBorder(12, 16, 12, 16));
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        JLabel etiqueta = Ui.texto(titulo.toUpperCase(), new Font(Estilo.FAMILIA, Font.BOLD, 10), Estilo.TEXTO_SUAVE);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        valor.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pie = Ui.texto(detalle, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(etiqueta);
        contenido.add(Box.createVerticalStrut(6));
        contenido.add(valor);
        contenido.add(Box.createVerticalGlue());
        contenido.add(pie);
        tarjeta.add(contenido, BorderLayout.CENTER);
        JPanel barra = new JPanel();
        barra.setBackground(acento);
        barra.setPreferredSize(new Dimension(0, 3));
        tarjeta.add(barra, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel tarjetaGrafico(String titulo, String subtitulo, GraficoBarras grafico) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 6));
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JLabel labelTitulo = Ui.texto(titulo, Estilo.NEGRITA, Estilo.TEXTO);
        labelTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel labelSubtitulo = Ui.etiqueta(subtitulo);
        labelSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(labelTitulo);
        cabecera.add(labelSubtitulo);
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(grafico, BorderLayout.CENTER);
        return tarjeta;
    }
}
