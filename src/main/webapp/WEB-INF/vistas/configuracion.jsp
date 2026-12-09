<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="modelo.Usuario" %>
<%
    String ctx = request.getContextPath();
    Usuario sesionUsuario = (Usuario) session.getAttribute("usuario");
    if (sesionUsuario == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    String flashOk = (String) session.getAttribute("flashOk");
    String flashError = (String) session.getAttribute("flashError");
    if (flashOk != null) session.removeAttribute("flashOk");
    if (flashError != null) session.removeAttribute("flashError");

    String nombreTop = (String) session.getAttribute("nombre");
    if (nombreTop == null || nombreTop.isBlank()) {
        nombreTop = sesionUsuario.getNombre() != null ? sesionUsuario.getNombre() : "Usuario";
    }

    boolean notifCorreo = Boolean.TRUE.equals(session.getAttribute("cfgNotifCorreo"));
    boolean alertaStock = session.getAttribute("cfgAlertaStock") == null
            || Boolean.TRUE.equals(session.getAttribute("cfgAlertaStock"));
    boolean resumenMov = Boolean.TRUE.equals(session.getAttribute("cfgResumenMov"));

    String temaActual = (String) session.getAttribute("cfgTema");
    if (temaActual == null || temaActual.isBlank()) temaActual = "Claro";

    String idiomaActual = (String) session.getAttribute("cfgIdioma");
    if (idiomaActual == null || idiomaActual.isBlank()) idiomaActual = "Español";

    String fechaActualCfg = (String) request.getAttribute("fechaActualCfg");
    if (fechaActualCfg == null) fechaActualCfg = "";

    String sysVersion = (String) request.getAttribute("sysVersion");
    String sysBaseDatos = (String) request.getAttribute("sysBaseDatos");
    String sysUltimaActualizacion = (String) request.getAttribute("sysUltimaActualizacion");
    String sysLicencia = (String) request.getAttribute("sysLicencia");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Configuración | UltraPhone70</title>
  <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
  <style>
    .alert-ok {
      background: #DCFCE7;
      color: #166534;
      border: 1px solid #86EFAC;
      padding: 12px 16px;
      border-radius: 10px;
      margin-bottom: 16px;
      font-size: 14px;
      font-weight: 600;
    }
    .alert-err {
      background: #FEE2E2;
      color: #991B1B;
      border: 1px solid #FCA5A5;
      padding: 12px 16px;
      border-radius: 10px;
      margin-bottom: 16px;
      font-size: 14px;
      font-weight: 600;
    }
    .cfg-section {
      margin-bottom: 18px;
    }
    .cfg-sub {
      font-size: 12px;
      color: #64748B;
      margin-top: -8px;
      margin-bottom: 14px;
    }
    .cfg-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 16px;
      padding: 12px 0;
      border-bottom: 1px solid #F1F5F9;
    }
    .cfg-row:last-child {
      border-bottom: none;
    }
    .cfg-row strong {
      display: block;
      font-size: 14px;
      color: #0F172A;
    }
    .cfg-row small {
      display: block;
      font-size: 12px;
      color: #64748B;
      margin-top: 2px;
    }
    .switch {
      position: relative;
      display: inline-block;
      width: 44px;
      height: 24px;
      flex-shrink: 0;
    }
    .switch input {
      opacity: 0;
      width: 0;
      height: 0;
    }
    .slider {
      position: absolute;
      cursor: pointer;
      inset: 0;
      background-color: #CBD5E1;
      transition: 0.2s;
      border-radius: 999px;
    }
    .slider:before {
      position: absolute;
      content: "";
      height: 18px;
      width: 18px;
      left: 3px;
      bottom: 3px;
      background-color: #FFFFFF;
      transition: 0.2s;
      border-radius: 50%;
    }
    .switch input:checked + .slider {
      background-color: #1E3A8A;
    }
    .switch input:checked + .slider:before {
      transform: translateX(20px);
    }
    .cfg-label-caps {
      font-size: 11px;
      font-weight: 700;
      letter-spacing: 0.04em;
      color: #64748B;
      text-transform: uppercase;
      margin-bottom: 8px;
      display: block;
    }
    .tema-group {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 14px;
    }
    .tema-pill {
      position: relative;
      cursor: pointer;
    }
    .tema-pill input {
      position: absolute;
      opacity: 0;
    }
    .tema-pill span {
      display: inline-block;
      padding: 7px 14px;
      border-radius: 999px;
      border: 1px solid #CBD5E1;
      font-size: 13px;
      font-weight: 600;
      color: #334155;
      background: #FFFFFF;
      transition: 0.15s;
    }
    .tema-pill input:checked + span {
      background: #1E3A8A;
      color: #FFFFFF;
      border-color: #1E3A8A;
    }
    .idioma-select {
      width: 100%;
      max-width: 340px;
      padding: 9px 12px;
      border: 1px solid #CBD5E1;
      border-radius: 8px;
      font-size: 14px;
      background: #FFFFFF;
      color: #0F172A;
    }
    .info-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 11px 0;
      border-bottom: 1px solid #F1F5F9;
      font-size: 13px;
      gap: 12px;
    }
    .info-row:last-child {
      border-bottom: none;
    }
    .info-row span {
      color: #64748B;
    }
    .info-row strong {
      color: #0F172A;
      font-weight: 600;
      text-align: right;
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
        <a href="<%= ctx %>/configuracion" class="nav-link active">Configuración</a>
        <a href="<%= ctx %>/notificaciones" class="nav-link">Notificaciones</a>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <button type="button" class="menu-toggle" onclick="toggleSidebar()">Menú</button>
        <span class="topbar-title">Sistema de control de inventarios</span>
        <div class="topbar-right">
          <%@ include file="campana_notificaciones.jspf" %>
          <span><%= nombreTop %></span>
          <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
        </div>
      </header>

      <main class="content">
        <div class="page-header">
          <h1>Configuración</h1>
          <p><%= fechaActualCfg %></p>
        </div>

        <% if (flashOk != null) { %>
          <div class="alert-ok"><%= flashOk %></div>
        <% } %>
        <% if (flashError != null) { %>
          <div class="alert-err"><%= flashError %></div>
        <% } %>

        <form method="post" action="<%= ctx %>/configuracion">
          <section class="card-panel cfg-section">
            <h3>Notificaciones</h3>
            <div class="cfg-row">
              <div>
                <strong>Notificaciones por correo</strong>
                <small>Recibir alertas y resúmenes por email</small>
              </div>
              <label class="switch">
                <input type="checkbox" name="notifCorreo" <%= notifCorreo ? "checked" : "" %>>
                <span class="slider"></span>
              </label>
            </div>

            <div class="cfg-row">
              <div>
                <strong>Alertas de stock bajo</strong>
                <small>Notificar cuando un producto baja del mínimo</small>
              </div>
              <label class="switch">
                <input type="checkbox" name="alertaStock" <%= alertaStock ? "checked" : "" %>>
                <span class="slider"></span>
              </label>
            </div>

            <div class="cfg-row">
              <div>
                <strong>Resumen de movimientos</strong>
                <small>Reporte diario de entradas y salidas</small>
              </div>
              <label class="switch">
                <input type="checkbox" name="resumenMov" <%= resumenMov ? "checked" : "" %>>
                <span class="slider"></span>
              </label>
            </div>
          </section>

          <section class="card-panel cfg-section">
            <h3>Apariencia e idioma</h3>

            <span class="cfg-label-caps">Tema</span>
            <div class="tema-group">
              <label class="tema-pill">
                <input type="radio" name="tema" value="Claro" <%= "Claro".equals(temaActual) ? "checked" : "" %>>
                <span>Claro</span>
              </label>
              <label class="tema-pill">
                <input type="radio" name="tema" value="Oscuro" <%= "Oscuro".equals(temaActual) ? "checked" : "" %>>
                <span>Oscuro</span>
              </label>
              <label class="tema-pill">
                <input type="radio" name="tema" value="Sistema" <%= "Sistema".equals(temaActual) ? "checked" : "" %>>
                <span>Sistema</span>
              </label>
            </div>

            <label for="idioma" class="cfg-label-caps">Idioma</label>
            <select id="idioma" name="idioma" class="idioma-select">
              <option value="Español" <%= "Español".equals(idiomaActual) ? "selected" : "" %>>Español</option>
              <option value="English" <%= "English".equals(idiomaActual) ? "selected" : "" %>>English</option>
            </select>

            <div style="margin-top: 16px;">
              <button type="submit" class="btn-primary">Guardar configuración</button>
            </div>
          </section>
        </form>

        <section class="card-panel cfg-section">
          <h3>Información del sistema</h3>
          <p class="cfg-sub">Detalles de la versión y licencia</p>

          <div class="info-row">
            <span>Versión</span>
            <strong><%= sysVersion != null ? sysVersion : "UltraPhone70 v2.4.1" %></strong>
          </div>
          <div class="info-row">
            <span>Base de datos</span>
            <strong><%= sysBaseDatos != null ? sysBaseDatos : "MySQL" %></strong>
          </div>
          <div class="info-row">
            <span>Última actualización</span>
            <strong><%= sysUltimaActualizacion != null ? sysUltimaActualizacion : "7 de diciembre de 2026" %></strong>
          </div>
          <div class="info-row">
            <span>Licencia</span>
            <strong><%= sysLicencia != null ? sysLicencia : "Empresarial · 25 usuarios" %></strong>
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