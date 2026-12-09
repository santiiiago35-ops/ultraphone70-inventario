<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    String ctx = request.getContextPath();
    List resumenMarcas = (List) request.getAttribute("resumenMarcas");
    List listaStockBajo = (List) request.getAttribute("listaStockBajo");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Menú principal | UltraPhone70</title>
  <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
  <style>
    .stock-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px solid #E2E8F0;
      font-size: 14px;
    }
    .stock-row:last-child {
      border-bottom: none;
    }
    .badge-bajo {
      background: #FEF3C7;
      color: #B45309;
      padding: 3px 10px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 600;
    }
    .badge-ok {
      background: #DCFCE7;
      color: #15803D;
      padding: 3px 10px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 600;
    }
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
        <a href="<%= ctx %>/menu" class="nav-link active">Inicio</a>
        <a href="<%= ctx %>/productos" class="nav-link">Inventario</a>
        <a href="<%= ctx %>/entradas" class="nav-link">Registrar entrada</a>
        <a href="<%= ctx %>/salidas" class="nav-link">Registrar salida</a>
        <a href="<%= ctx %>/kardex" class="nav-link">Kardex</a>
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
          <span><%= session.getAttribute("usuarioNombre") != null ? session.getAttribute("usuarioNombre") : "Usuario" %></span>
          <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
        </div>
      </header>

      <main class="content">
        <div class="page-header">
          <h1>Menú principal</h1>
          <p>Vista general del inventario de UltraPhone70</p>
        </div>

        <section class="kpi-grid">
          <div class="kpi-card">
            <span>Total de productos</span>
            <strong>${totalProductos != null ? totalProductos : 0}</strong>
            <small>Referencias registradas</small>
          </div>
          <div class="kpi-card">
            <span>Entradas</span>
            <strong>${totalEntradas != null ? totalEntradas : 0}</strong>
            <small>Movimientos de ingreso del mes</small>
          </div>
          <div class="kpi-card">
            <span>Salidas</span>
            <strong>${totalSalidas != null ? totalSalidas : 0}</strong>
            <small>Movimientos de salida del mes</small>
          </div>
          <div class="kpi-card alerta">
            <span>Alertas de stock bajo</span>
            <strong>${stockBajo != null ? stockBajo : 0}</strong>
            <small>Productos por debajo del mínimo</small>
          </div>
        </section>

        <section class="grid-2">
          <div class="card-panel">
            <h3>Resumen del inventario</h3>
            <div class="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Marca</th>
                    <th>Productos</th>
                    <th>Unidades</th>
                    <th>Estado</th>
                  </tr>
                </thead>
                <tbody>
                  <%
                    if (resumenMarcas != null && !resumenMarcas.isEmpty()) {
                      for (int i = 0; i < resumenMarcas.size(); i++) {
                        Map fila = (Map) resumenMarcas.get(i);
                        int criticos = ((Integer) fila.get("criticos")).intValue();
                  %>
                    <tr>
                      <td><strong><%= fila.get("marca") %></strong></td>
                      <td><%= fila.get("productos") %></td>
                      <td><%= fila.get("unidades") %></td>
                      <td>
                        <% if (criticos > 0) { %>
                          <span class="badge-bajo"><%= criticos %> con stock bajo</span>
                        <% } else { %>
                          <span class="badge-ok">Normal</span>
                        <% } %>
                      </td>
                    </tr>
                  <%
                      }
                    } else {
                  %>
                    <tr>
                      <td colspan="4">No hay productos registrados en el inventario.</td>
                    </tr>
                  <%
                    }
                  %>
                </tbody>
              </table>
            </div>
          </div>

          <div class="card-panel">
            <h3>Stock bajo</h3>
            <p style="font-size: 13px; color: #64748B; margin-top: 0;">
              Revisa los equipos con pocas unidades disponibles en bodega.
            </p>
            <%
              if (listaStockBajo != null && !listaStockBajo.isEmpty()) {
                for (int i = 0; i < listaStockBajo.size(); i++) {
                  Map item = (Map) listaStockBajo.get(i);
            %>
              <div class="stock-row">
                <span><strong><%= item.get("equipo") %></strong></span>
                <span class="badge-bajo">
                  Stock: <%= item.get("stockActual") %> / Mín: <%= item.get("stockMinimo") %>
                </span>
              </div>
            <%
                }
              } else {
            %>
              <p style="font-size: 13px; color: #15803D; font-weight: 600;">
                Sin alertas de stock bajo por ahora.
              </p>
            <%
              }
            %>
          </div>
        </section>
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