package com.hospital.sgh.dao;

import com.hospital.sgh.modelo.Rol;
import com.hospital.sgh.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de usuarios del sistema.
 *
 * @author Equipo SGH
 */
public class UsuarioDAO {

    public Usuario buscar(String nombreUsuario) {
        String sql = "SELECT * FROM usuario WHERE lower(usuario) = lower(?)";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario == null ? "" : nombreUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public Usuario obtener(int id) {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public List<Usuario> listar() {
        String sql = "SELECT * FROM usuario ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
        return usuarios;
    }

    public void insertar(Usuario usuario) {
        String sql = "INSERT INTO usuario (usuario, clave_hash, nombre, rol, activo, creado_en)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getUsuario());
            ps.setString(2, usuario.getClaveHash());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getRol().name());
            ps.setInt(5, usuario.isActivo() ? 1 : 0);
            ps.setString(6, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    usuario.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void actualizar(Usuario usuario) {
        String sql = "UPDATE usuario SET usuario = ?, clave_hash = ?, nombre = ?, rol = ?, activo = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsuario());
            ps.setString(2, usuario.getClaveHash());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getRol().name());
            ps.setInt(5, usuario.isActivo() ? 1 : 0);
            ps.setInt(6, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public boolean existe(String nombreUsuario, int excluirId) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE lower(usuario) = lower(?) AND id <> ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario == null ? "" : nombreUsuario.trim());
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM usuario WHERE activo = 1";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw Sql.error(ex);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setUsuario(rs.getString("usuario"));
        usuario.setClaveHash(rs.getString("clave_hash"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setRol(Rol.desde(rs.getString("rol")));
        usuario.setActivo(rs.getInt("activo") == 1);
        usuario.setCreadoEn(Sql.fechaHora(rs, "creado_en"));
        return usuario;
    }
}
