package dao;

import conexion.ConexionBD;
import modelo.ConfiguracionUsuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ConfiguracionDAO {

    private void asegurarTabla(Connection con) {
        String sqlCreate = "CREATE TABLE IF NOT EXISTS configuracion_usuario ("
                + "id_configuracion INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_usuario INT NOT NULL UNIQUE, "
                + "notif_correo TINYINT(1) NOT NULL DEFAULT 1, "
                + "alerta_stock TINYINT(1) NOT NULL DEFAULT 1, "
                + "resumen_movimientos TINYINT(1) NOT NULL DEFAULT 0, "
                + "tema VARCHAR(20) NOT NULL DEFAULT 'Claro', "
                + "idioma VARCHAR(20) NOT NULL DEFAULT 'Español', "
                + "actualizado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")";

        try (Statement st = con.createStatement()) {
            st.execute(sqlCreate);
        } catch (Exception e) {
            System.err.println("Error al verificar/crear tabla configuracion_usuario: " + e.getMessage());
        }
    }

    public ConfiguracionUsuario obtenerPorUsuario(int idUsuario) {
        ConfiguracionUsuario cfg = new ConfiguracionUsuario();
        cfg.setIdUsuario(idUsuario);

        String sqlSelect = "SELECT id_configuracion, id_usuario, notif_correo, alerta_stock, "
                + "resumen_movimientos, tema, idioma FROM configuracion_usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) {
                return cfg;
            }
            asegurarTabla(con);

            try (PreparedStatement ps = con.prepareStatement(sqlSelect)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cfg.setIdConfiguracion(rs.getInt("id_configuracion"));
                        cfg.setIdUsuario(rs.getInt("id_usuario"));
                        cfg.setNotifCorreo(rs.getInt("notif_correo") == 1);
                        cfg.setAlertaStock(rs.getInt("alerta_stock") == 1);
                        cfg.setResumenMovimientos(rs.getInt("resumen_movimientos") == 1);
                        cfg.setTema(rs.getString("tema"));
                        cfg.setIdioma(rs.getString("idioma"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener configuración del usuario: " + e.getMessage());
        }

        return cfg;
    }

    public boolean guardarConfiguracion(ConfiguracionUsuario cfg) {
        String sqlMerge = "INSERT INTO configuracion_usuario "
                + "(id_usuario, notif_correo, alerta_stock, resumen_movimientos, tema, idioma) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "notif_correo = VALUES(notif_correo), "
                + "alerta_stock = VALUES(alerta_stock), "
                + "resumen_movimientos = VALUES(resumen_movimientos), "
                + "tema = VALUES(tema), "
                + "idioma = VALUES(idioma)";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) {
                return false;
            }
            asegurarTabla(con);

            try (PreparedStatement ps = con.prepareStatement(sqlMerge)) {
                ps.setInt(1, cfg.getIdUsuario());
                ps.setInt(2, cfg.isNotifCorreo() ? 1 : 0);
                ps.setInt(3, cfg.isAlertaStock() ? 1 : 0);
                ps.setInt(4, cfg.isResumenMovimientos() ? 1 : 0);
                ps.setString(5, cfg.getTema());
                ps.setString(6, cfg.getIdioma());
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.err.println("Error al guardar configuración del usuario: " + e.getMessage());
        }

        return false;
    }

    public String obtenerNombreBaseDatos() {
        String sql = "SELECT DATABASE()";
        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) {
                return "MySQL";
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String db = rs.getString(1);
                    if (db != null && !db.isBlank()) {
                        return "MySQL (" + db + ")";
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al consultar nombre de base de datos: " + e.getMessage());
        }
        return "MySQL";
    }
}