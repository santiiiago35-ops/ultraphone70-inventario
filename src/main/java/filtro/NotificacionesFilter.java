package filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import servlet.NotificacionServlet;

import java.io.IOException;

@WebFilter("/*")
public class NotificacionesFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        if (req instanceof HttpServletRequest) {
            HttpServletRequest request = (HttpServletRequest) req;
            String uri = request.getRequestURI();

            boolean esRecursoEstatico = uri.endsWith(".css") || uri.endsWith(".js")
                    || uri.endsWith(".png") || uri.endsWith(".jpg")
                    || uri.endsWith(".ico") || uri.endsWith(".woff2");

            if (!esRecursoEstatico) {
                HttpSession sesion = request.getSession(false);
                if (sesion != null && sesion.getAttribute("usuario") != null) {
                    if (request.getAttribute("notificaciones") == null) {
                        NotificacionServlet.cargarNotificacionesEnRequest(request, sesion);
                    }
                }
            }
        }

        chain.doFilter(req, res);
    }
}