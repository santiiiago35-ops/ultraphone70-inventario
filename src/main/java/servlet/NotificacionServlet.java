package servlet;

import dao.ConfiguracionDAO;
import dao.MovimientoDAO;
import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.ConfiguracionUsuario;
import modelo.MovimientoInventario;
import modelo.Producto;
import modelo.Usuario;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/notificaciones")
public class NotificacionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        cargarNotificacionesEnRequest(request, sesion);

        request.getRequestDispatcher("/WEB-INF/vistas/notificaciones.jsp")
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

        String accion = request.getParameter("accion");
        if ("marcarLeidas".equals(accion)) {
            List todasIds = (List) sesion.getAttribute("notifIdsActuales");
            Set leidas = (Set) sesion.getAttribute("notifLeidasSet");
            if (leidas == null) {
                leidas = new HashSet();
            }
            if (todasIds != null) {
                leidas.addAll(todasIds);
            }
            sesion.setAttribute("notifLeidasSet", leidas);
            sesion.setAttribute("flashOk", "Todas las notificaciones fueron marcadas como leídas.");
        }

        String origen = request.getParameter("origen");
        if (origen != null && !origen.isBlank()) {
            response.sendRedirect(request.getContextPath() + origen);
        } else {
            response.sendRedirect(request.getContextPath() + "/notificaciones");
        }
    }

    public static void cargarNotificacionesEnRequest(HttpServletRequest request, HttpSession sesion) {
        ProductoDAO productoDAO = new ProductoDAO();
        MovimientoDAO movimientoDAO = new MovimientoDAO();
        ConfiguracionDAO configuracionDAO = new ConfiguracionDAO();

        Usuario usuarioActual = (Usuario) sesion.getAttribute("usuario");
        boolean mostrarStockBajo = true;
        boolean mostrarMovimientos = true;

        if (usuarioActual != null) {
            try {
                ConfiguracionUsuario cfg = configuracionDAO.obtenerPorUsuario(usuarioActual.getIdUsuario());
                if (cfg != null) {
                    mostrarStockBajo = cfg.isAlertaStock();
                    mostrarMovimientos = cfg.isResumenMovimientos();
                }
            } catch (Exception ignored) {
            }
        }

        List<Producto> productos = new ArrayList<>();
        try {
            List<Producto> listaProd = productoDAO.listarProductos();
            if (listaProd != null) {
                productos = listaProd;
            }
        } catch (Exception e) {
            System.err.println("Error al listar productos para notificaciones: " + e.getMessage());
        }

        List<MovimientoInventario> movimientos = new ArrayList<>();
        try {
            List<MovimientoInventario> listaMov = movimientoDAO.listarMovimientos();
            if (listaMov != null) {
                movimientos = listaMov;
            }
        } catch (Exception e) {
            System.err.println("Error al listar movimientos para notificaciones: " + e.getMessage());
        }

        Map<Integer, String> mapaNombresPorId = new HashMap<>();
        for (Producto p : productos) {
            int idCel = p.getIdCelular();
            String marca = p.getMarca() != null ? p.getMarca().trim() : "";
            String modelo = p.getModelo() != null ? p.getModelo().trim() : "";
            String nombreEquipo = (!marca.isEmpty() && !modelo.toLowerCase().startsWith(marca.toLowerCase()))
                    ? (marca + " " + modelo).trim()
                    : (!modelo.isEmpty() ? modelo : (!marca.isEmpty() ? marca : ("Producto #" + idCel)));
            if (idCel > 0) {
                mapaNombresPorId.put(Integer.valueOf(idCel), nombreEquipo);
            }
        }

        Set leidas = (Set) sesion.getAttribute("notifLeidasSet");
        if (leidas == null) {
            leidas = new HashSet();
            sesion.setAttribute("notifLeidasSet", leidas);
        }

        List notificaciones = new ArrayList();
        List idsActuales = new ArrayList();
        int sinLeer = 0;

        // 1. Notificaciones reales de Stock Crítico / Bajo
        if (mostrarStockBajo) {
            for (Producto p : productos) {
                int idCel = p.getIdCelular();
                int stockActual = p.getStockActual();
                int stockMinimo = p.getStockMinimo();

                if (stockActual <= stockMinimo || stockActual == 0) {
                    String idNotif = "STOCK_" + idCel + "_" + stockActual;
                    idsActuales.add(idNotif);
                    boolean esLeida = leidas.contains(idNotif);
                    if (!esLeida) {
                        sinLeer++;
                    }

                    String equipo = mapaNombresPorId.getOrDefault(Integer.valueOf(idCel), "Producto #" + idCel);
                    String unidadTxt = (stockActual == 1) ? "1 ud" : stockActual + " uds";

                    Map item = new LinkedHashMap();
                    item.put("id", idNotif);
                    item.put("tipo", "STOCK");
                    item.put("etiqueta", "Stock Crítico");
                    item.put("mensaje", "Stock bajo: " + equipo + " - " + unidadTxt);
                    item.put("tiempo", "Mínimo: " + stockMinimo);
                    item.put("leida", Boolean.valueOf(esLeida));
                    notificaciones.add(item);
                }
            }
        }

        // 2. Notificaciones reales de Entradas y Salidas recientes
        if (mostrarMovimientos) {
            LocalDateTime ahora = LocalDateTime.now();
            int limite = Math.min(movimientos.size(), 15);
            for (int i = 0; i < limite; i++) {
                MovimientoInventario m = movimientos.get(i);
                int idMov = m.getIdMovimiento();
                int idCelMov = m.getIdCelular();
                int cantidad = m.getCantidad();
                String tipoMov = m.getTipo() != null ? m.getTipo().trim() : "";
                String modeloProd = m.getModeloProducto() != null ? m.getModeloProducto().trim() : "";
                Date fechaHora = m.getFechaHora();

                String idNotif = "MOV_" + idMov;
                idsActuales.add(idNotif);
                boolean esLeida = leidas.contains(idNotif);
                if (!esLeida) {
                    sinLeer++;
                }

                String productoTexto = modeloProd;
                if (productoTexto.isEmpty() && idCelMov > 0 && mapaNombresPorId.containsKey(Integer.valueOf(idCelMov))) {
                    productoTexto = mapaNombresPorId.get(Integer.valueOf(idCelMov));
                }
                if (productoTexto.isEmpty()) {
                    productoTexto = idCelMov > 0 ? ("Producto #" + idCelMov) : "Producto";
                }

                boolean esEntrada = "ENTRADA".equalsIgnoreCase(tipoMov) || "INGRESO".equalsIgnoreCase(tipoMov);
                String signo = esEntrada ? "+" : "-";
                String prefijo = esEntrada ? "Ingreso: " : "Salida: ";

                String tiempoRelativo = "Hoy";
                if (fechaHora != null) {
                    LocalDateTime fechaMov = fechaHora.toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDateTime();
                    long minutos = Math.max(1, Duration.between(fechaMov, ahora).toMinutes());
                    if (minutos < 60) {
                        tiempoRelativo = "Hace " + minutos + " min";
                    } else if (minutos < 1440) {
                        tiempoRelativo = "Hace " + (minutos / 60) + " h";
                    } else {
                        tiempoRelativo = "Hace " + (minutos / 1440) + " d";
                    }
                }

                Map item = new LinkedHashMap();
                item.put("id", idNotif);
                item.put("tipo", esEntrada ? "ENTRADA" : "SALIDA");
                item.put("etiqueta", esEntrada ? "Entrada de mercancía" : "Salida reciente");
                item.put("mensaje", prefijo + signo + cantidad + " " + productoTexto);
                item.put("tiempo", tiempoRelativo);
                item.put("leida", Boolean.valueOf(esLeida));
                notificaciones.add(item);
            }
        }

        sesion.setAttribute("notifIdsActuales", idsActuales);
        sesion.setAttribute("notifSinLeerCount", Integer.valueOf(sinLeer));
        request.setAttribute("notificaciones", notificaciones);
        request.setAttribute("sinLeer", Integer.valueOf(sinLeer));
    }

    private static int invocarInt(Object obj, int defecto, String... metodos) {
        if (obj == null) return defecto;
        for (String nombreMetodo : metodos) {
            try {
                Method m = obj.getClass().getMethod(nombreMetodo);
                Object val = m.invoke(obj);
                if (val instanceof Number) {
                    return ((Number) val).intValue();
                }
            } catch (Exception ignored) {
            }
        }
        return defecto;
    }

    private static String invocarString(Object obj, String defecto, String... metodos) {
        if (obj == null) return defecto;
        for (String nombreMetodo : metodos) {
            try {
                Method m = obj.getClass().getMethod(nombreMetodo);
                Object val = m.invoke(obj);
                if (val != null) {
                    return val.toString();
                }
            } catch (Exception ignored) {
            }
        }
        return defecto;
    }

    private static Date invocarFecha(Object obj, String... metodos) {
        if (obj == null) return null;
        for (String nombreMetodo : metodos) {
            try {
                Method m = obj.getClass().getMethod(nombreMetodo);
                Object val = m.invoke(obj);
                if (val instanceof Date) {
                    return (Date) val;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}