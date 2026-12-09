package servlet;

import dao.ProveedorDAO;
import dao.BodegaDAO;
import modelo.Proveedor;
import modelo.Bodega;
import modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/proveedores")
public class ProveedorServlet extends HttpServlet {

    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    private Usuario verificarSesion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return null;
        }
        return (Usuario) sesion.getAttribute("usuario");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Usuario usuario = verificarSesion(request, response);
        if (usuario == null) return;

        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo":
                request.getRequestDispatcher("/WEB-INF/vistas/proveedor-form.jsp").forward(request, response);
                break;
            case "editar":
                int id = Integer.parseInt(request.getParameter("id"));
                Proveedor prov = proveedorDAO.buscarPorId(id);
                request.setAttribute("proveedor", prov);
                request.getRequestDispatcher("/WEB-INF/vistas/proveedor-form.jsp").forward(request, response);
                break;
            case "eliminar":
                int idDel = Integer.parseInt(request.getParameter("id"));
                boolean eliminado = proveedorDAO.eliminar(idDel);
                if (eliminado) {
                    request.getSession().setAttribute("mensajeExito", "Proveedor eliminado correctamente.");
                } else {
                    request.getSession().setAttribute("mensajeError", "No se puede eliminar el proveedor porque tiene productos asociados.");
                }
                response.sendRedirect(request.getContextPath() + "/proveedores");
                break;
            default:
                List<Proveedor> lista = proveedorDAO.listarProveedores();
                request.setAttribute("proveedores", lista);
                request.setAttribute("usuarioActual", usuario);
                request.getRequestDispatcher("/WEB-INF/vistas/proveedores.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Usuario usuario = verificarSesion(request, response);
        if (usuario == null) return;

        String idStr = request.getParameter("idProveedor");
        String nombreEmpresa = request.getParameter("nombreEmpresa");
        String nit = request.getParameter("nit");
        String telefono = request.getParameter("telefono");
        String direccion = request.getParameter("direccion");
        String correo = request.getParameter("correo");

        Proveedor p = new Proveedor();
        p.setNombreEmpresa(nombreEmpresa);
        p.setNit(nit);
        p.setTelefono(telefono);
        p.setDireccion(direccion);
        p.setCorreo(correo);

        boolean resultado;
        if (idStr == null || idStr.isEmpty()) {
            resultado = proveedorDAO.registrar(p);
        } else {
            p.setIdProveedor(Integer.parseInt(idStr));
            resultado = proveedorDAO.actualizar(p);
        }

        if (resultado) {
            request.getSession().setAttribute("mensajeExito", "Proveedor guardado exitosamente.");
        } else {
            request.getSession().setAttribute("mensajeError", "Error al guardar el proveedor. Verifique los datos.");
        }
        response.sendRedirect(request.getContextPath() + "/proveedores");
    }
}
