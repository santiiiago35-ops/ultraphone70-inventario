<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="modelo.Usuario" %>
<%
    String ctx = request.getContextPath();
    Usuario sesionUsuario = (Usuario) session.getAttribute("usuario");
    if (sesionUsuario == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    Usuario perfil = (Usuario) request.getAttribute("perfilUsuario");
    if (perfil == null) {
        perfil = sesionUsuario;
    }

    String flashOk = (String) session.getAttribute("flashOk");
    String flashError = (String) session.getAttribute("flashError");
    if (flashOk != null) session.removeAttribute("flashOk");
    if (flashError != null) session.removeAttribute("flashError");

    String nombreTop = (String) session.getAttribute("nombre");
    if (nombreTop == null || nombreTop.isBlank()) {
        nombreTop = perfil.getNombre() != null ? perfil.getNombre() : "Usuario";
    }

    String rolMostrar = (perfil.getNombreRol() != null && !perfil.getNombreRol().isBlank())
            ? perfil.getNombreRol() : "Administrador";
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Mi perfil | UltraPhone70</title>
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
    .perfil-meta {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 12px;
      margin-bottom: 18px;
    }
    .meta-box {
      background: #F8FAFC;
      border: 1px solid #E2E8F0;
      border-radius: 10px;
      padding: 12px 14px;
    }
    .meta-box span {
      display: block;
      font-size: 12px;
      color: #64748B;
      margin-bottom: 4px;
    }
    .meta-box strong {
      font-size: 15px;
      color: #0F172A;
    }
    .form-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 14px;
    }
    .field {
      display: flex;
      flex-direction: column;
      gap: 5px;
    }
    .field label {
      font-size: 13px;
      font-weight: 600;
      color: #334155;
    }
    .field input {
      padding: 9px 12px;
      border: 1px solid #CBD5E1;
      border-radius: 8px;
      font-size: 14px;
      background: #FFFFFF;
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
        <a href="<%= ctx %>/perfil" class="nav-link active">Mi perfil</a>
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
          <span><%= nombreTop %></span>
          <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
        </div>
      </header>

      <main class="content">
        <div class="page-header">
          <h1>Mi perfil</h1>
          <p>Información de tu cuenta y actualización de credenciales en UltraPhone70</p>
        </div>

        <% if (flashOk != null) { %>
          <div class="alert-ok"><%= flashOk %></div>
        <% } %>
        <% if (flashError != null) { %>
          <div class="alert-err"><%= flashError %></div>
        <% } %>

        <section class="card-panel">
          <h3>Datos de sesión</h3>
          <div class="perfil-meta">
            <div class="meta-box">
              <span>ID de usuario</span>
              <strong>#<%= perfil.getIdUsuario() %></strong>
            </div>
            <div class="meta-box">
              <span>Usuario actual</span>
              <strong><%= perfil.getNombre() != null ? perfil.getNombre() : "-" %></strong>
            </div>
            <div class="meta-box">
              <span>Rol asignado</span>
              <strong><%= rolMostrar %></strong>
            </div>
          </div>

          <form method="post" action="<%= ctx %>/perfil">
            <div class="form-grid">
              <div class="field">
                <label for="nombre">Nombre de usuario</label>
                <input type="text" id="nombre" name="nombre" maxlength="100" required
                       value="<%= perfil.getNombre() != null ? perfil.getNombre() : "" %>">
              </div>

              <div class="field">
                <label for="claveActual">Contraseña actual (si cambias clave)</label>
                <input type="password" id="claveActual" name="claveActual" maxlength="100"
                       placeholder="Tu contraseña actual">
              </div>

              <div class="field">
                <label for="nuevaClave">Nueva contraseña (opcional)</label>
                <input type="password" id="nuevaClave" name="nuevaClave" maxlength="100"
                       placeholder="Déjala vacía para no cambiar">
              </div>

              <div class="field">
                <label for="confirmarClave">Confirmar nueva contraseña</label>
                <input type="password" id="confirmarClave" name="confirmarClave" maxlength="100"
                       placeholder="Repite la nueva contraseña">
              </div>
            </div>

            <div style="margin-top: 16px; display: flex; gap: 10px;">
              <button type="submit" class="btn-primary">Guardar en Mi perfil</button>
              <a href="<%= ctx %>/menu" class="btn-secondary" style="text-decoration:none;">Volver al inicio</a>
            </div>
          </form>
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