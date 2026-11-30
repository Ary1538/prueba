package com.hospital.sgh.modelo;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Usuario que puede iniciar sesión en el sistema.
 *
 * @author Equipo SGH
 */
public class Usuario {

    private int id;
    private String usuario;
    private String claveHash;
    private String nombre;
    private Rol rol = Rol.RECEPCION;
    private boolean activo = true;
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Usuario() {
    }

    public Usuario(String usuario, String nombre, Rol rol) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.rol = rol;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public boolean isAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }

    /** Devuelve hasta dos iniciales del nombre para el avatar de la barra superior. */
    public String getIniciales() {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().toUpperCase(Locale.ROOT).split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(partes[0].charAt(0));
        if (partes.length > 1) {
            sb.append(partes[1].charAt(0));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return nombre + " (" + rol.getEtiqueta() + ")";
    }
}
