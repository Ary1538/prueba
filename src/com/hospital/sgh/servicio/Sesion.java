package com.hospital.sgh.servicio;

import com.hospital.sgh.modelo.Rol;
import com.hospital.sgh.modelo.Usuario;

/**
 * Sesión activa y matriz de permisos por rol.
 *
 * @author Equipo SGH
 */
public final class Sesion {

    public static final String INICIO = "inicio";
    public static final String PACIENTES = "pacientes";
    public static final String CITAS = "citas";
    public static final String ATENCIONES = "atenciones";
    public static final String HOSPITALIZACION = "hospitalizacion";
    public static final String FARMACIA = "farmacia";
    public static final String FACTURACION = "facturacion";
    public static final String MEDICOS = "medicos";
    public static final String USUARIOS = "usuarios";
    public static final String REPORTES = "reportes";

    private static Usuario actual;

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        actual = usuario;
    }

    public static void cerrar() {
        actual = null;
    }

    public static Usuario getUsuario() {
        return actual;
    }

    public static boolean estaActiva() {
        return actual != null;
    }

    public static boolean esAdministrador() {
        return actual != null && actual.getRol() == Rol.ADMINISTRADOR;
    }

    public static boolean esMedico() {
        return actual != null && actual.getRol() == Rol.MEDICO;
    }

    public static boolean esRecepcion() {
        return actual != null && actual.getRol() == Rol.RECEPCION;
    }

    public static boolean esFarmacia() {
        return actual != null && actual.getRol() == Rol.FARMACIA;
    }

    public static boolean puedeVer(String modulo) {
        if (actual == null) {
            return false;
        }
        if (actual.getRol() == Rol.ADMINISTRADOR) {
            return true;
        }
        switch (modulo) {
            case INICIO:
                return true;
            case PACIENTES:
            case CITAS:
                return true;
            case ATENCIONES:
            case HOSPITALIZACION:
                return actual.getRol() == Rol.MEDICO || actual.getRol() == Rol.RECEPCION;
            case FACTURACION:
                return actual.getRol() == Rol.RECEPCION;
            case FARMACIA:
                return actual.getRol() == Rol.FARMACIA;
            case MEDICOS:
                return actual.getRol() == Rol.MEDICO || actual.getRol() == Rol.RECEPCION;
            case REPORTES:
                return actual.getRol() == Rol.MEDICO || actual.getRol() == Rol.RECEPCION;
            case USUARIOS:
                return false;
            default:
                return false;
        }
    }

    public static boolean puedeEditar(String modulo) {
        if (actual == null) {
            return false;
        }
        if (actual.getRol() == Rol.ADMINISTRADOR) {
            return true;
        }
        switch (modulo) {
            case PACIENTES:
            case CITAS:
                return true;
            case ATENCIONES:
                return actual.getRol() == Rol.MEDICO;
            case HOSPITALIZACION:
                return actual.getRol() == Rol.MEDICO || actual.getRol() == Rol.RECEPCION;
            case FACTURACION:
                return actual.getRol() == Rol.RECEPCION;
            case FARMACIA:
                return actual.getRol() == Rol.FARMACIA;
            case INICIO:
            case MEDICOS:
            case USUARIOS:
            case REPORTES:
            default:
                return false;
        }
    }
}
