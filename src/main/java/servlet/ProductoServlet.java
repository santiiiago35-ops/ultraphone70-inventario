package servlet;

import dao.ProductoDAO;
import dao.ProveedorDAO;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/productos")
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    private Usuario obtenerUsuarioAutenticado(HttpServletRequest request,
                                             HttpServletResponse response)
            throws IOException {

        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return null;
        }

        return (Usuario) sesion.getAttribute("usuario");
    }

    private boolean puedeConsultar(String rol) {
        return "Administrador".equals(rol)
                || "Empleado".equals(rol)
                || "Consulta".equals(rol);
    }

    private boolean puedeGestionar(String rol) {
        return "Administrador".equals(rol) || "Empleado".equals(rol);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = obtenerUsuarioAutenticado(request, response);
        if (usuario == null) {
            return;
        }

        String rol = usuario.getNombreRol();

        if (!puedeConsultar(rol)) {
            response.sendRedirect(request.getContextPath() + "/menu");
            return;
        }

        String accion = request.getParameter("accion");

        if ("nuevo".equals(accion)) {
            if (!puedeGestionar(rol)) {
                request.setAttribute("mensaje",
                        "Tu rol (" + rol + ") solo permite consultar el inventario.");
                mostrarInventario(request, response, usuario, rol);
                return;
            }
            List<Proveedor> listaProveedores = proveedorDAO.listarProveedores();
            request.setAttribute("listaProveedores", listaProveedores);
            request.setAttribute("usuarioActual", usuario);
            request.setAttribute("rolUsuario", rol);
            request.getRequestDispatcher("/WEB-INF/vistas/producto-form.jsp")
                    .forward(request, response);
            return;
        }

        mostrarInventario(request, response, usuario, rol);
    }

    private void mostrarInventario(HttpServletRequest request,
                                   HttpServletResponse response,
                                   Usuario usuario,
                                   String rol)
            throws ServletException, IOException {

        List<Producto> productos = productoDAO.listarProductos();

        request.setAttribute("usuarioActual", usuario);
        request.setAttribute("rolUsuario", rol);
        request.setAttribute("puedeGestionar", puedeGestionar(rol));
        request.setAttribute("productos", productos);
        if (request.getAttribute("mensaje") == null) {
            request.setAttribute("mensaje", "Inventario de celulares de UltraPhone70");
        }

        request.getRequestDispatcher("/WEB-INF/vistas/inventario.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Usuario usuario = obtenerUsuarioAutenticado(request, response);
        if (usuario == null) {
            return;
        }

        String rol = usuario.getNombreRol();
        String accion = request.getParameter("accion");

        if ("consultar".equals(accion)) {
            if (!puedeConsultar(rol)) {
                response.sendRedirect(request.getContextPath() + "/menu");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/productos");
            return;
        }

        if (!puedeGestionar(rol)) {
            request.setAttribute("mensaje",
                    "Tu rol (" + rol + ") solo permite consultar el inventario.");
            doGet(request, response);
            return;
        }

        if ("guardar".equals(accion) || "crear".equals(accion)) {
            try {
                Producto p = new Producto();
                p.setMarca(request.getParameter("marca"));
                p.setModelo(request.getParameter("modelo"));
                p.setImei(request.getParameter("imei"));

                String precioCompraStr = request.getParameter("precioCompra");
                String precioVentaStr = request.getParameter("precioVenta");
                String stockStr = request.getParameter("stockActual");
                if (stockStr == null || stockStr.isEmpty()) {
                    stockStr = request.getParameter("stock");
                }
                String stockMinimoStr = request.getParameter("stockMinimo");
                String proveedorStr = request.getParameter("idProveedor");

                p.setPrecioCompra(precioCompraStr != null && !precioCompraStr.isEmpty()
                        ? Double.parseDouble(precioCompraStr) : 0.0);
                p.setPrecioVenta(precioVentaStr != null && !precioVentaStr.isEmpty()
                        ? Double.parseDouble(precioVentaStr) : 0.0);
                int stockVal = stockStr != null && !stockStr.isEmpty()
                        ? Integer.parseInt(stockStr) : 0;
                p.setStock(stockVal);
                p.setStockActual(stockVal);
                p.setStockMinimo(stockMinimoStr != null && !stockMinimoStr.isEmpty()
                        ? Integer.parseInt(stockMinimoStr) : 5);
                if (proveedorStr != null && !proveedorStr.isEmpty()) {
                    p.setIdProveedor(Integer.parseInt(proveedorStr));
                }

                boolean guardado = productoDAO.insertar(p);
                if (guardado) {
                    request.setAttribute("mensaje", "Producto registrado correctamente.");
                } else {
                    request.setAttribute("mensaje", "No se pudo registrar el producto.");
                }
            } catch (Exception e) {
                request.setAttribute("mensaje", "Error al guardar producto: " + e.getMessage());
            }
            mostrarInventario(request, response, usuario, rol);
            return;
        }

        request.setAttribute("mensaje",
                "La acción solicitada aún no está disponible.");
        doGet(request, response);
    }
}