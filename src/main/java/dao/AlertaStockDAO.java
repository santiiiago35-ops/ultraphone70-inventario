package dao;

import conexion.ConexionBD;
import modelo.AlertaStock;
import modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertaStockDAO {

    public List<AlertaStock> listarAlertasPendientes() {
        List<AlertaStock> lista = new ArrayList<>();
        String sql = "SELECT a.id_alerta, a.id_celular, a.stock_actual, a.stock_minimo, a.estado, a.fecha_generacion, a.observaciones, "
                   + "p.sku, p.marca, p.modelo, p.imei "
                   + "FROM alertas_stock a "
                   + "JOIN producto p ON a.id_celular = p.id_celular "
                   + "WHERE a.estado = 'PENDIENTE' "
                   + "ORDER BY a.fecha_generacion DESC";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AlertaStock alerta = new AlertaStock();
                alerta.setIdAlerta(rs.getInt("id_alerta"));
                alerta.setIdCelular(rs.getInt("id_celular"));
                alerta.setStockActual(rs.getInt("stock_actual"));
                alerta.setStockMinimo(rs.getInt("stock_minimo"));
                alerta.setEstado(rs.getString("estado"));
                alerta.setFechaGeneracion(rs.getString("fecha_generacion"));
                alerta.setObservaciones(rs.getString("observaciones"));
                alerta.setSku(rs.getString("sku"));
                alerta.setMarca(rs.getString("marca"));
                alerta.setModelo(rs.getString("modelo"));
                alerta.setImei(rs.getString("imei"));
                lista.add(alerta);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar alertas pendientes: " + e.getMessage());
        }
        return lista;
    }

    public void verificarYGenerarAlertas() {
        String sqlCheck = "SELECT id_celular, stock_actual, stock_minimo, marca, modelo FROM producto WHERE stock_actual <= stock_minimo";
        String sqlInsert = "INSERT INTO alertas_stock (id_celular, stock_actual, stock_minimo, estado, observaciones) "
                         + "SELECT ?, ?, ?, 'PENDIENTE', ? "
                         + "FROM DUAL WHERE NOT EXISTS ("
                         + "    SELECT 1 FROM alertas_stock WHERE id_celular = ? AND estado = 'PENDIENTE'"
                         + ")";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement psCheck = con.prepareStatement(sqlCheck);
             ResultSet rs = psCheck.executeQuery()) {

            while (rs.next()) {
                int idCelular = rs.getInt("id_celular");
                int stockActual = rs.getInt("stock_actual");
                int stockMinimo = rs.getInt("stock_minimo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");

                String obs = (stockActual == 0) 
                    ? "Alerta Crítica: Producto " + marca + " " + modelo + " se encuentra AGOTADO (Stock: 0)."
                    : "Alerta Stock Mínimo: Producto " + marca + " " + modelo + " tiene stock actual (" + stockActual + ") por debajo o igual al mínimo (" + stockMinimo + ").";

                try (PreparedStatement psIns = con.prepareStatement(sqlInsert)) {
                    psIns.setInt(1, idCelular);
                    psIns.setInt(2, stockActual);
                    psIns.setInt(3, stockMinimo);
                    psIns.setString(4, obs);
                    psIns.setInt(5, idCelular);
                    psIns.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar y generar alertas de stock: " + e.getMessage());
        }
    }

    public boolean resolverAlerta(int idAlerta) {
        String sql = "UPDATE alertas_stock SET estado = 'RESUELTA' WHERE id_alerta = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAlerta);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error resolviendo alerta: " + e.getMessage());
            return false;
        }
    }
}
