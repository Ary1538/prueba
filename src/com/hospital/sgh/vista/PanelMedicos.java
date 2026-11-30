package com.hospital.sgh.vista;

import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.servicio.ServicioAdministracion;
import com.hospital.sgh.servicio.Sesion;
import com.hospital.sgh.util.Boton;
import com.hospital.sgh.util.Dinero;
import com.hospital.sgh.util.Estilo;
import com.hospital.sgh.util.ExportadorCSV;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Ui;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Administración del staff médico y del catálogo de especialidades.
 *
 * @author Equipo SGH
 */
public class PanelMedicos extends JPanel implements Recargable {

    private final ServicioAdministracion servicio = new ServicioAdministracion();

    private final JTable tablaMedicos = Ui.tablaNueva("Documento", "Médico", "Especialidad", "Colegiatura",
            "Teléfono", "Correo", "Estado");
    private final DefaultTableModel modeloMedicos = (DefaultTableModel) tablaMedicos.getModel();
    private final List<Medico> todosMedicos = new ArrayList<>();
    private final List<Medico> visiblesMedicos = new ArrayList<>();
    private final JTextField txtBuscar = Ui.campo(18);

    private final JTable tablaEspecialidades = Ui.tablaNueva("Especialidad", "Descripción", "Costo consulta");
    private final DefaultTableModel modeloEspecialidades = (DefaultTableModel) tablaEspecialidades.getModel();
    private final List<Especialidad> especialidades = new ArrayList<>();
    private final Boton btnEditarMedico = new Boton("Editar", Boton.Tipo.SECUNDARIO);
    private final Boton btnEliminarMedico = new Boton("Eliminar", Boton.Tipo.PELIGRO);
    private final Boton btnEditarEspecialidad = new Boton("Editar", Boton.Tipo.SECUNDARIO);
    private final Boton btnEliminarEspecialidad = new Boton("Eliminar", Boton.Tipo.PELIGRO);

