package servlet;

import dao.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Usuario;

import java.io.IOException;

@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        Usuario actual = (Usuario) sesion.getAttribute("usuario");
        Usuario fresco = usuarioDAO.buscarPorId(actual.getIdUsuario());
        if (fresco != null) {
            fresco.setCorreo(actual.getCorreo());
            fresco.setEstado(actual.getEstado());
            sesion.setAttribute("usuario", fresco);
            request.setAttribute("perfilUsuario", fresco);
        } else {
            request.setAttribute("perfilUsuario", actual);
        }

        request.getRequestDispatcher("/WEB-INF/vistas/perfil.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        Usuario actual = (Usuario) sesion.getAttribute("usuario");
        String nombre = request.getParameter("nombre");
        String claveActual = request.getParameter("claveActual");
        String nuevaClave = request.getParameter("nuevaClave");
        String confirmarClave = request.getParameter("confirmarClave");

        if (nombre == null || nombre.trim().isEmpty()) {
            sesion.setAttribute("flashError", "El nombre de usuario no puede estar vacío.");
            response.sendRedirect(request.getContextPath() + "/perfil");
            return;
        }

        nombre = nombre.trim();

        if (usuarioDAO.existeNombre(nombre, Integer.valueOf(actual.getIdUsuario()))) {
            sesion.setAttribute("flashError", "Ese nombre de usuario ya está en uso por otra cuenta.");
            response.sendRedirect(request.getContextPath() + "/perfil");
            return;
        }

        boolean quiereCambiarClave = (nuevaClave != null && !nuevaClave.trim().isEmpty())
                || (confirmarClave != null && !confirmarClave.trim().isEmpty());

        if (quiereCambiarClave) {
            if (claveActual == null || claveActual.trim().isEmpty()) {
                sesion.setAttribute("flashError", "Debes ingresar tu contraseña actual para cambiarla.");
                response.sendRedirect(request.getContextPath() + "/perfil");
                return;
            }
            if (nuevaClave == null || nuevaClave.trim().isEmpty()) {
                sesion.setAttribute("flashError", "Debes ingresar la nueva contraseña.");
                response.sendRedirect(request.getContextPath() + "/perfil");
                return;
            }
            if (!nuevaClave.equals(confirmarClave)) {
                sesion.setAttribute("flashError", "La nueva contraseña y su confirmación no coinciden.");
                response.sendRedirect(request.getContextPath() + "/perfil");
                return;
            }
        }

        boolean actualizado = usuarioDAO.actualizarPerfil(
                actual.getIdUsuario(),
                nombre,
                claveActual,
                quiereCambiarClave ? nuevaClave : null
        );

        if (actualizado) {
            actual.setNombre(nombre);
            sesion.setAttribute("usuario", actual);
            sesion.setAttribute("nombre", nombre);
            sesion.setAttribute("flashOk", quiereCambiarClave
                    ? "Mi perfil y contraseña actualizados correctamente."
                    : "Mi perfil actualizado correctamente.");
        } else {
            sesion.setAttribute("flashError", quiereCambiarClave
                    ? "No se pudo actualizar. Verifica que tu contraseña actual sea correcta."
                    : "No fue posible actualizar los datos del perfil.");
        }

        response.sendRedirect(request.getContextPath() + "/perfil");
    }
}
