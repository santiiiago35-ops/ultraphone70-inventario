package servlet;

import dao.BodegaDAO;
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

@WebServlet("/bodegas")
public class BodegaServlet extends HttpServlet {

    private final BodegaDAO bodegaDAO = new BodegaDAO();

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
                request.getRequestDispatcher("/WEB-INF/vistas/bodega-form.jsp").forward(request, response);
                break;
            case "editar":
                int id = Integer.parseInt(request.getParameter("id"));
                Bodega b = bodegaDAO.buscarPorId(id);
                request.setAttribute("bodega", b);
                request.getRequestDispatcher("/WEB-INF/vistas/bodega-form.jsp").forward(request, response);
                break;
            case "eliminar":
                int idDel = Integer.parseInt(request.getParameter("id"));
                boolean eliminado = bodegaDAO.eliminar(idDel);
                if (eliminado) {
                    request.getSession().setAttribute("mensajeExito", "Bodega eliminada correctamente.");
                } else {
                    request.getSession().setAttribute("mensajeError", "No se puede eliminar la bodega porque tiene stock activo asociado.");
                }
                response.sendRedirect(request.getContextPath() + "/bodegas");
                break;
            default:
                List<Bodega> lista = bodegaDAO.listarBodegas();
                request.setAttribute("bodegas", lista);
                request.setAttribute("usuarioActual", usuario);
                request.getRequestDispatcher("/WEB-INF/vistas/bodegas.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Usuario usuario = verificarSesion(request, response);
        if (usuario == null) return;

        String idStr = request.getParameter("idBodega");
        String nombreBodega = request.getParameter("nombreBodega");
        String pasillo = request.getParameter("pasillo");
        String estanteria = request.getParameter("estanteria");
        String gaveta = request.getParameter("gaveta");
        String direccion = request.getParameter("direccion");
        String estado = request.getParameter("estado");

        Bodega b = new Bodega();
        b.setNombreBodega(nombreBodega);
        b.setPasillo(pasillo);
        b.setEstanteria(estanteria);
        b.setGaveta(gaveta);
        b.setDireccion(direccion);
        b.setEstado(estado);

        boolean resultado;
        if (idStr == null || idStr.isEmpty()) {
            resultado = bodegaDAO.registrar(b);
        } else {
            b.setIdBodega(Integer.parseInt(idStr));
            resultado = bodegaDAO.actualizar(b);
        }

        if (resultado) {
            request.getSession().setAttribute("mensajeExito", "Bodega guardada exitosamente.");
        } else {
            request.getSession().setAttribute("mensajeError", "Error al guardar la bodega.");
        }
        response.sendRedirect(request.getContextPath() + "/bodegas");
    }
}
