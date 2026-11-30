package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.CamaDAO;
import com.hospital.sgh.dao.FacturacionDAO;
import com.hospital.sgh.dao.HospitalizacionDAO;
import com.hospital.sgh.modelo.Cama;
import com.hospital.sgh.modelo.DetalleFactura;
import com.hospital.sgh.modelo.EstadoCama;
import com.hospital.sgh.modelo.EstadoFactura;
import com.hospital.sgh.modelo.Factura;
import com.hospital.sgh.modelo.Hospitalizacion;
import com.hospital.sgh.modelo.TipoFactura;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de negocio de hospitalización: ingreso, alta y facturación de la
 * estancia.
 *
 * @author Equipo SGH
 */
public class ServicioHospitalizacion {

    private final HospitalizacionDAO hospitalizacionDAO = new HospitalizacionDAO();
    private final CamaDAO camaDAO = new CamaDAO();
    private final FacturacionDAO facturacionDAO = new FacturacionDAO();

    public List<Hospitalizacion> listarActivas() {
        return hospitalizacionDAO.listarActivas();
    }

    public List<Hospitalizacion> listarTodas(int limite) {
        return hospitalizacionDAO.listarTodas(limite);
    }

    public List<Cama> listarCamas() {
        return camaDAO.listar();
    }

    public List<Cama> camasDisponibles() {
        return camaDAO.listarDisponibles();
    }

    public int camasOcupadas() {
        return camaDAO.contarPorEstado(EstadoCama.OCUPADA);
    }

    public int camasTotal() {
        return camaDAO.contarTotal();
    }

    public int pacientesInternados() {
        return hospitalizacionDAO.contarActivas();
    }

    /**
     * Registra el ingreso de un paciente y ocupa la cama seleccionada.
     */
    public Hospitalizacion ingresar(int pacienteId, int camaId, int medicoId, String motivo) {
        if (pacienteId <= 0) {
            throw new ReglaNegocioException("Debe seleccionar un paciente.");
        }
        if (medicoId <= 0) {
            throw new ReglaNegocioException("Debe seleccionar el médico responsable.");
        }
        Validacion.requerido(motivo, "Motivo de hospitalización");
        if (hospitalizacionDAO.tieneActiva(pacienteId)) {
            throw new ReglaNegocioException("El paciente ya cuenta con una hospitalización activa.");
        }
        Cama cama = camaDAO.obtener(camaId);
        if (cama == null) {
            throw new ReglaNegocioException("La cama seleccionada no existe.");
        }
        if (cama.getEstado() != EstadoCama.DISPONIBLE) {
            throw new ReglaNegocioException("La cama " + cama.getNumero() + " no está disponible.");
        }
        Hospitalizacion hospitalizacion = new Hospitalizacion();
        hospitalizacion.setPacienteId(pacienteId);
        hospitalizacion.setCamaId(camaId);
        hospitalizacion.setMedicoId(medicoId);
        hospitalizacion.setFechaIngreso(LocalDate.now());
        hospitalizacion.setMotivo(motivo.trim());
        hospitalizacion.setEstado(com.hospital.sgh.modelo.EstadoHospitalizacion.ACTIVA);
        hospitalizacion.setCostoDia(cama.getCostoDia());
        hospitalizacionDAO.insertar(hospitalizacion);
        camaDAO.cambiarEstado(camaId, EstadoCama.OCUPADA);
        hospitalizacion.setCamaNumero(cama.getNumero());
        return hospitalizacion;
    }

    /**
     * Da de alta al paciente, libera la cama y emite la factura por los días
     * de estancia.
     *
     * @return factura de hospitalización generada
     */
    public Factura darAlta(int hospitalizacionId) {
        Hospitalizacion hospitalizacion = hospitalizacionDAO.obtener(hospitalizacionId);
        if (hospitalizacion == null) {
            throw new ReglaNegocioException("La hospitalización indicada no existe.");
        }
        if (!"ACTIVA".equals(hospitalizacion.getEstado().name())) {
            throw new ReglaNegocioException("La hospitalización ya fue cerrada.");
        }
        hospitalizacionDAO.darAlta(hospitalizacionId, LocalDate.now());
        camaDAO.cambiarEstado(hospitalizacion.getCamaId(), EstadoCama.DISPONIBLE);

        long dias = hospitalizacion.getDias();
        BigDecimal costoDia = hospitalizacion.getCostoDia() == null ? BigDecimal.ZERO : hospitalizacion.getCostoDia();
        BigDecimal subtotal = costoDia.multiply(BigDecimal.valueOf(dias));

        Factura factura = new Factura();
        factura.setPacienteId(hospitalizacion.getPacienteId());
        factura.setFecha(LocalDate.now());
        factura.setTipo(TipoFactura.HOSPITALIZACION);
        factura.setEstado(EstadoFactura.PENDIENTE);
        factura.setSubtotal(subtotal);
        factura.setIgv(Dinero.igv(subtotal));
        factura.setTotal(Dinero.total(subtotal));
        factura.getDetalles().add(new DetalleFactura(
                "Hospitalización " + dias + " día(s) - Cama " + hospitalizacion.getCamaNumero(),
                (int) dias, costoDia));
        facturacionDAO.insertar(factura);
        return factura;
    }
}
