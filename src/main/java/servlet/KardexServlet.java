package servlet;

import dao.MovimientoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.MovimientoInventario;
import modelo.Usuario;

import java.io.IOException;
import java.util.List;

@WebServlet("/kardex")
public class KardexServlet extends HttpServlet {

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

        String producto = request.getParameter("producto");
        String tipo = request.getParameter("tipo");
        String canal = request.getParameter("canal");
        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");

        List<MovimientoInventario> listaMovimientos = movimientoDAO.listarMovimientosFiltrados(producto, tipo, canal, desde, hasta);
        
        int totalEntradas = 0;
        int totalSalidas = 0;
        for (MovimientoInventario m : listaMovimientos) {
            if ("ENTRADA".equals(m.getTipo())) {
                totalEntradas += m.getCantidad();
            } else if ("SALIDA".equals(m.getTipo())) {
                totalSalidas += m.getCantidad();
            }
        }

        request.setAttribute("listaMovimientos", listaMovimientos);
        request.setAttribute("totalEntradasKardex", totalEntradas);
        request.setAttribute("totalSalidasKardex", totalSalidas);
        request.setAttribute("saldoKardex", totalEntradas - totalSalidas);
        request.setAttribute("totalRegistrosKardex", listaMovimientos.size());

        request.getRequestDispatcher("/WEB-INF/vistas/kardex.jsp").forward(request, response);
    }
}

