package servlet;

import dao.ReporteDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Usuario;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private final ReporteDAO reporteDAO = new ReporteDAO();

    private boolean puedeConsultar(String rol) {
        return "Administrador".equals(rol)
                || "Empleado".equals(rol)
                || "Consulta".equals(rol);
    }

    private int resolverDias(String periodo) {
        if ("semanal".equalsIgnoreCase(periodo)) return 7;
        if ("trimestral".equalsIgnoreCase(periodo)) return 90;
        if ("anual".equalsIgnoreCase(periodo)) return 365;
        return 30;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        String rol = usuario.getNombreRol();
        if (!puedeConsultar(rol)) {
            response.sendRedirect(request.getContextPath() + "/menu");
            return;
        }

        String periodo = request.getParameter("periodo");
        if (periodo == null || periodo.trim().isEmpty()) {
            periodo = "mensual";
        }
        int dias = resolverDias(periodo);

        String accion = request.getParameter("accion");
        if ("exportar".equalsIgnoreCase(accion)) {
            exportarCSV(response, periodo, dias);
            return;
        }

        Map<String, Object> kpis = reporteDAO.obtenerResumenKPI(dias);
        List<Map<String, Object>> stockCritico = reporteDAO.listarStockCritico();
        List<Map<String, Object>> masVendidos = reporteDAO.listarProductosMasVendidos(dias);
        List<Map<String, Object>> porMarca = reporteDAO.listarDistribucionPorMarca();

        request.setAttribute("periodo", periodo.toLowerCase());
        request.setAttribute("kpis", kpis);
        request.setAttribute("stockCritico", stockCritico);
        request.setAttribute("masVendidos", masVendidos);
        request.setAttribute("porMarca", porMarca);

        request.getRequestDispatcher("/WEB-INF/vistas/reportes.jsp")
                .forward(request, response);
    }

    private void exportarCSV(HttpServletResponse response, String periodo, int dias) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_ultraphone70_" + periodo + ".csv");

        Map<String, Object> kpis = reporteDAO.obtenerResumenKPI(dias);
        List<Map<String, Object>> stockCritico = reporteDAO.listarStockCritico();

        try (PrintWriter out = response.getWriter()) {
            out.println("REPORTE DE INVENTARIO ULTRAPHONE70 - PERIODO: " + periodo.toUpperCase());
            out.println("Total Entradas;Total Salidas;Valor Inventario;Rotacion Stock");
            out.println(kpis.get("totalEntradas") + ";" + kpis.get("totalSalidas") + ";"
                    + kpis.get("valorInventario") + ";" + kpis.get("rotacion") + "x");
            out.println();
            out.println("ANALISIS DE STOCK CRITICO");
            out.println("Producto;Stock Actual;Stock Minimo;Deficit;Estado");
            for (Map<String, Object> item : stockCritico) {
                out.println(item.get("producto") + ";" + item.get("stockActual") + ";"
                        + item.get("stockMinimo") + ";" + item.get("deficit") + ";" + item.get("estado"));
            }
        }
    }
}