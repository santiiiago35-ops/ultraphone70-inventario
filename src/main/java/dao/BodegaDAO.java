package dao;

import conexion.ConexionBD;
import modelo.Bodega;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BodegaDAO {

    public List<Bodega> listarBodegas() {
        List<Bodega> lista = new ArrayList<>();
        String sql = "SELECT id_bodega, nombre_bodega, pasillo, estanteria, gaveta, direccion, estado FROM bodega ORDER BY nombre_bodega";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bodega b = new Bodega();
                b.setIdBodega(rs.getInt("id_bodega"));
                b.setNombreBodega(rs.getString("nombre_bodega"));
                b.setPasillo(rs.getString("pasillo"));
                b.setEstanteria(rs.getString("estanteria"));
                b.setGaveta(rs.getString("gaveta"));
                b.setDireccion(rs.getString("direccion"));
                b.setEstado(rs.getString("estado"));
                lista.add(b);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar bodegas: " + e.getMessage());
        }

        // Proveedor / Bodega de prueba 
        if (lista.isEmpty()) {
            Bodega bPrueba = new Bodega();
            bPrueba.setIdBodega(1);
            bPrueba.setNombreBodega("Bodega Principal (Prueba)");
            bPrueba.setPasillo("A1");
            bPrueba.setEstanteria("E1");
            bPrueba.setGaveta("G1");
            bPrueba.setDireccion("Sede Central");
            bPrueba.setEstado("ACTIVO");
            lista.add(bPrueba);
        }
        return lista;
    }

    public Bodega buscarPorId(int id) {

        String sql = "SELECT id_bodega, nombre_bodega, pasillo, estanteria, gaveta, direccion, estado FROM bodega WHERE id_bodega = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Bodega b = new Bodega();
                    b.setIdBodega(rs.getInt("id_bodega"));
                    b.setNombreBodega(rs.getString("nombre_bodega"));
                    b.setPasillo(rs.getString("pasillo"));
                    b.setEstanteria(rs.getString("estanteria"));
                    b.setGaveta(rs.getString("gaveta"));
                    b.setDireccion(rs.getString("direccion"));
                    b.setEstado(rs.getString("estado"));
                    return b;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error buscando bodega: " + e.getMessage());
        }
        return null;
    }

    public boolean registrar(Bodega b) {
        String sql = "INSERT INTO bodega (nombre_bodega, pasillo, estanteria, gaveta, direccion, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getNombreBodega());
            ps.setString(2, b.getPasillo());
            ps.setString(3, b.getEstanteria());
            ps.setString(4, b.getGaveta());
            ps.setString(5, b.getDireccion());
            ps.setString(6, b.getEstado() != null ? b.getEstado() : "ACTIVO");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrando bodega: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Bodega b) {
        String sql = "UPDATE bodega SET nombre_bodega = ?, pasillo = ?, estanteria = ?, gaveta = ?, direccion = ?, estado = ? WHERE id_bodega = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getNombreBodega());
            ps.setString(2, b.getPasillo());
            ps.setString(3, b.getEstanteria());
            ps.setString(4, b.getGaveta());
            ps.setString(5, b.getDireccion());
            ps.setString(6, b.getEstado());
            ps.setInt(7, b.getIdBodega());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizando bodega: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        // Validar si tiene productos asociados con stock o referencias
        String sqlCheck = "SELECT COUNT(*) FROM producto WHERE id_bodega = ? AND stock_actual > 0";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
            psCheck.setInt(1, id);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false; // Bloquear si tiene stock en esta bodega
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verificando bodega: " + e.getMessage());
            return false;
        }

        String sql = "DELETE FROM bodega WHERE id_bodega = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error eliminando bodega: " + e.getMessage());
            return false;
        }
    }
}
