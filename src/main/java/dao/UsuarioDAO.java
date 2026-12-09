package dao;

import conexion.ConexionBD;
import modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String correo, String clave) {

        String sql = "SELECT id_usuario, nombre, rol, contrasena FROM usuario WHERE nombre = ?";

        System.out.println("[DEBUG] Autenticando usuario: [" + correo + "]");

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            if (conexion == null) {
                System.err.println("[DEBUG] No hay conexión con MySQL.");
                return null;
            }

            try (var meta = conexion.prepareStatement("SELECT DATABASE(), @@hostname, @@port").executeQuery()) {
                if (meta.next()) {
                    System.out.println("[DEBUG] BD activa: " + meta.getString(1)
                            + " | Host: " + meta.getString(2)
                            + " | Puerto: " + meta.getString(3));
                }
            }

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, correo);

                try (ResultSet resultado = consulta.executeQuery()) {

                    if (!resultado.next()) {
                        System.out.println("[DEBUG] No se encontró ningún usuario con nombre: [" + correo + "]");
                        return null;
                    }

                    String claveGuardada = resultado.getString("contrasena");
                    String claveLimpia = clave != null ? clave.trim() : null;
                    String guardadaLimpia = claveGuardada != null ? claveGuardada.trim() : null;

                    System.out.println("[DEBUG] Clave recibida: [" + clave + "] | Clave en BD: [" + claveGuardada + "]");

                    if (guardadaLimpia != null && guardadaLimpia.equals(claveLimpia)) {

                        String rolBD = resultado.getString("rol");
                        String rolFinal = (rolBD != null && !rolBD.trim().isEmpty()) ? rolBD.trim() : "Administrador";

                        Usuario usuario = new Usuario();
                        usuario.setIdUsuario(resultado.getInt("id_usuario"));
                        usuario.setNombre(resultado.getString("nombre"));
                        usuario.setCorreo(resultado.getString("nombre"));
                        usuario.setNombreRol(rolFinal);
                        usuario.setEstado(1);

                        System.out.println("[DEBUG] Autenticación exitosa para: " + usuario.getNombre());
                        return usuario;
                    } else {
                        System.out.println("[DEBUG] La clave en BD no coincide con la ingresada.");
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id_usuario, nombre, rol FROM usuario ORDER BY id_usuario ASC";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setNombreRol(rs.getString("rol"));
                u.setEstado(1);
                lista.add(u);
            }
        } catch (Exception e) {
            System.err.println("Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public Usuario buscarPorId(int idUsuario) {
        String sql = "SELECT id_usuario, nombre, rol FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setNombreRol(rs.getString("rol"));
                    u.setEstado(1);
                    return u;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al buscar usuario por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean existeNombre(String nombre, Integer excluirId) {
        String sql = (excluirId == null)
                ? "SELECT COUNT(*) FROM usuario WHERE LOWER(TRIM(nombre)) = LOWER(TRIM(?))"
                : "SELECT COUNT(*) FROM usuario WHERE LOWER(TRIM(nombre)) = LOWER(TRIM(?)) AND id_usuario <> ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            if (excluirId != null) {
                ps.setInt(2, excluirId.intValue());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al validar nombre de usuario: " + e.getMessage());
        }
        return false;
    }

    public boolean crearUsuario(String nombre, String rol, String contrasena) {
        String sql = "INSERT INTO usuario (nombre, rol, contrasena) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre.trim());
            ps.setString(2, rol.trim());
            ps.setString(3, contrasena);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error al crear usuario: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizarUsuario(int idUsuario, String nombre, String rol, String nuevaContrasena) {
        boolean cambiarClave = (nuevaContrasena != null && !nuevaContrasena.trim().isEmpty());
        String sql = cambiarClave
                ? "UPDATE usuario SET nombre = ?, rol = ?, contrasena = ? WHERE id_usuario = ?"
                : "UPDATE usuario SET nombre = ?, rol = ? WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre.trim());
            ps.setString(2, rol.trim());
            if (cambiarClave) {
                ps.setString(3, nuevaContrasena);
                ps.setInt(4, idUsuario);
            } else {
                ps.setInt(3, idUsuario);
            }
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminarUsuario(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizarPerfil(int idUsuario, String nuevoNombre, String claveActual, String nuevaClave) {
        boolean quiereCambiarClave = (nuevaClave != null && !nuevaClave.trim().isEmpty());

        try (Connection con = ConexionBD.obtenerConexion()) {

            if (quiereCambiarClave) {
                String sqlCheck = "SELECT contrasena FROM usuario WHERE id_usuario = ?";
                try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                    psCheck.setInt(1, idUsuario);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            return false;
                        }
                        String guardada = rs.getString("contrasena");
                        String actualLimpia = claveActual != null ? claveActual.trim() : "";
                        String guardadaLimpia = guardada != null ? guardada.trim() : "";
                        if (!guardadaLimpia.equals(actualLimpia)) {
                            return false;
                        }
                    }
                }

                String sqlUpd = "UPDATE usuario SET nombre = ?, contrasena = ? WHERE id_usuario = ?";
                try (PreparedStatement psUpd = con.prepareStatement(sqlUpd)) {
                    psUpd.setString(1, nuevoNombre.trim());
                    psUpd.setString(2, nuevaClave);
                    psUpd.setInt(3, idUsuario);
                    return psUpd.executeUpdate() > 0;
                }
            } else {
                String sqlUpd = "UPDATE usuario SET nombre = ? WHERE id_usuario = ?";
                try (PreparedStatement psUpd = con.prepareStatement(sqlUpd)) {
                    psUpd.setString(1, nuevoNombre.trim());
                    psUpd.setInt(2, idUsuario);
                    return psUpd.executeUpdate() > 0;
                }
            }

        } catch (Exception e) {
            System.err.println("Error al actualizar perfil: " + e.getMessage());
        }
        return false;
    }
}