    public PanelMedicos() {
        setOpaque(false);
        setLayout(new BorderLayout());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab("Médicos", construirTabMedicos());
        pestanas.addTab("Especialidades", construirTabEspecialidades());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel construirTabMedicos() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        boolean admin = Sesion.esAdministrador();
        Boton btnNuevo = new Boton("Nuevo médico", Boton.Tipo.PRIMARIO);
        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        btnNuevo.setEnabled(admin);
        btnEditarMedico.setEnabled(false);
        btnEliminarMedico.setEnabled(false);

        JPanel filtros = Ui.fila(Ui.etiqueta("Buscar:"), txtBuscar);
        panel.add(Ui.tarjetaBarra(filtros, btnExportar, btnEliminarMedico, btnEditarMedico, btnNuevo),
                BorderLayout.NORTH);

        Ui.anchos(tablaMedicos, 95, 200, 145, 95, 100, 180, 70);
        Ui.columnaEstado(tablaMedicos, 6);
        panel.add(Ui.tarjetaTabla(tablaMedicos), BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> {
            new DialogoMedico(SwingUtilities.getWindowAncestor(this), null,
                    servicio.listarEspecialidades()).mostrar();
            recargar();
        });
        btnEditarMedico.addActionListener(e -> editarMedico());
        btnEliminarMedico.addActionListener(e -> eliminarMedico());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tablaMedicos, "medicos"));
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarMedicos();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarMedicos();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarMedicos();
            }
        });
        tablaMedicos.getSelectionModel().addListSelectionListener(e -> {
            boolean hay = medicoSeleccionado() != null;
            btnEditarMedico.setEnabled(admin && hay);
            btnEliminarMedico.setEnabled(admin && hay);
        });
        return panel;
    }

    private JPanel construirTabEspecialidades() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        boolean admin = Sesion.esAdministrador();
        Boton btnNueva = new Boton("Nueva especialidad", Boton.Tipo.PRIMARIO);
        Boton btnExportar = new Boton("Exportar", Boton.Tipo.PLANO);
        btnNueva.setEnabled(admin);
        btnEditarEspecialidad.setEnabled(false);
        btnEliminarEspecialidad.setEnabled(false);

        JPanel filtros = Ui.fila(Ui.etiqueta("Catálogo de especialidades del hospital"));
        panel.add(Ui.tarjetaBarra(filtros, btnExportar, btnEliminarEspecialidad, btnEditarEspecialidad, btnNueva),
                BorderLayout.NORTH);

        Ui.anchos(tablaEspecialidades, 220, 420, 130);
        Ui.columnaMoneda(tablaEspecialidades, 2);
        panel.add(Ui.tarjetaTabla(tablaEspecialidades), BorderLayout.CENTER);

        btnNueva.addActionListener(e -> {
            new DialogoEspecialidad(SwingUtilities.getWindowAncestor(this), null).mostrar();
            recargar();
        });
        btnEditarEspecialidad.addActionListener(e -> editarEspecialidad());
        btnEliminarEspecialidad.addActionListener(e -> eliminarEspecialidad());
        btnExportar.addActionListener(e -> ExportadorCSV.exportar(this, tablaEspecialidades, "especialidades"));
        tablaEspecialidades.getSelectionModel().addListSelectionListener(e -> {
            boolean hay = especialidadSeleccionada() != null;
            btnEditarEspecialidad.setEnabled(admin && hay);
            btnEliminarEspecialidad.setEnabled(admin && hay);
        });
        return panel;
    }

    @Override
    public void recargar() {
        todosMedicos.clear();
        todosMedicos.addAll(servicio.listarMedicos());
        filtrarMedicos();

        especialidades.clear();
        especialidades.addAll(servicio.listarEspecialidades());
        modeloEspecialidades.setRowCount(0);
        for (Especialidad especialidad : especialidades) {
            modeloEspecialidades.addRow(new Object[]{
                especialidad.getNombre(),
                especialidad.getDescripcion(),
                especialidad.getCostoConsulta()
            });
        }
    }

    private void filtrarMedicos() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        visiblesMedicos.clear();
        for (Medico medico : todosMedicos) {
            String texto = (medico.getNombres() + " " + medico.getApellidos() + " " + medico.getDocumento()
                    + " " + medico.getEspecialidad()).toLowerCase();
            if (filtro.isEmpty() || texto.contains(filtro)) {
                visiblesMedicos.add(medico);
            }
        }
        modeloMedicos.setRowCount(0);
        for (Medico medico : visiblesMedicos) {
            modeloMedicos.addRow(new Object[]{
                medico.getDocumento(),
                medico.getNombreCompleto(),
                medico.getEspecialidad(),
                medico.getColegiatura(),
                medico.getTelefono(),
                medico.getEmail(),
                medico.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private Medico medicoSeleccionado() {
        int fila = tablaMedicos.getSelectedRow();
        return fila >= 0 && fila < visiblesMedicos.size() ? visiblesMedicos.get(fila) : null;
    }

    private Especialidad especialidadSeleccionada() {
        int fila = tablaEspecialidades.getSelectedRow();
        return fila >= 0 && fila < especialidades.size() ? especialidades.get(fila) : null;
    }

    private void editarMedico() {
        Medico medico = medicoSeleccionado();
        if (medico == null) {
            return;
        }
        new DialogoMedico(SwingUtilities.getWindowAncestor(this), medico,
                servicio.listarEspecialidades()).mostrar();
        recargar();
    }

    private void eliminarMedico() {
        Medico medico = medicoSeleccionado();
        if (medico == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar al médico " + medico.getNombreCompleto() + "?")) {
            return;
        }
        try {
            servicio.eliminarMedico(medico.getId());
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void editarEspecialidad() {
        Especialidad especialidad = especialidadSeleccionada();
        if (especialidad == null) {
            return;
        }
        new DialogoEspecialidad(SwingUtilities.getWindowAncestor(this), especialidad).mostrar();
        recargar();
    }

    private void eliminarEspecialidad() {
        Especialidad especialidad = especialidadSeleccionada();
        if (especialidad == null) {
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar la especialidad " + especialidad.getNombre() + "?")) {
            return;
        }
        try {
            servicio.eliminarEspecialidad(especialidad.getId());
            recargar();
        } catch (ReglaNegocioException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    /** Costo formateado, usado en los tooltips de las tablas. */
    private String costo(Especialidad especialidad) {
        return Dinero.formato(especialidad.getCostoConsulta());
    }
}
