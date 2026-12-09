package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {

    public Map<String, Object> obtenerResumenKPI(int dias) {
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("valorInventario", 0.0);
        kpis.put("totalStock", 0);
        kpis.put("totalEntradas", 0);
        kpis.put("totalSalidas", 0);
        kpis.put("rotacion", 0.0);

        String sqlInventario = "SELECT COALESCE(SUM(stock_actual * precio_compra), 0) AS valor, "
                + "COALESCE(SUM(stock_actual), 0) AS unidades FROM producto";

        String sqlMovimientos = "SELECT "
                + "COALESCE(SUM(CASE WHEN UPPER(tipo) = 'ENTRADA' THEN cantidad ELSE 0 END), 0) AS entradas, "
                + "COALESCE(SUM(CASE WHEN UPPER(tipo) = 'SALIDA' THEN cantidad ELSE 0 END), 0) AS salidas "
                + "FROM movimientos_inventario "
                + "WHERE DATE(fecha_hora) >= DATE_SUB(CURDATE(), INTERVAL ? DAY)";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) return kpis;

            try (PreparedStatement ps = con.prepareStatement(sqlInventario);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpis.put("valorInventario", rs.getDouble("valor"));
                    kpis.put("totalStock", rs.getInt("unidades"));
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlMovimientos)) {
                ps.setInt(1, dias);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int entradas = rs.getInt("entradas");
                        int salidas = rs.getInt("salidas");
                        int stockActual = (int) kpis.get("totalStock");
                        double rotacion = (stockActual > 0) ? ((double) salidas / stockActual) : 0.0;

                        kpis.put("totalEntradas", entradas);
                        kpis.put("totalSalidas", salidas);
                        kpis.put("rotacion", Math.round(rotacion * 10.0) / 10.0);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener KPIs de reporte: " + e.getMessage());
        }
        return kpis;
    }

    public List<Map<String, Object>> listarStockCritico() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_celular, marca, modelo, stock_actual, stock_minimo, "
                + "(stock_minimo - stock_actual) AS deficit "
                + "FROM producto "
                + "WHERE stock_actual <= stock_minimo "
                + "ORDER BY deficit DESC, stock_actual ASC";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) return lista;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("producto", rs.getString("marca") + " " + rs.getString("modelo"));
                    fila.put("stockActual", rs.getInt("stock_actual"));
                    fila.put("stockMinimo", rs.getInt("stock_minimo"));
                    int deficit = Math.max(0, rs.getInt("deficit"));
                    fila.put("deficit", deficit);
                    fila.put("estado", rs.getInt("stock_actual") == 0 ? "Agotado" : "Crítico");
                    lista.add(fila);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar stock crítico: " + e.getMessage());
        }
        return lista;
    }

    public List<Map<String, Object>> listarProductosMasVendidos(int dias) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT p.marca, p.modelo, COALESCE(SUM(m.cantidad), 0) AS total_vendido "
                + "FROM movimientos_inventario m "
                + "INNER JOIN producto p ON m.id_celular = p.id_celular "
                + "WHERE UPPER(m.tipo) = 'SALIDA' "
                + "AND DATE(m.fecha_hora) >= DATE_SUB(CURDATE(), INTERVAL ? DAY) "
                + "GROUP BY p.id_celular, p.marca, p.modelo "
                + "ORDER BY total_vendido DESC "
                + "LIMIT 5";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) return lista;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, dias);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> fila = new HashMap<>();
                        fila.put("producto", rs.getString("marca") + " " + rs.getString("modelo"));
                        fila.put("unidades", rs.getInt("total_vendido"));
                        lista.add(fila);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos más vendidos: " + e.getMessage());
        }
        return lista;
    }

    public List<Map<String, Object>> listarDistribucionPorMarca() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT marca, COALESCE(SUM(stock_actual), 0) AS total "
                + "FROM producto "
                + "GROUP BY marca "
                + "ORDER BY total DESC";

        try (Connection con = ConexionBD.obtenerConexion()) {
            if (con == null) return lista;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("marca", rs.getString("marca"));
                    fila.put("total", rs.getInt("total"));
                    lista.add(fila);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar distribución por marca: " + e.getMessage());
        }
        return lista;
    }
}