package com.hospital.sgh.servicio;

import com.hospital.sgh.dao.UsuarioDAO;
import com.hospital.sgh.modelo.Usuario;
import com.hospital.sgh.util.Hash;
import com.hospital.sgh.util.ReglaNegocioException;
import com.hospital.sgh.util.Validacion;
import java.util.List;

/**
 * Servicio de autenticación y gestión de credenciales.
 *
 * @author Equipo SGH
 */
public class ServicioAutenticacion {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Valida las credenciales y deja la sesión iniciada.
     *
     * @return usuario autenticado
     * @throws ReglaNegocioException si las credenciales no son válidas
     */
    public Usuario iniciarSesion(String nombreUsuario, String clave) {
        Validacion.requerido(nombreUsuario, "Usuario");
        Validacion.requerido(clave, "Contraseña");
        Usuario usuario = usuarioDAO.buscar(nombreUsuario);
        if (usuario == null || !Hash.verificar(clave, usuario.getClaveHash())) {
            throw new ReglaNegocioException("Usuario o contraseña incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("El usuario se encuentra inactivo. Contacte al administrador.");
        }
        Sesion.iniciar(usuario);
        return usuario;
    }

    public void cerrarSesion() {
        Sesion.cerrar();
    }

    public void cambiarClave(int usuarioId, String claveActual, String claveNueva) {
        Validacion.requerido(claveActual, "Contraseña actual");
        Validacion.requerido(claveNueva, "Contraseña nueva");
        if (claveNueva.length() < 6) {
            throw new ReglaNegocioException("La nueva contraseña debe tener al menos 6 caracteres.");
        }
        Usuario usuario = usuarioDAO.obtener(usuarioId);
        if (usuario == null) {
            throw new ReglaNegocioException("El usuario no existe.");
        }
        if (!Hash.verificar(claveActual, usuario.getClaveHash())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta.");
        }
        usuario.setClaveHash(Hash.crear(claveNueva));
        usuarioDAO.actualizar(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listar();
    }
}
