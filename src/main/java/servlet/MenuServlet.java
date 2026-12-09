package servlet;

import dao.MovimientoDAO;
import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.MovimientoInventario;
import modelo.Producto;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/menu")
public class MenuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        ProductoDAO productoDAO = new ProductoDAO();
        MovimientoDAO movimientoDAO = new MovimientoDAO();

        List<Producto> productos = productoDAO.listarProductos();
        List<MovimientoInventario> movimientos = movimientoDAO.listarMovimientos();

        int totalProductos = productos.size();
        int totalEntradas = 0;
        int totalSalidas = 0;
        int stockBajo = 0;

        LocalDate hoy = LocalDate.now(ZoneId.systemDefault());
        int mesActual = hoy.getMonthValue();
        int anioActual = hoy.getYear();

        for (MovimientoInventario mov : movimientos) {
            if (mov.getFechaHora() != null) {
                LocalDate fechaMov = mov.getFechaHora().toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate();
                if (fechaMov.getMonthValue() == mesActual && fechaMov.getYear() == anioActual) {
                    if ("ENTRADA".equalsIgnoreCase(mov.getTipo())) {
                        totalEntradas += mov.getCantidad();
                    } else if ("SALIDA".equalsIgnoreCase(mov.getTipo())) {
                        totalSalidas += mov.getCantidad();
                    }
                }
            }
        }

        Map<String, Map> mapaMarcas = new LinkedHashMap<>();
        List listaStockBajo = new ArrayList<>();

        for (Producto p : productos) {
            int stockActual = p.getStockActual();
            int stockMinimo = p.getStockMinimo();
            boolean esStockBajo = (stockActual <= stockMinimo) || (stockActual == 0);

            if (esStockBajo) {
                stockBajo++;
                Map<String, Object> itemBajo = new LinkedHashMap<>();
                String marcaStr = p.getMarca() != null ? p.getMarca() : "";
                String modeloStr = p.getModelo() != null ? p.getModelo() : "";
                itemBajo.put("equipo", (marcaStr + " " + modeloStr).trim());
                itemBajo.put("stockActual", Integer.valueOf(stockActual));
                itemBajo.put("stockMinimo", Integer.valueOf(stockMinimo));
                listaStockBajo.add(itemBajo);
            }

            String marca = (p.getMarca() != null && !p.getMarca().trim().isEmpty())
                    ? p.getMarca().trim() : "Sin marca";

            Map filaMarca = mapaMarcas.get(marca);
            if (filaMarca == null) {
                filaMarca = new LinkedHashMap();
                filaMarca.put("marca", marca);
                filaMarca.put("productos", Integer.valueOf(0));
                filaMarca.put("unidades", Integer.valueOf(0));
                filaMarca.put("criticos", Integer.valueOf(0));
                mapaMarcas.put(marca, filaMarca);
            }

            int prodActual = ((Integer) filaMarca.get("productos")).intValue() + 1;
            int uniActual = ((Integer) filaMarca.get("unidades")).intValue() + stockActual;
            int critActual = ((Integer) filaMarca.get("criticos")).intValue();
            if (esStockBajo) {
                critActual++;
            }

            filaMarca.put("productos", Integer.valueOf(prodActual));
            filaMarca.put("unidades", Integer.valueOf(uniActual));
            filaMarca.put("criticos", Integer.valueOf(critActual));
        }

        List resumenMarcas = new ArrayList<>(mapaMarcas.values());

        request.setAttribute("totalProductos", Integer.valueOf(totalProductos));
        request.setAttribute("totalEntradas", Integer.valueOf(totalEntradas));
        request.setAttribute("totalSalidas", Integer.valueOf(totalSalidas));
        request.setAttribute("stockBajo", Integer.valueOf(stockBajo));
        request.setAttribute("resumenMarcas", resumenMarcas);
        request.setAttribute("listaStockBajo", listaStockBajo);

        request.getRequestDispatcher("/WEB-INF/vistas/menu.jsp")
                .forward(request, response);
    }
}