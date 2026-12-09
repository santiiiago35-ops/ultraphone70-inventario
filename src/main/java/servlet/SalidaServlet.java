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

@WebServlet("/salidas")
public class SalidaServlet extends HttpServlet {

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    private boolean puedeGestionar(String rol) {
        return "Administrador".equals(rol) || "Empleado".equals(rol);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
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

        if (!puedeGestionar(usuario.getNombreRol())) {
            request.setAttribute("error", "Tu rol (" + usuario.getNombreRol() + ") no tiene permisos para registrar salidas.");
            request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
            return;
        }

        String productoRef = request.getParameter("producto");
        String cantidadStr = request.getParameter("cantidad");
        String motivo = request.getParameter("motivo");
        String canal = request.getParameter("canal");
        String observaciones = request.getParameter("observaciones");

        if (productoRef == null || productoRef.trim().isEmpty() ||
            cantidadStr == null || cantidadStr.trim().isEmpty() ||
            motivo == null || motivo.trim().isEmpty() ||
            canal == null || canal.trim().isEmpty()) {

            request.setAttribute("error", "Todos los campos obligatorios (producto, cantidad, motivo y canal) deben ser completados.");
            request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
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
            request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
            return;
        }

        Producto producto = movimientoDAO.buscarProductoPorImeiOModelo(productoRef.trim());
        if (producto == null) {
            request.setAttribute("error", "La referencia o IMEI '" + productoRef + "' no existe en el inventario.");
            request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
            return;
        }

        if (producto.getStock() < cantidad) {
            request.setAttribute("error", "Stock insuficiente. Stock actual disponible para '" + producto.getModelo() + "': " + producto.getStock() + " unidad(es). No se pudo realizar la salida.");
            request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
            return;
        }

        boolean exito = movimientoDAO.registrarSalida(
            producto.getIdCelular(),
            cantidad,
            motivo.trim(),
            canal.trim(),
            observaciones != null ? observaciones.trim() : "",
            usuario.getIdUsuario()
        );

        if (exito) {
            request.setAttribute("mensaje", "Salida registrada exitosamente: -" + cantidad + " unidades de " + producto.getModelo() + " (Canal: " + canal + ", Motivo: " + motivo + "). Stock actualizado.");
        } else {
            request.setAttribute("error", "Ocurrió un error al procesar la salida en la base de datos.");
        }

        request.getRequestDispatcher("/WEB-INF/vistas/salidas.jsp").forward(request, response);
    }
}