package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.CamaDAO;
import com.hospital.sgh.dao.CitaDAO;
import com.hospital.sgh.dao.ConsultaDAO;
import com.hospital.sgh.dao.FacturacionDAO;
import com.hospital.sgh.dao.HospitalizacionDAO;
import com.hospital.sgh.dao.MedicamentoDAO;
import com.hospital.sgh.dao.PacienteDAO;
import com.hospital.sgh.util.Dinero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Indicadores y series de datos usados en el panel de control y en los
 * reportes.
 *
 * @author Equipo SGH
 */
public class ServicioReportes {

    private static final String[] MESES = {
        "Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Set", "Oct", "Nov", "Dic"
    };

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final CitaDAO citaDAO = new CitaDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final HospitalizacionDAO hospitalizacionDAO = new HospitalizacionDAO();
    private final FacturacionDAO facturacionDAO = new FacturacionDAO();
    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();
    private final CamaDAO camaDAO = new CamaDAO();

    public int pacientesTotal() {
        return pacienteDAO.contar();
    }

    public int citasHoy() {
        return citaDAO.contarPorFecha(LocalDate.now());
    }

    public int atencionesTotal() {
        return consultaDAO.contar();
    }

    public int pacientesInternados() {
        return hospitalizacionDAO.contarActivas();
    }

    public int camasTotales() {
        return camaDAO.contarTotal();
    }

    public int medicamentosStockBajo() {
        return medicamentoDAO.listarStockBajo().size();
    }

    public BigDecimal ingresosMes() {
        return facturacionDAO.totalFacturado(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public BigDecimal cobradoMes() {
        return facturacionDAO.totalCobrado(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public BigDecimal pendienteCobro() {
        return facturacionDAO.totalPendiente();
    }

    public int medicamentosTotal() {
        return medicamentoDAO.contar();
    }

    public BigDecimal valorInventario() {
        return medicamentoDAO.valorInventario();
    }

    /**
     * Ingresos de los últimos N meses con etiquetas cortas en español,
     * incluyendo los meses sin facturación.
     */
    public Map<String, Double> ingresosUltimosMeses(int meses) {
        Map<String, BigDecimal> crudo = facturacionDAO.ingresosPorMes(meses);
        Map<String, Double> datos = new LinkedHashMap<>();
        YearMonth actual = YearMonth.now();
        for (int i = meses - 1; i >= 0; i--) {
            YearMonth mes = actual.minusMonths(i);
            String clave = mes.toString();
            String etiqueta = MESES[mes.getMonthValue() - 1] + " " + String.format("%02d", mes.getYear() % 100);
            BigDecimal valor = crudo.get(clave);
            datos.put(etiqueta, valor == null ? 0.0 : valor.doubleValue());
        }
        return datos;
    }

    public Map<String, Integer> citasPorEstadoEsteMes() {
        LocalDate hoy = LocalDate.now();
        return citaDAO.contarPorEstado(hoy.withDayOfMonth(1), hoy.withDayOfMonth(hoy.lengthOfMonth()));
    }

    public Map<String, Integer> atencionesPorEspecialidad() {
        Map<String, Integer> datos = new LinkedHashMap<>();
        for (String[] fila : consultaDAO.contarPorEspecialidad()) {
            datos.put(fila[0], Integer.valueOf(fila[1]));
        }
        return datos;
    }

    public Map<String, Integer> facturasPorTipo() {
        return facturacionDAO.contarPorTipo();
    }

    public Map<String, Integer> camasPorEstado() {
        Map<String, Integer> datos = new LinkedHashMap<>();
        datos.put("Disponibles", camaDAO.contarPorEstado(com.hospital.sgh.modelo.EstadoCama.DISPONIBLE));
        datos.put("Ocupadas", camaDAO.contarPorEstado(com.hospital.sgh.modelo.EstadoCama.OCUPADA));
        datos.put("Mantenimiento", camaDAO.contarPorEstado(com.hospital.sgh.modelo.EstadoCama.MANTENIMIENTO));
        return datos;
    }

    /** Porcentaje de ocupación de camas. */
    public double ocupacionCamas() {
        int total = camasTotales();
        if (total == 0) {
            return 0;
        }
        return camaDAO.contarPorEstado(com.hospital.sgh.modelo.EstadoCama.OCUPADA) * 100.0 / total;
    }

    public List<String[]> atencionesPorEspecialidadCrudo() {
        return consultaDAO.contarPorEspecialidad();
    }

    public String formatoMoneda(BigDecimal valor) {
        return Dinero.formato(valor);
    }

    public LocalDate hoy() {
        return LocalDate.now();
    }
}
