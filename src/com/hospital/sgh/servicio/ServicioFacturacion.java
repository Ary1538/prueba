package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.FacturacionDAO;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Pago;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Reglas de negocio de facturación y cobranza.
 *
 * @author Equipo SGH
 */
public class ServicioFacturacion {

    private final FacturacionDAO facturacionDAO = new FacturacionDAO();

    public List<Factura> listar(int limite) {
        return facturacionDAO.listar(limite);
    }

    public List<Factura> listarPorPaciente(int pacienteId) {
        return facturacionDAO.listarPorPaciente(pacienteId);
    }

    public List<Factura> listarPendientes() {
        return facturacionDAO.listarPendientes();
    }

    public Factura obtener(int id) {
        return facturacionDAO.obtener(id);
    }

    public List<Pago> pagos(int facturaId) {
        return facturacionDAO.listarPagos(facturaId);
    }

    public void pagar(Factura factura, String monto, String metodo, String referencia) {
        if (factura == null) {
            throw new ReglaNegocioException("Debe seleccionar una factura.");
        }
        if (factura.getEstado() == EstadoFactura.PAGADA) {
            throw new ReglaNegocioException("La factura ya se encuentra pagada.");
        }
        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new ReglaNegocioException("No se puede pagar una factura anulada.");
        }
        Validacion.requerido(metodo, "Método de pago");
        BigDecimal importe = com.hospital.sgh.util.Dinero.parsear(monto);
        if (importe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El monto del pago debe ser mayor que cero.");
        }
        if (importe.compareTo(factura.getSaldo()) > 0) {
            throw new ReglaNegocioException("El monto excede el saldo pendiente ("
                    + com.hospital.sgh.util.Dinero.formato(factura.getSaldo()) + ").");
        }
        facturacionDAO.registrarPago(factura.getId(), importe, metodo, referencia);
    }

    public void anular(Factura factura) {
        if (factura == null) {
            throw new ReglaNegocioException("Debe seleccionar una factura.");
        }
        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new ReglaNegocioException("La factura ya está anulada.");
        }
        if (factura.getPagado() != null && factura.getPagado().compareTo(BigDecimal.ZERO) > 0) {
            throw new ReglaNegocioException("No se puede anular una factura con pagos registrados.");
        }
        facturacionDAO.anular(factura.getId());
        factura.setEstado(EstadoFactura.ANULADA);
    }

    public BigDecimal totalFacturadoMes() {
        return facturacionDAO.totalFacturado(
                LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public BigDecimal totalCobradoMes() {
        return facturacionDAO.totalCobrado(
                LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public BigDecimal totalPendiente() {
        return facturacionDAO.totalPendiente();
    }

    public Map<String, Integer> contarPorTipo() {
        return facturacionDAO.contarPorTipo();
    }
}
