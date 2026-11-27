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

        List<MovimientoInventario> listaMovimientos = movimientoDAO.listarMovimientos();
        request.setAttribute("listaMovimientos", listaMovimientos);

        request.getRequestDispatcher("/WEB-INF/vistas/kardex.jsp").forward(request, response);
    }
}
