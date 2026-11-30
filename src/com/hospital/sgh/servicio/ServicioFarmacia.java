package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.FacturacionDAO;
import com.hospital.sgh.dao.MedicamentoDAO;
import com.hospital.sgh.modelo.DetalleFactura;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Medicamento;
import com.hospital.sgh.modelo.TipoFactura;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reglas de negocio del almacén de farmacia y sus ventas.
 *
 * @author Equipo SGH
 */
public class ServicioFarmacia {

    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();
    private final FacturacionDAO facturacionDAO = new FacturacionDAO();

    public List<Medicamento> listar() {
        return medicamentoDAO.listar();
    }

    public List<Medicamento> buscar(String filtro) {
        return medicamentoDAO.buscar(filtro);
    }

    public List<Medicamento> listarStockBajo() {
        return medicamentoDAO.listarStockBajo();
    }

    public List<Medicamento> listarPorVencer(int dias) {
        return medicamentoDAO.listarPorVencer(dias);
    }

    public BigDecimal valorInventario() {
        return medicamentoDAO.valorInventario();
    }

    public int contar() {
        return medicamentoDAO.contar();
    }

    public Medicamento guardar(Medicamento medicamento) {
        Validacion.requerido(medicamento.getCodigo(), "Código");
        Validacion.requerido(medicamento.getNombre(), "Nombre");
        if (medicamento.getPrecio() == null || medicamento.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El precio no puede ser negativo.");
        }
        if (medicamento.getStock() < 0 || medicamento.getStockMinimo() < 0) {
            throw new ReglaNegocioException("El stock y el stock mínimo no pueden ser negativos.");
        }
        if (medicamento.getVencimiento() != null && medicamento.getVencimiento().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de vencimiento no puede ser anterior a hoy.");
        }
        Medicamento existente = medicamentoDAO.obtenerPorCodigo(medicamento.getCodigo());
        if (existente != null && existente.getId() != medicamento.getId()) {
            throw new ReglaNegocioException("Ya existe un medicamento con el código " + medicamento.getCodigo() + ".");
        }
        if (medicamento.getId() == 0) {
            medicamentoDAO.insertar(medicamento);
        } else {
            medicamentoDAO.actualizar(medicamento);
        }
        return medicamento;
    }

    public void eliminar(int id) {
        medicamentoDAO.eliminar(id);
    }

    /**
     * Registra una venta de farmacia, descuenta el stock y genera la factura.
     *
     * @param pacienteId paciente que compra
     * @param cantidades medicamento (id) → cantidad
     */
    public Factura vender(int pacienteId, Map<Integer, Integer> cantidades) {
        if (pacienteId <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un paciente para la venta.");
        }
        if (cantidades == null || cantidades.isEmpty()) {
            throw new ReglaNegocioException("Debe agregar al menos un medicamento a la venta.");
        }
        List<DetalleFactura> detalles = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            int cantidad = entrada.getValue() == null ? 0 : entrada.getValue();
            if (cantidad <= 0) {
                continue;
            }
            Medicamento medicamento = medicamentoDAO.obtener(entrada.getKey());
            if (medicamento == null) {
                throw new ReglaNegocioException("Uno de los medicamentos seleccionados ya no existe.");
            }
            if (medicamento.getStock() < cantidad) {
                throw new ReglaNegocioException("Stock insuficiente de " + medicamento.getNombre()
                        + " (disponible: " + medicamento.getStock() + ").");
            }
            detalles.add(new DetalleFactura(medicamento.getNombre() + " — " + medicamento.getPresentacion(),
                    cantidad, medicamento.getPrecio()));
            subtotal = subtotal.add(medicamento.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        }
        if (detalles.isEmpty()) {
            throw new ReglaNegocioException("Debe indicar cantidades mayores que cero.");
        }

        Factura factura = new Factura();
        factura.setPacienteId(pacienteId);
        factura.setFecha(LocalDate.now());
        factura.setTipo(TipoFactura.FARMACIA);
        factura.setEstado(EstadoFactura.PENDIENTE);
        factura.setSubtotal(subtotal);
        factura.setIgv(Dinero.igv(subtotal));
        factura.setTotal(Dinero.total(subtotal));
        factura.setDetalles(detalles);
        facturacionDAO.insertar(factura);

        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            if (entrada.getValue() != null && entrada.getValue() > 0) {
                medicamentoDAO.descontarStock(entrada.getKey(), entrada.getValue());
            }
        }
        return factura;
    }
}
