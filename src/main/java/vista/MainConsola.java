
package vista;

import dao.ProductoDAO;
import modelo.Producto;

import java.sql.SQLException;

public class MainConsola {

    public static void main(String[] args) {

        ProductoDAO productoDao = new ProductoDAO();

        // Datos de prueba
        String imeiPrueba = "356789012345699";

        // IMPORTANTE: utilizar un ID de proveedor que exista
        // en la tabla proveedor.
        int idProveedor = 1;

        System.out.println("================================");
        System.out.println(" SISTEMA DE INVENTARIO ULTRAPHONE70");
        System.out.println("================================");

        // 1. REGISTRAR PRODUCTO
        System.out.println("\n1. REGISTRAR PRODUCTO");

        Producto nuevoProducto = new Producto();
        nuevoProducto.setMarca("Samsung");
        nuevoProducto.setModelo("Galaxy A55");
        nuevoProducto.setImei(imeiPrueba);
        nuevoProducto.setPrecioCompra(1250000.0);
        nuevoProducto.setPrecioVenta(1550000.0);
        nuevoProducto.setStockActual(8);
        nuevoProducto.setStockMinimo(2);
        nuevoProducto.setIdProveedor(idProveedor);

        boolean registrado = false;
        try {
            registrado = productoDao.insertar(nuevoProducto);
            if (registrado) {
                System.out.println("Producto registrado exitosamente en la base de datos.");
            } else {
                System.out.println("No se pudo registrar el producto.");
            }
        } catch (SQLException e) {
            System.err.println("Error de SQL al registrar producto: " + e.getMessage());
        }

        // 2. CONSULTAR INVENTARIO
        System.out.println("\n2. CONSULTAR INVENTARIO");
        try {
            productoDao.consultarInventario();
        } catch (SQLException e) {
            System.err.println("Error de SQL al consultar inventario: " + e.getMessage());
        }

        // 3. ACTUALIZAR STOCK
        System.out.println("\n3. ACTUALIZAR STOCK");

        if (registrado) {
            try {
                boolean actualizado = productoDao.actualizarStockProducto(imeiPrueba, 12);
                if (actualizado) {
                    System.out.println("Stock actualizado correctamente a 12.");
                } else {
                    System.out.println("No se pudo actualizar el stock.");
                }
            } catch (SQLException e) {
                System.err.println("Error de SQL al actualizar stock: " + e.getMessage());
            }
        }

        // 4. CONSULTAR NUEVAMENTE
        System.out.println("\n4. VERIFICAR ACTUALIZACION");
        try {
            productoDao.consultarInventario();
        } catch (SQLException e) {
            System.err.println("Error de SQL al consultar inventario: " + e.getMessage());
        }

        // No eliminamos el registro automáticamente.
        // Así podemos comprobarlo en MySQL Workbench.

        System.out.println("\n================================");
        System.out.println(" PRUEBA FINALIZADA");
        System.out.println("================================");
    }
}

