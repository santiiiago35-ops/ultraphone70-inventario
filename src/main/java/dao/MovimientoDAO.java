package dao;

import conexion.ConexionBD;
import modelo.MovimientoInventario;
import modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAO {

    public Producto buscarProductoPorImeiOModelo(String criterio) {
        String sql = "SELECT id_celular, marca, modelo, imei, precio_compra, precio_venta, stock, id_proveedor "
                   + "FROM producto_celular WHERE imei = ? OR modelo LIKE ? LIMIT 1";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, criterio);
            ps.setString(2, "%" + criterio + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto();
                    p.setIdCelular(rs.getInt("id_celular"));
                    p.setMarca(rs.getString("marca"));
                    p.setModelo(rs.getString("modelo"));
                    p.setImei(rs.getString("imei"));
                    p.setPrecioCompra(rs.getDouble("precio_compra"));
                    p.setPrecioVenta(rs.getDouble("precio_venta"));
                    p.setStock(rs.getInt("stock"));
                    p.setIdProveedor(rs.getInt("id_proveedor"));
                    return p;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error buscando producto: " + e.getMessage());
        }
        return null;
    }

    public boolean registrarEntrada(int idCelular, int cantidad, String proveedor, String bodega, String observaciones, int idUsuario) {
        String sqlMov = "INSERT INTO movimientos_inventario (id_celular, tipo, cantidad, proveedor, bodega, observaciones, fecha_hora, id_usuario) "
                      + "VALUES (?, 'ENTRADA', ?, ?, ?, ?, NOW(), ?)";
        String sqlStock = "UPDATE producto_celular SET stock = stock + ? WHERE id_celular = ?";

        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            if (con == null) return false;
            con.setAutoCommit(false);

            try (PreparedStatement psMov = con.prepareStatement(sqlMov);
                 PreparedStatement psStock = con.prepareStatement(sqlStock)) {

                psMov.setInt(1, idCelular);
                psMov.setInt(2, cantidad);
                psMov.setString(3, proveedor);
                psMov.setString(4, bodega);
                psMov.setString(5, observaciones);
                psMov.setInt(6, idUsuario);
                psMov.executeUpdate();

                psStock.setInt(1, cantidad);
                psStock.setInt(2, idCelular);
                psStock.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException ex) {
                if (con != null) con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar entrada: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) {}
            }
    }
        }

    public boolean registrarSalida(int idCelular, int cantidad, String motivo, String canal, String observaciones, int idUsuario) {
        String sqlCheck = "SELECT stock FROM producto_celular WHERE id_celular = ?";
        String sqlMov = "INSERT INTO movimientos_inventario (id_celular, tipo, cantidad, motivo, canal, observaciones, fecha_hora, id_usuario) "
                      + "VALUES (?, 'SALIDA', ?, ?, ?, ?, NOW(), ?)";
        String sqlStock = "UPDATE producto_celular SET stock = stock - ? WHERE id_celular = ?";

        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            if (con == null) return false;
            con.setAutoCommit(false);

            int stockActual = 0;
            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                psCheck.setInt(1, idCelular);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        stockActual = rs.getInt("stock");
                    } else {
                        con.rollback();
                        return false;
                    }
                }
            }

            if (stockActual < cantidad) {
                con.rollback();
                return false;
            }

            try (PreparedStatement psMov = con.prepareStatement(sqlMov);
                 PreparedStatement psStock = con.prepareStatement(sqlStock)) {

                psMov.setInt(1, idCelular);
                psMov.setInt(2, cantidad);
                psMov.setString(3, motivo);
                psMov.setString(4, canal);
                psMov.setString(5, observaciones);
                psMov.setInt(6, idUsuario);
                psMov.executeUpdate();

                psStock.setInt(1, cantidad);
                psStock.setInt(2, idCelular);
                psStock.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException ex) {
                if (con != null) con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar salida: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public List<MovimientoInventario> listarMovimientos() {
        List<MovimientoInventario> lista = new ArrayList<>();
        String sql = "SELECT m.id_movimiento, m.id_celular, m.tipo, m.cantidad, m.proveedor, m.bodega, "
                   + "m.motivo, m.canal, m.observaciones, m.fecha_hora, m.id_usuario, "
                   + "u.nombre AS nombre_usuario, p.imei, p.modelo "
                   + "FROM movimientos_inventario m "
                   + "JOIN usuario u ON m.id_usuario = u.id_usuario "
                   + "JOIN producto_celular p ON m.id_celular = p.id_celular "
                   + "ORDER BY m.fecha_hora DESC";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                MovimientoInventario mov = new MovimientoInventario();
                mov.setIdMovimiento(rs.getInt("id_movimiento"));
                mov.setIdCelular(rs.getInt("id_celular"));
                mov.setTipo(rs.getString("tipo"));
                mov.setCantidad(rs.getInt("cantidad"));
                mov.setProveedor(rs.getString("proveedor"));
                mov.setBodega(rs.getString("bodega"));
                mov.setMotivo(rs.getString("motivo"));
                mov.setCanal(rs.getString("canal"));
                mov.setObservaciones(rs.getString("observaciones"));
                mov.setFechaHora(rs.getTimestamp("fecha_hora"));
                mov.setIdUsuario(rs.getInt("id_usuario"));
                mov.setNombreUsuario(rs.getString("nombre_usuario"));
                mov.setImeiProducto(rs.getString("imei"));
                mov.setModeloProducto(rs.getString("modelo"));
                lista.add(mov);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar movimientos: " + e.getMessage());
        }
        return lista;
    }
}

