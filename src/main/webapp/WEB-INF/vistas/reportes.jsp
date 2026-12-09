<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.Usuario" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>

<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    String rol = usuario.getNombreRol();
    String ctx = request.getContextPath();

    String periodo = (String) request.getAttribute("periodo");
    if (periodo == null) periodo = "mensual";

    Map<?, ?> kpis = (Map<?, ?>) request.getAttribute("kpis");
    List<?> stockCritico = (List<?>) request.getAttribute("stockCritico");
    List<?> masVendidos = (List<?>) request.getAttribute("masVendidos");
    List<?> porMarca = (List<?>) request.getAttribute("porMarca");

    int totalEntradas = (kpis != null && kpis.get("totalEntradas") != null) ? ((Number) kpis.get("totalEntradas")).intValue() : 0;
    int totalSalidas = (kpis != null && kpis.get("totalSalidas") != null) ? ((Number) kpis.get("totalSalidas")).intValue() : 0;
    double valorInventario = (kpis != null && kpis.get("valorInventario") != null) ? ((Number) kpis.get("valorInventario")).doubleValue() : 0.0;
    double rotacion = (kpis != null && kpis.get("rotacion") != null) ? ((Number) kpis.get("rotacion")).doubleValue() : 0.0;
    int totalStock = (kpis != null && kpis.get("totalStock") != null) ? ((Number) kpis.get("totalStock")).intValue() : 0;

    NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
    moneda.setMaximumFractionDigits(0);
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reportes y Estadísticas | UltraPhone70</title>
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
    <style>
        .periodo-bar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 20px; }
        .periodo-tabs { display: flex; gap: 8px; flex-wrap: wrap; }
        .tab-btn { padding: 8px 16px; border-radius: 8px; text-decoration: none; font-weight: 600; font-size: 14px; border: 1px solid #CBD5E1; color: #334155; background: #FFFFFF; }
        .tab-btn.active { background: #0F172A; color: #FFFFFF; border-color: #0F172A; }
        .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 16px; margin-bottom: 20px; }
        .kpi-card { background: #FFFFFF; border-radius: 12px; padding: 18px; border: 1px solid #E2E8F0; }
        .kpi-value { font-size: 26px; font-weight: 700; margin-bottom: 4px; }
        .kpi-label { font-size: 14px; font-weight: 600; color: #1E293B; }
        .kpi-sub { font-size: 12px; color: #64748B; }
        .charts-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 20px; margin-bottom: 20px; }
        .bar-row { margin-bottom: 12px; }
        .bar-header { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 4px; color: #334155; }
        .bar-track { width: 100%; height: 10px; background: #E2E8F0; border-radius: 6px; overflow: hidden; }
        .bar-fill { height: 100%; background: #0284C7; border-radius: 6px; }
        .badge-critico { background: #FEE2E2; color: #DC2626; padding: 4px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; }
        .table-responsive { width: 100%; overflow-x: auto; }
        table.report-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        table.report-table th, table.report-table td { padding: 12px; text-align: left; border-bottom: 1px solid #E2E8F0; font-size: 14px; }
        table.report-table th { color: #64748B; font-size: 12px; text-transform: uppercase; }
    </style>
</head>
<body>

    <div class="app">
        <aside class="sidebar" id="sidebar">
            <div class="brand">
                <h2>UltraPhone70</h2>
                <span>Control de Inventarios</span>
            </div>
            <nav class="nav-menu">
                <a href="<%= ctx %>/menu" class="nav-link">Inicio</a>
                <a href="<%= ctx %>/productos" class="nav-link">Inventario</a>
                <a href="<%= ctx %>/entradas" class="nav-link">Registrar entrada</a>
                <a href="<%= ctx %>/salidas" class="nav-link">Registrar salida</a>
                <a href="<%= ctx %>/kardex" class="nav-link">Kardex</a>
                <a href="<%= ctx %>/reportes" class="nav-link active">Reportes</a>
                <a href="<%= ctx %>/usuarios" class="nav-link">Gestión de usuarios</a>
                <a href="<%= ctx %>/perfil" class="nav-link">Perfil</a>
                <a href="<%= ctx %>/configuracion" class="nav-link">Configuración</a>
                <a href="<%= ctx %>/notificaciones" class="nav-link">Notificaciones</a>
            </nav>
        </aside>

        <div class="main-area">
            <header class="topbar">
                <button type="button" class="menu-toggle" onclick="toggleSidebar()">Menú</button>
                <span class="topbar-title">Sistema de control de inventarios</span>
                <div class="topbar-right">
                    <%@ include file="campana_notificaciones.jspf" %>
                    <span><strong><%= usuario.getNombre() %></strong> (<%= rol %>)</span>
                    <a href="<%= ctx %>/menu" class="btn-secondary">Menú principal</a>
                    <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
                </div>
            </header>

            <main class="content">
                <div class="page-header">
                    <h1>Reportes y Estadísticas</h1>
                    <p>Comportamiento del inventario, rotación y alertas de stock crítico — UltraPhone70</p>
                </div>

                <div class="periodo-bar">
                    <div class="periodo-tabs">
                        <a href="<%= ctx %>/reportes?periodo=semanal" class="tab-btn <%= "semanal".equals(periodo) ? "active" : "" %>">Semanal</a>
                        <a href="<%= ctx %>/reportes?periodo=mensual" class="tab-btn <%= "mensual".equals(periodo) ? "active" : "" %>">Mensual</a>
                        <a href="<%= ctx %>/reportes?periodo=trimestral" class="tab-btn <%= "trimestral".equals(periodo) ? "active" : "" %>">Trimestral</a>
                        <a href="<%= ctx %>/reportes?periodo=anual" class="tab-btn <%= "anual".equals(periodo) ? "active" : "" %>">Anual</a>
                    </div>
                    <a href="<%= ctx %>/reportes?periodo=<%= periodo %>&accion=exportar" class="btn-secondary">Exportar Reporte (CSV)</a>
                </div>

                <div class="kpi-grid">
                    <div class="kpi-card">
                        <div class="kpi-value" style="color: #16A34A;"><%= totalEntradas %></div>
                        <div class="kpi-label">Total Entradas</div>
                        <div class="kpi-sub">Periodo <%= periodo %></div>
                    </div>
                    <div class="kpi-card">
                        <div class="kpi-value" style="color: #0284C7;"><%= totalSalidas %></div>
                        <div class="kpi-label">Total Salidas</div>
                        <div class="kpi-sub">Periodo <%= periodo %></div>
                    </div>
                    <div class="kpi-card">
                        <div class="kpi-value" style="color: #0F172A;"><%= moneda.format(valorInventario) %></div>
                        <div class="kpi-label">Valor Inventario</div>
                        <div class="kpi-sub">Valorización actual (<%= totalStock %> uds)</div>
                    </div>
                    <div class="kpi-card">
                        <div class="kpi-value" style="color: #7C3AED;"><%= rotacion %>x</div>
                        <div class="kpi-label">Rotación Stock</div>
                        <div class="kpi-sub">Índice del periodo</div>
                    </div>
                </div>

                <div class="charts-grid">
                    <div class="card-panel">
                        <h3>Productos más Vendidos</h3>
                        <p style="color:#64748B; font-size:13px; margin-top:-6px;">Unidades vendidas — periodo <%= periodo %></p>
                        <%
                            if (masVendidos != null && !masVendidos.isEmpty()) {
                                int maxVendido = 1;
                                for (Object obj : masVendidos) {
                                    Map<?, ?> item = (Map<?, ?>) obj;
                                    int u = ((Number) item.get("unidades")).intValue();
                                    if (u > maxVendido) maxVendido = u;
                                }
                                for (Object obj : masVendidos) {
                                    Map<?, ?> item = (Map<?, ?>) obj;
                                    int u = ((Number) item.get("unidades")).intValue();
                                    int pct = (int) Math.round((u * 100.0) / maxVendido);
                        %>
                            <div class="bar-row">
                                <div class="bar-header">
                                    <span><%= item.get("producto") %></span>
                                    <strong><%= u %> uds</strong>
                                </div>
                                <div class="bar-track">
                                    <div class="bar-fill" style="width: <%= pct %>%;"></div>
                                </div>
                            </div>
                        <%      }
                            } else { %>
                            <p style="color:#64748B;">No hay salidas registradas en este periodo.</p>
                        <% } %>
                    </div>

                    <div class="card-panel">
                        <h3>Distribución por Marca</h3>
                        <p style="color:#64748B; font-size:13px; margin-top:-6px;">Participación sobre el stock actual</p>
                        <%
                            if (porMarca != null && !porMarca.isEmpty() && totalStock > 0) {
                                for (Object obj : porMarca) {
                                    Map<?, ?> item = (Map<?, ?>) obj;
                                    int cant = ((Number) item.get("total")).intValue();
                                    int pct = (int) Math.round((cant * 100.0) / totalStock);
                        %>
                            <div class="bar-row">
                                <div class="bar-header">
                                    <span><%= item.get("marca") %></span>
                                    <strong><%= pct %>% (<%= cant %> uds)</strong>
                                </div>
                                <div class="bar-track">
                                    <div class="bar-fill" style="width: <%= pct %>%; background:#0F172A;"></div>
                                </div>
                            </div>
                        <%      }
                            } else { %>
                            <p style="color:#64748B;">Aún no hay existencias registradas por marca.</p>
                        <% } %>
                    </div>
                </div>

                <div class="card-panel">
                    <h3>Análisis de Stock Crítico</h3>
                    <div class="table-responsive">
                        <table class="report-table">
                            <thead>
                                <tr>
                                    <th>Producto</th>
                                    <th>Stock Actual</th>
                                    <th>Mínimo</th>
                                    <th>Déficit</th>
                                    <th>Estado</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (stockCritico != null && !stockCritico.isEmpty()) {
                                    for (Object obj : stockCritico) {
                                        Map<?, ?> item = (Map<?, ?>) obj; %>
                                    <tr>
                                        <td><strong><%= item.get("producto") %></strong></td>
                                        <td style="color:#DC2626; font-weight:700;"><%= item.get("stockActual") %></td>
                                        <td><%= item.get("stockMinimo") %></td>
                                        <td style="color:#D97706; font-weight:600;"><%= item.get("deficit") %></td>
                                        <td><span class="badge-critico"><%= item.get("estado") %></span></td>
                                    </tr>
                                <%  }
                                } else { %>
                                    <tr>
                                        <td colspan="5" style="color:#16A34A; font-weight:600;">
                                            Todos los productos tienen stock por encima del mínimo establecido.
                                        </td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </main>
        </div>
    </div>

    <script>
        function toggleSidebar() {
            document.getElementById("sidebar").classList.toggle("open");
        }
    </script>

</body>
</html>