package servlet;

import dao.MovimientoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Producto;
import modelo.Usuario;

import java.io.IOException;

@WebServlet("/entradas")
public class EntradaServlet extends HttpServlet {

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/vistas/entradas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        String proveedor = request.getParameter("proveedor");
        String productoRef = request.getParameter("producto");
        String cantidadStr = request.getParameter("cantidad");
        String bodega = request.getParameter("bodega");
        String observaciones = request.getParameter("observaciones");

        if (proveedor == null || proveedor.trim().isEmpty() ||
            productoRef == null || productoRef.trim().isEmpty() ||
            cantidadStr == null || cantidadStr.trim().isEmpty() ||
            bodega == null || bodega.trim().isEmpty()) {
            
            request.setAttribute("error", "Todos los campos obligatorios deben ser completados.");
            request.getRequestDispatcher("/WEB-INF/vistas/entradas.jsp").forward(request, response);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr.trim());
            if (cantidad <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "La cantidad debe ser un número entero mayor a cero.");
            request.getRequestDispatcher("/WEB-INF/vistas/entradas.jsp").forward(request, response);
            return;
        }

        // Validar si el producto / referencia (IMEI o Modelo) existe en el inventario
        Producto producto = movimientoDAO.buscarProductoPorImeiOModelo(productoRef.trim());
        if (producto == null) {
            request.setAttribute("error", "La referencia o IMEI '" + productoRef + "' no existe en el inventario. Por favor, cree el producto antes de registrar entradas.");
            request.getRequestDispatcher("/WEB-INF/vistas/entradas.jsp").forward(request, response);
            return;
        }

        // Registrar entrada y actualizar stock
        boolean exito = movimientoDAO.registrarEntrada(
            producto.getIdCelular(),
            cantidad,
            proveedor.trim(),
            bodega.trim(),
            observaciones != null ? observaciones.trim() : "",
            usuario.getIdUsuario()
        );

        if (exito) {
            request.setAttribute("mensaje", "Entrada registrada exitosamente: +" + cantidad + " unidades de " + producto.getModelo() + " (Proveedor: " + proveedor + ", Bodega: " + bodega + "). Stock actualizado.");
        } else {
            request.setAttribute("error", "Ocurrió un error al registrar la entrada en la base de datos.");
        }

        request.getRequestDispatcher("/WEB-INF/vistas/entradas.jsp").forward(request, response);
    }
}
