<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="modelo.Usuario" %>
<%
    String ctx = request.getContextPath();
    Usuario sesionUsuario = (Usuario) session.getAttribute("usuario");
    if (sesionUsuario == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    String flashOk = (String) session.getAttribute("flashOk");
    if (flashOk != null) session.removeAttribute("flashOk");

    List notificaciones = (List) request.getAttribute("notificaciones");
    Integer sinLeerObj = (Integer) request.getAttribute("sinLeer");
    int sinLeer = (sinLeerObj != null) ? sinLeerObj.intValue() : 0;

    String nombreTop = (String) session.getAttribute("nombre");
    if (nombreTop == null || nombreTop.isBlank()) {
        nombreTop = sesionUsuario.getNombre() != null ? sesionUsuario.getNombre() : "Usuario";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Notificaciones | UltraPhone70</title>
  <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
  <style>
    .notif-banner {
      background: #0F172A;
      color: #FFFFFF;
      border-radius: 14px;
      padding: 18px 22px;
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
      align-items: center;
      gap: 12px;
      margin-bottom: 18px;
    }
    .notif-banner h1 {
      margin: 0;
      font-size: 22px;
      color: #FFFFFF;
    }
    .notif-banner span {
      font-size: 13px;
      color: #94A3B8;
    }
    .btn-read-all {
      background: #1E293B;
      color: #FFFFFF;
      border: 1px solid #334155;
      padding: 8px 14px;
      border-radius: 999px;
      font-size: 13px;
      font-weight: 600;
      cursor: pointer;
    }
    .btn-read-all:hover {
      background: #334155;
    }
    .notif-subbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      font-size: 13px;
    }
    .notif-subbar strong {
      color: #0F172A;
      font-size: 14px;
    }
    .unread-dot {
      color: #475569;
      font-weight: 600;
    }
    .unread-dot::before {
      content: "• ";
      color: #2563EB;
      font-weight: 900;
    }
    .notif-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .notif-card {
      background: #FFFFFF;
      border: 1px solid #E2E8F0;
      border-radius: 14px;
      padding: 14px 18px;
      display: flex;
      align-items: center;
      gap: 14px;
      box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
    }
    .notif-card.unread {
      border-left: 4px solid #1E3A8A;
    }
    .notif-icon {
      width: 40px;
      height: 40px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 700;
      font-size: 16px;
      flex-shrink: 0;
    }
    .icon-stock { background: #FFEDD5; color: #C2410C; }
    .icon-entrada { background: #DCFCE7; color: #15803D; }
    .icon-salida { background: #DBEAFE; color: #1D4ED8; }
    .notif-body {
      flex: 1;
      min-width: 0;
    }
    .notif-top-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 8px;
      margin-bottom: 5px;
    }
    .pill-tag {
      display: inline-block;
      padding: 2px 10px;
      border-radius: 999px;
      font-size: 11px;
      font-weight: 700;
    }
    .pill-stock { background: #FFEDD5; color: #C2410C; }
    .pill-entrada { background: #DCFCE7; color: #15803D; }
    .pill-salida { background: #DBEAFE; color: #1D4ED8; }
    .notif-time {
      font-size: 11px;
      color: #94A3B8;
      white-space: nowrap;
    }
    .notif-msg {
      font-size: 14px;
      font-weight: 600;
      color: #0F172A;
      margin: 0;
    }
    .alert-ok {
      background: #DCFCE7;
      color: #166534;
      border: 1px solid #86EFAC;
      padding: 10px 14px;
      border-radius: 10px;
      margin-bottom: 14px;
      font-size: 13px;
      font-weight: 600;
    }
    .bell-wrap {
      position: relative;
      display: inline-flex;
      align-items: center;
    }
    .bell-btn {
      position: relative;
      background: #F1F5F9;
      border: 1px solid #CBD5E1;
      border-radius: 999px;
      width: 36px;
      height: 36px;
      cursor: pointer;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
    }
    .bell-badge {
      position: absolute;
      top: -2px;
      right: -2px;
      width: 10px;
      height: 10px;
      background: #EF4444;
      border-radius: 50%;
      border: 2px solid #FFFFFF;
    }
    .bell-popover {
      display: none;
      position: absolute;
      right: 0;
      top: 44px;
      width: 320px;
      background: #FFFFFF;
      border: 1px solid #E2E8F0;
      border-radius: 14px;
      box-shadow: 0 12px 28px rgba(15, 23, 42, 0.14);
      z-index: 50;
      overflow: hidden;
    }
    .bell-popover.open {
      display: block;
    }
    .pop-head {
      padding: 12px 16px;
      border-bottom: 1px solid #F1F5F9;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .pop-pill {
      background: #FEE2E2;
      color: #DC2626;
      font-size: 11px;
      font-weight: 700;
      padding: 2px 8px;
      border-radius: 999px;
    }
    .pop-item {
      padding: 11px 16px;
      border-bottom: 1px solid #F8FAFC;
      font-size: 13px;
    }
    .pop-item:last-child {
      border-bottom: none;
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
        <a href="<%= ctx %>/menu" class="nav-link">Inicio</a>
        <a href="<%= ctx %>/productos" class="nav-link">Inventario</a>
        <a href="<%= ctx %>/entradas" class="nav-link">Registrar entrada</a>
        <a href="<%= ctx %>/salidas" class="nav-link">Registrar salida</a>
        <a href="<%= ctx %>/kardex" class="nav-link">Kardex</a>
        <a href="<%= ctx %>/reportes" class="nav-link">Reportes</a>
        <a href="<%= ctx %>/usuarios" class="nav-link">Gestión de usuarios</a>
        <a href="<%= ctx %>/perfil" class="nav-link">Mi perfil</a>
        <a href="<%= ctx %>/configuracion" class="nav-link">Configuración</a>
        <a href="<%= ctx %>/notificaciones" class="nav-link active">Notificaciones</a>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <button type="button" class="menu-toggle" onclick="toggleSidebar()">Menú</button>
        <span class="topbar-title">Sistema de control de inventarios</span>
        <div class="topbar-right">
          <div class="bell-wrap">
            <button type="button" class="bell-btn" onclick="toggleBell()" title="Notificaciones">
              &#128276;
              <% if (sinLeer > 0) { %>
                <span class="bell-badge"></span>
              <% } %>
            </button>
            <div class="bell-popover" id="bellPopover">
              <div class="pop-head">
                <strong style="font-size:14px; color:#0F172A;">Notificaciones</strong>
                <span class="pop-pill"><%= sinLeer %> nuevas</span>
              </div>
              <%
                if (notificaciones != null && !notificaciones.isEmpty()) {
                  int maxPop = Math.min(notificaciones.size(), 3);
                  for (int i = 0; i < maxPop; i++) {
                    Map n = (Map) notificaciones.get(i);
              %>
                <div class="pop-item">
                  <div style="font-weight:600; color:#0F172A;"><%= n.get("mensaje") %></div>
                  <div style="font-size:11px; color:#94A3B8; margin-top:2px;"><%= n.get("tiempo") %></div>
                </div>
              <%
                  }
                } else {
              %>
                <div class="pop-item" style="color:#64748B;">Sin alertas pendientes.</div>
              <% } %>
            </div>
          </div>
          <span><%= nombreTop %></span>
          <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
        </div>
      </header>

      <main class="content">
        <% if (flashOk != null) { %>
          <div class="alert-ok"><%= flashOk %></div>
        <% } %>

        <div class="notif-banner">
          <div>
            <h1>Notificaciones</h1>
            <span>UltraPhone70 · Alertas de stock y movimientos recientes</span>
          </div>
          <form method="post" action="<%= ctx %>/notificaciones" style="margin:0;">
            <input type="hidden" name="accion" value="marcarLeidas">
            <button type="submit" class="btn-read-all">&#10003; Marcar como leídas</button>
          </form>
        </div>

        <div class="notif-subbar">
          <strong>Hoy</strong>
          <span class="unread-dot"><%= sinLeer %> sin leer</span>
        </div>

        <div class="notif-list">
          <%
            if (notificaciones != null && !notificaciones.isEmpty()) {
              for (int i = 0; i < notificaciones.size(); i++) {
                Map item = (Map) notificaciones.get(i);
                String tipo = (String) item.get("tipo");
                boolean leida = Boolean.TRUE.equals(item.get("leida"));

                String iconClass = "icon-stock";
                String pillClass = "pill-stock";
                String simbolo = "&#9888;";
                if ("ENTRADA".equals(tipo)) {
                  iconClass = "icon-entrada";
                  pillClass = "pill-entrada";
                  simbolo = "&#43;";
                } else if ("SALIDA".equals(tipo)) {
                  iconClass = "icon-salida";
                  pillClass = "pill-salida";
                  simbolo = "&#8722;";
                }
          %>
            <div class="notif-card <%= leida ? "" : "unread" %>">
              <div class="notif-icon <%= iconClass %>"><%= simbolo %></div>
              <div class="notif-body">
                <div class="notif-top-row">
                  <span class="pill-tag <%= pillClass %>"><%= item.get("etiqueta") %></span>
                  <span class="notif-time"><%= item.get("tiempo") %></span>
                </div>
                <p class="notif-msg"><%= item.get("mensaje") %></p>
              </div>
            </div>
          <%
              }
            } else {
          %>
            <div class="card-panel">
              <p style="margin:0; color:#64748B;">No hay notificaciones registradas en este momento.</p>
            </div>
          <%
            }
          %>
        </div>
      </main>
    </div>
  </div>

  <script>
    function toggleSidebar() {
      document.getElementById("sidebar").classList.toggle("open");
    }
    function toggleBell() {
      document.getElementById("bellPopover").classList.toggle("open");
    }
    document.addEventListener("click", function(e) {
      var wrap = document.querySelector(".bell-wrap");
      var pop = document.getElementById("bellPopover");
      if (wrap && pop && !wrap.contains(e.target)) {
        pop.classList.remove("open");
      }
    });
  </script>
</body>
</html>