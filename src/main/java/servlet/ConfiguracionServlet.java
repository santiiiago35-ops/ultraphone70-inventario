package servlet;

import dao.ConfiguracionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.ConfiguracionUsuario;
import modelo.Usuario;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@WebServlet("/configuracion")
public class ConfiguracionServlet extends HttpServlet {

    private final ConfiguracionDAO configuracionDAO = new ConfiguracionDAO();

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
        ConfiguracionUsuario cfg = configuracionDAO.obtenerPorUsuario(actual.getIdUsuario());

        sesion.setAttribute("cfgNotifCorreo", Boolean.valueOf(cfg.isNotifCorreo()));
        sesion.setAttribute("cfgAlertaStock", Boolean.valueOf(cfg.isAlertaStock()));
        sesion.setAttribute("cfgResumenMov", Boolean.valueOf(cfg.isResumenMovimientos()));
        sesion.setAttribute("cfgTema", cfg.getTema());
        sesion.setAttribute("cfgIdioma", cfg.getIdioma());

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
        String fechaHoy = LocalDate.now().format(fmt);
        String bdNombre = configuracionDAO.obtenerNombreBaseDatos();

        request.setAttribute("fechaActualCfg", fechaHoy);
        request.setAttribute("sysVersion", "UltraPhone70 v2.4.1");
        request.setAttribute("sysBaseDatos", bdNombre);
        request.setAttribute("sysUltimaActualizacion", "7 de diciembre de 2026");
        request.setAttribute("sysLicencia", "Empresarial · 25 usuarios");

        request.getRequestDispatcher("/WEB-INF/vistas/configuracion.jsp")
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

        boolean notifCorreo = request.getParameter("notifCorreo") != null;
        boolean alertaStock = request.getParameter("alertaStock") != null;
        boolean resumenMov = request.getParameter("resumenMov") != null;

        String tema = request.getParameter("tema");
        if (tema == null || (!"Claro".equals(tema) && !"Oscuro".equals(tema) && !"Sistema".equals(tema))) {
            tema = "Claro";
        }

        String idioma = request.getParameter("idioma");
        if (idioma == null || (!"Español".equals(idioma) && !"English".equals(idioma))) {
            idioma = "Español";
        }

        ConfiguracionUsuario cfg = new ConfiguracionUsuario();
        cfg.setIdUsuario(actual.getIdUsuario());
        cfg.setNotifCorreo(notifCorreo);
        cfg.setAlertaStock(alertaStock);
        cfg.setResumenMovimientos(resumenMov);
        cfg.setTema(tema);
        cfg.setIdioma(idioma);

        boolean guardado = configuracionDAO.guardarConfiguracion(cfg);

        if (guardado) {
            sesion.setAttribute("cfgNotifCorreo", Boolean.valueOf(notifCorreo));
            sesion.setAttribute("cfgAlertaStock", Boolean.valueOf(alertaStock));
            sesion.setAttribute("cfgResumenMov", Boolean.valueOf(resumenMov));
            sesion.setAttribute("cfgTema", tema);
            sesion.setAttribute("cfgIdioma", idioma);
            sesion.setAttribute("flashOk", "Configuración guardada en la base de datos.");
        } else {
            sesion.setAttribute("flashError", "No fue posible guardar la configuración en la base de datos.");
        }

        response.sendRedirect(request.getContextPath() + "/configuracion");
    }
}