<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.Usuario" %>
<%@ page import="modelo.MovimientoInventario" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>

<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");

    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    String rol = usuario.getNombreRol();
    String ctx = request.getContextPath();
    
    List<MovimientoInventario> listaMovimientos = (List<MovimientoInventario>) request.getAttribute("listaMovimientos");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Kardex | UltraPhone70</title>
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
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
                <a href="<%= ctx %>/kardex" class="nav-link active">Kardex</a>
                <a href="<%= ctx %>/reportes" class="nav-link">Reportes</a>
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
                    <h1>Kardex - Historial de Movimientos</h1>
                    <p>Consulta el historial de entradas, salidas y saldo de productos</p>
                </div>

                <section class="kpi-grid">
                    <div class="kpi-card">
                        <span>Entradas</span>
                        <strong>${totalEntradasKardex != null ? totalEntradasKardex : 0}</strong>
                        <small>Unidades ingresadas</small>
                    </div>
                    <div class="kpi-card">
                        <span>Salidas</span>
                        <strong>${totalSalidasKardex != null ? totalSalidasKardex : 0}</strong>
                        <small>Unidades retiradas</small>
                    </div>
                    <div class="kpi-card">
                        <span>Saldo actual</span>
                        <strong>${saldoKardex != null ? saldoKardex : 0}</strong>
                        <small>Unidades disponibles</small>
                    </div>
                    <div class="kpi-card">
                        <span>Registros</span>
                        <strong>${totalRegistrosKardex != null ? totalRegistrosKardex : 0}</strong>
                        <small>Movimientos en consulta</small>
                    </div>
                </section>

                <div class="card-panel">
                    <h3>Consulta de Kardex</h3>
                    <form method="get" action="<%= ctx %>/kardex" class="filters-row">
                        <input type="text" name="producto" class="input-control" style="flex:1; min-width:200px;"
                               placeholder="Producto o referencia..." value="${param.producto}">
                        <input type="date" name="desde" class="input-control" value="${param.desde}">
                        <input type="date" name="hasta" class="input-control" value="${param.hasta}">
                        <button type="submit" class="btn-primary">Consultar</button>
                    </form>

                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Fecha</th>
                                    <th>Tipo</th>
                                    <th>Producto</th>
                                    <th>Cantidad</th>
                                    <th>Detalle / Destino</th>
                                    <th>Observaciones</th>
                                    <th>Usuario</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (listaMovimientos != null && !listaMovimientos.isEmpty()) {
                                        for (MovimientoInventario m : listaMovimientos) {
                                            String fechaStr = m.getFechaHora() != null ? sdf.format(m.getFechaHora()) : "";
                                            String tipo = m.getTipo() != null ? m.getTipo() : "";
                                            String badgeClass = "ENTRADA".equals(tipo) ? "color: #16A34A; font-weight:600;" : "color: #DC2626; font-weight:600;";
                                            String productoInfo = (m.getModeloProducto() != null ? m.getModeloProducto() : "") + (m.getImeiProducto() != null ? " (IMEI: " + m.getImeiProducto() + ")" : "");
                                            String detalle = "";
                                            if ("ENTRADA".equals(tipo)) {
                                                detalle = "Prov: " + (m.getProveedor() != null ? m.getProveedor() : "-") + " | Bodega: " + (m.getBodega() != null ? m.getBodega() : "-");
                                            } else {
                                                detalle = "Motivo: " + (m.getMotivo() != null ? m.getMotivo() : "-") + " | Canal: " + (m.getCanal() != null ? m.getCanal() : "-");
                                            }
                                %>
                                <tr>
                                    <td><%= fechaStr %></td>
                                    <td><span style="<%= badgeClass %>"><%= tipo %></span></td>
                                    <td><%= productoInfo %></td>
                                    <td><strong><%= m.getCantidad() %></strong></td>
                                    <td><%= detalle %></td>
                                    <td><%= m.getObservaciones() != null ? m.getObservaciones() : "" %></td>
                                    <td><%= m.getNombreUsuario() != null ? m.getNombreUsuario() : "" %></td>
                                </tr>
                                <%
                                        }
                                    } else {
                                %>
                                <tr>
                                    <td colspan="7" style="text-align: center; color: #64748B; padding: 20px;">No se encontraron movimientos registrados en el Kardex.</td>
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