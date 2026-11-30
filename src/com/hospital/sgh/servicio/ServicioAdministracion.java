package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.EspecialidadDAO;
import com.hospital.sgh.dao.MedicoDAO;
import com.hospital.sgh.dao.UsuarioDAO;
import com.hospital.sgh.modelo.Especialidad;
import com.hospital.sgh.modelo.Medico;
import com.hospital.sgh.modelo.Rol;
import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.util.Hash;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.math.BigDecimal;
import java.util.List;

/**
 * Reglas de negocio del staff médico, las especialidades y los usuarios.
 *
 * @author Equipo SGH
 */
public class ServicioAdministracion {

    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /* ------------------------------------------------------------------ */
    /*  Médicos                                                            */
    /* ------------------------------------------------------------------ */
    public List<Medico> listarMedicos() {
        return medicoDAO.listar();
    }

    public List<Medico> listarMedicosActivos() {
        return medicoDAO.listarActivos();
    }

    public List<Medico> buscarMedicos(String filtro) {
        return medicoDAO.buscar(filtro);
    }

    public Medico obtenerMedico(int id) {
        return medicoDAO.obtener(id);
    }

    public Medico guardarMedico(Medico medico) {
        Validacion.requerido(medico.getNombres(), "Nombres");
        Validacion.requerido(medico.getApellidos(), "Apellidos");
        Validacion.documento(medico.getDocumento());
        Validacion.requerido(medico.getColegiatura(), "Colegiatura");
        if (medico.getEspecialidadId() <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una especialidad.");
        }
        Validacion.telefono(medico.getTelefono());
        Validacion.email(medico.getEmail());
        if (medicoDAO.existeDocumento(medico.getDocumento(), medico.getId())) {
            throw new ReglaNegocioException("Ya existe un médico con el documento " + medico.getDocumento() + ".");
        }
        if (medico.getId() == 0) {
            medicoDAO.insertar(medico);
        } else {
            medicoDAO.actualizar(medico);
        }
        return medico;
    }

    public void eliminarMedico(int id) {
        medicoDAO.eliminar(id);
    }

    /* ------------------------------------------------------------------ */
    /*  Especialidades                                                     */
    /* ------------------------------------------------------------------ */
    public List<Especialidad> listarEspecialidades() {
        return especialidadDAO.listar();
    }

    public Especialidad obtenerEspecialidad(int id) {
        return especialidadDAO.obtener(id);
    }

    public Especialidad guardarEspecialidad(Especialidad especialidad) {
        Validacion.requerido(especialidad.getNombre(), "Nombre de la especialidad");
        if (especialidad.getCostoConsulta() == null
                || especialidad.getCostoConsulta().compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El costo de consulta no puede ser negativo.");
        }
        if (especialidadDAO.existeNombre(especialidad.getNombre(), especialidad.getId())) {
            throw new ReglaNegocioException("Ya existe una especialidad con ese nombre.");
        }
        if (especialidad.getId() == 0) {
            especialidadDAO.insertar(especialidad);
        } else {
            especialidadDAO.actualizar(especialidad);
        }
        return especialidad;
    }

    public void eliminarEspecialidad(int id) {
        especialidadDAO.eliminar(id);
    }

    /* ------------------------------------------------------------------ */
    /*  Usuarios                                                           */
    /* ------------------------------------------------------------------ */
    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listar();
    }

    /**
     * Crea o actualiza un usuario. Si la contraseña viene vacía en una
     * edición se conserva la anterior.
     */
    public Usuario guardarUsuario(Usuario usuario, String clave) {
        Validacion.requerido(usuario.getUsuario(), "Nombre de usuario");
        if (!usuario.getUsuario().trim().matches("[a-zA-Z0-9._-]{4,20}")) {
            throw new ReglaNegocioException("El usuario debe tener entre 4 y 20 caracteres"
                    + " (letras, números, punto, guion o guion bajo).");
        }
        Validacion.requerido(usuario.getNombre(), "Nombre completo");
        if (usuarioDAO.existe(usuario.getUsuario(), usuario.getId())) {
            throw new ReglaNegocioException("El nombre de usuario ya está en uso.");
        }
        String claveLimpia = Validacion.texto(clave);
        if (usuario.getId() == 0) {
            if (claveLimpia.length() < 6) {
                throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres.");
            }
            usuario.setClaveHash(Hash.crear(claveLimpia));
            usuarioDAO.insertar(usuario);
        } else {
            Usuario existente = usuarioDAO.obtener(usuario.getId());
            if (existente == null) {
                throw new ReglaNegocioException("El usuario que intenta modificar no existe.");
            }
            if (claveLimpia.isEmpty()) {
                usuario.setClaveHash(existente.getClaveHash());
            } else {
                if (claveLimpia.length() < 6) {
                    throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres.");
                }
                usuario.setClaveHash(Hash.crear(claveLimpia));
            }
            if (Sesion.getUsuario() != null && Sesion.getUsuario().getId() == usuario.getId()) {
                Sesion.getUsuario().setNombre(usuario.getNombre());
                Sesion.getUsuario().setRol(usuario.getRol());
            }
            usuarioDAO.actualizar(usuario);
        }
        return usuario;
    }

    public void eliminarUsuario(int id) {
        if (Sesion.getUsuario() != null && Sesion.getUsuario().getId() == id) {
            throw new ReglaNegocioException("No puede eliminar el usuario con el que inició sesión.");
        }
        Usuario usuario = usuarioDAO.obtener(id);
        if (usuario == null) {
            return;
        }
        if (usuario.getRol() == Rol.ADMINISTRADOR) {
            long administradores = usuarioDAO.listar().stream()
                    .filter(u -> u.getRol() == Rol.ADMINISTRADOR && u.isActivo())
                    .count();
            if (administradores <= 1) {
                throw new ReglaNegocioException("Debe existir al menos un usuario administrador activo.");
            }
        }
        usuarioDAO.eliminar(id);
    }
}
