package dao;

import conexion.ConexionBD;
import modelo.MovimientoInventario;
import modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAO {

    public Producto buscarProductoPorImeiOModelo(String criterio) {
        String sql = "SELECT id_celular, marca, modelo, imei, precio_compra, precio_venta, stock_actual, id_proveedor "
                   + "FROM producto WHERE imei = ? OR modelo LIKE ? LIMIT 1";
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
                    p.setStockActual(rs.getInt("stock_actual"));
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
        String sqlStock = "UPDATE producto SET stock_actual = stock_actual + ? WHERE id_celular = ?";

        System.out.println("[MovimientoDAO] registrarEntrada -> idCelular: " + idCelular + ", cantidad: " + cantidad + ", proveedor: " + proveedor + ", bodega: " + bodega + ", idUsuario: " + idUsuario);

        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            if (con == null) {
                System.err.println("[MovimientoDAO] Error: ConexionBD.obtenerConexion() retornó null.");
                return false;
            }
            con.setAutoCommit(false);

            try (PreparedStatement psMov = con.prepareStatement(sqlMov);
                 PreparedStatement psStock = con.prepareStatement(sqlStock)) {

                psMov.setInt(1, idCelular);
                psMov.setInt(2, cantidad);
                psMov.setString(3, proveedor);
                psMov.setString(4, bodega);
                psMov.setString(5, observaciones);
                psMov.setInt(6, idUsuario);
                int rowsMov = psMov.executeUpdate();
                System.out.println("[MovimientoDAO] Filas insertadas en movimientos_inventario: " + rowsMov);

                psStock.setInt(1, cantidad);
                psStock.setInt(2, idCelular);
                int rowsStock = psStock.executeUpdate();
                System.out.println("[MovimientoDAO] Filas actualizadas en producto (stock): " + rowsStock);

                con.commit();
                System.out.println("[MovimientoDAO] Transacción de entrada completada con éxito (commit realizado).");
                return true;
            } catch (SQLException ex) {
                System.err.println("[MovimientoDAO] SQLException en bloque interno, realizando rollback: " + ex.getMessage());
                if (con != null) con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("[MovimientoDAO] Error al registrar entrada: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public boolean registrarSalida(int idCelular, int cantidad, String motivo, String canal, String observaciones, int idUsuario) {
        String sqlCheck = "SELECT stock_actual FROM producto WHERE id_celular = ?";
        String sqlMov = "INSERT INTO movimientos_inventario (id_celular, tipo, cantidad, motivo, canal, observaciones, fecha_hora, id_usuario) "
                      + "VALUES (?, 'SALIDA', ?, ?, ?, ?, NOW(), ?)";
        String sqlStock = "UPDATE producto SET stock_actual = stock_actual - ? WHERE id_celular = ?";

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
                        stockActual = rs.getInt("stock_actual");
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
                   + "JOIN producto p ON m.id_celular = p.id_celular "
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

    public List<MovimientoInventario> listarMovimientosFiltrados(String busqueda, String tipo, String canal, String desde, String hasta) {
        List<MovimientoInventario> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT m.id_movimiento, m.id_celular, m.tipo, m.cantidad, m.proveedor, m.bodega, "
            + "m.motivo, m.canal, m.observaciones, m.fecha_hora, m.id_usuario, "
            + "u.nombre AS nombre_usuario, p.imei, p.modelo, p.sku "
            + "FROM movimientos_inventario m "
            + "JOIN usuario u ON m.id_usuario = u.id_usuario "
            + "JOIN producto p ON m.id_celular = p.id_celular "
            + "WHERE 1=1 "
        );
        List<Object> parametros = new ArrayList<>();

        if (busqueda != null && !busqueda.trim().isEmpty()) {
            sql.append("AND (p.sku LIKE ? OR p.marca LIKE ? OR p.modelo LIKE ? OR p.imei LIKE ? OR m.proveedor LIKE ? OR m.bodega LIKE ?) ");
            String patron = "%" + busqueda.trim() + "%";
            for (int i = 0; i < 6; i++) parametros.add(patron);
        }
        if (tipo != null && !tipo.trim().isEmpty() && !tipo.equals("todos")) {
            sql.append("AND m.tipo = ? ");
            parametros.add(tipo);
        }
        if (canal != null && !canal.trim().isEmpty() && !canal.equals("todos")) {
            sql.append("AND m.canal = ? ");
            parametros.add(canal);
        }
        if (desde != null && !desde.trim().isEmpty()) {
            sql.append("AND DATE(m.fecha_hora) >= ? ");
            parametros.add(desde);
        }
        if (hasta != null && !hasta.trim().isEmpty()) {
            sql.append("AND DATE(m.fecha_hora) <= ? ");
            parametros.add(hasta);
        }

        sql.append("ORDER BY m.fecha_hora DESC");

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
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
            }
        } catch (SQLException e) {
            System.err.println("Error al listar movimientos filtrados: " + e.getMessage());
        }
        return lista;
    }

}

