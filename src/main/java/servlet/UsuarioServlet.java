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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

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

        String editarParam = request.getParameter("editar");
        if (editarParam != null && !editarParam.isBlank()) {
            try {
                int idEditar = Integer.parseInt(editarParam.trim());
                Usuario usuarioEditar = usuarioDAO.buscarPorId(idEditar);
                request.setAttribute("usuarioEditar", usuarioEditar);
            } catch (NumberFormatException ignored) {
            }
        }

        String buscar = request.getParameter("buscar");
        String filtroRol = request.getParameter("rol");

        List<Usuario> todos = usuarioDAO.listarUsuarios();
        List<Usuario> filtrados = new ArrayList<>();

        for (Usuario u : todos) {
            boolean coincideNombre = true;
            if (buscar != null && !buscar.trim().isEmpty()) {
                String q = buscar.trim().toLowerCase();
                String nom = u.getNombre() != null ? u.getNombre().toLowerCase() : "";
                coincideNombre = nom.contains(q);
            }

            boolean coincideRol = true;
            if (filtroRol != null && !filtroRol.trim().isEmpty() && !"TODOS".equalsIgnoreCase(filtroRol.trim())) {
                String r = u.getNombreRol() != null ? u.getNombreRol() : "";
                coincideRol = r.equalsIgnoreCase(filtroRol.trim());
            }

            if (coincideNombre && coincideRol) {
                filtrados.add(u);
            }
        }

        request.setAttribute("usuarios", filtrados);
        request.setAttribute("totalUsuarios", todos.size());
        request.setAttribute("buscar", buscar != null ? buscar : "");
        request.setAttribute("filtroRol", filtroRol != null ? filtroRol : "TODOS");

        request.getRequestDispatcher("/WEB-INF/vistas/usuarios.jsp")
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
        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "";
        }

        if ("eliminar".equals(accion)) {
            String idParam = request.getParameter("idUsuario");
            try {
                int idEliminar = Integer.parseInt(idParam.trim());
                if (idEliminar == actual.getIdUsuario()) {
                    sesion.setAttribute("flashError", "No puedes eliminar tu propio usuario mientras tienes sesión activa.");
                } else if (usuarioDAO.eliminarUsuario(idEliminar)) {
                    sesion.setAttribute("flashOk", "Usuario eliminado correctamente.");
                } else {
                    sesion.setAttribute("flashError", "No fue posible eliminar el usuario.");
                }
            } catch (Exception e) {
                sesion.setAttribute("flashError", "ID de usuario inválido.");
            }
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        String nombre = request.getParameter("nombre");
        String rol = request.getParameter("rol");
        String contrasena = request.getParameter("contrasena");

        if (nombre == null || nombre.trim().isEmpty() || rol == null || rol.trim().isEmpty()) {
            sesion.setAttribute("flashError", "Debes ingresar el nombre de usuario y el rol.");
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        nombre = nombre.trim();
        rol = rol.trim();

        if ("actualizar".equals(accion)) {
            String idParam = request.getParameter("idUsuario");
            try {
                int idUsuario = Integer.parseInt(idParam.trim());
                if (usuarioDAO.existeNombre(nombre, Integer.valueOf(idUsuario))) {
                    sesion.setAttribute("flashError", "Ya existe otro usuario con ese nombre.");
                    response.sendRedirect(request.getContextPath() + "/usuarios?editar=" + idUsuario);
                    return;
                }

                boolean ok = usuarioDAO.actualizarUsuario(idUsuario, nombre, rol, contrasena);
                if (ok) {
                    if (idUsuario == actual.getIdUsuario()) {
                        actual.setNombre(nombre);
                        actual.setNombreRol(rol);
                        sesion.setAttribute("nombre", nombre);
                        sesion.setAttribute("rol", rol);
                    }
                    sesion.setAttribute("flashOk", "Usuario actualizado correctamente.");
                } else {
                    sesion.setAttribute("flashError", "No se pudo actualizar el usuario.");
                }
            } catch (Exception e) {
                sesion.setAttribute("flashError", "Datos inválidos al actualizar.");
            }
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        // Acción por defecto: crear usuario
        if (contrasena == null || contrasena.trim().isEmpty()) {
            sesion.setAttribute("flashError", "Debes asignar una contraseña para el nuevo usuario.");
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        if (usuarioDAO.existeNombre(nombre, null)) {
            sesion.setAttribute("flashError", "Ese nombre de usuario ya está registrado.");
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        if (usuarioDAO.crearUsuario(nombre, rol, contrasena)) {
            sesion.setAttribute("flashOk", "Usuario creado correctamente.");
        } else {
            sesion.setAttribute("flashError", "No se pudo crear el usuario.");
        }

        response.sendRedirect(request.getContextPath() + "/usuarios");
    }
}