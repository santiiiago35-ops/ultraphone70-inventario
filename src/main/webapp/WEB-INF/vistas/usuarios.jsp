<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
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

    Usuario usuarioEditar = (Usuario) request.getAttribute("usuarioEditar");
    boolean editando = (usuarioEditar != null);

    List usuarios = (List) request.getAttribute("usuarios");
    Integer totalUsuariosObj = (Integer) request.getAttribute("totalUsuarios");
    int totalUsuarios = (totalUsuariosObj != null) ? totalUsuariosObj.intValue() : (usuarios != null ? usuarios.size() : 0);

    String buscar = (String) request.getAttribute("buscar");
    if (buscar == null) buscar = "";

    String filtroRol = (String) request.getAttribute("filtroRol");
    if (filtroRol == null) filtroRol = "TODOS";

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
  <title>Gestión de usuarios | UltraPhone70</title>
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
    .form-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
      gap: 12px;
      align-items: end;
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
    .field input, .field select {
      padding: 9px 12px;
      border: 1px solid #CBD5E1;
      border-radius: 8px;
      font-size: 14px;
      background: #FFFFFF;
    }
    .filter-bar {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 14px;
    }
    .filter-controls {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      align-items: center;
    }
    .badge-rol {
      background: #E0F2FE;
      color: #0369A1;
      padding: 3px 10px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 600;
    }
    .btn-sm {
      padding: 6px 10px;
      border-radius: 7px;
      font-size: 12px;
      font-weight: 600;
      text-decoration: none;
      border: none;
      cursor: pointer;
    }
    .btn-edit {
      background: #E2E8F0;
      color: #0F172A;
    }
    .btn-del {
      background: #FEE2E2;
      color: #DC2626;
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
        <a href="<%= ctx %>/usuarios" class="nav-link active">Gestión de usuarios</a>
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
          <span><%= nombreTop %></span>
          <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
        </div>
      </header>

      <main class="content">
        <div class="page-header">
          <h1>Gestión de usuarios</h1>
          <p>Administra cuentas, roles y accesos del sistema (<%= totalUsuarios %> registrados)</p>
        </div>

        <% if (flashOk != null) { %>
          <div class="alert-ok"><%= flashOk %></div>
        <% } %>
        <% if (flashError != null) { %>
          <div class="alert-err"><%= flashError %></div>
        <% } %>

        <section class="card-panel" style="margin-bottom: 18px;">
          <h3><%= editando ? "Editar usuario #" + usuarioEditar.getIdUsuario() : "Registrar nuevo usuario" %></h3>
          <form method="post" action="<%= ctx %>/usuarios" class="form-grid">
            <input type="hidden" name="accion" value="<%= editando ? "actualizar" : "crear" %>">
            <% if (editando) { %>
              <input type="hidden" name="idUsuario" value="<%= usuarioEditar.getIdUsuario() %>">
            <% } %>

            <div class="field">
              <label for="nombre">Nombre de usuario</label>
              <input type="text" id="nombre" name="nombre" maxlength="100" required
                     value="<%= editando && usuarioEditar.getNombre() != null ? usuarioEditar.getNombre() : "" %>"
                     placeholder="Ej: ana.bodega">
            </div>

            <div class="field">
              <label for="rol">Rol</label>
              <% String rolActual = editando && usuarioEditar.getNombreRol() != null ? usuarioEditar.getNombreRol() : "Operador"; %>
              <select id="rol" name="rol" required>
                <option value="Administrador" <%= "Administrador".equalsIgnoreCase(rolActual) ? "selected" : "" %>>Administrador</option>
                <option value="Operador" <%= "Operador".equalsIgnoreCase(rolActual) ? "selected" : "" %>>Operador</option>
                <option value="Supervisor" <%= "Supervisor".equalsIgnoreCase(rolActual) ? "selected" : "" %>>Supervisor</option>
              </select>
            </div>

            <div class="field">
              <label for="contrasena"><%= editando ? "Nueva contraseña (opcional)" : "Contraseña" %></label>
              <input type="password" id="contrasena" name="contrasena" maxlength="100"
                     <%= editando ? "" : "required" %>
                     placeholder="<%= editando ? "Déjala vacía para conservar" : "Ingresa contraseña" %>">
            </div>

            <div class="field">
              <div style="display:flex; gap:8px;">
                <button type="submit" class="btn-primary">
                  <%= editando ? "Guardar cambios" : "Crear usuario" %>
                </button>
                <% if (editando) { %>
                  <a href="<%= ctx %>/usuarios" class="btn-secondary" style="text-decoration:none;">Cancelar</a>
                <% } %>
              </div>
            </div>
          </form>
        </section>

        <section class="card-panel">
          <div class="filter-bar">
            <h3 style="margin:0;">Usuarios registrados</h3>
            <form method="get" action="<%= ctx %>/usuarios" class="filter-controls">
              <input type="text" name="buscar" value="<%= buscar %>" placeholder="Buscar por nombre..."
                     style="padding:7px 10px; border:1px solid #CBD5E1; border-radius:8px; font-size:13px;">
              <select name="rol" style="padding:7px 10px; border:1px solid #CBD5E1; border-radius:8px; font-size:13px;">
                <option value="TODOS" <%= "TODOS".equalsIgnoreCase(filtroRol) ? "selected" : "" %>>Todos los roles</option>
                <option value="Administrador" <%= "Administrador".equalsIgnoreCase(filtroRol) ? "selected" : "" %>>Administrador</option>
                <option value="Operador" <%= "Operador".equalsIgnoreCase(filtroRol) ? "selected" : "" %>>Operador</option>
                <option value="Supervisor" <%= "Supervisor".equalsIgnoreCase(filtroRol) ? "selected" : "" %>>Supervisor</option>
              </select>
              <button type="submit" class="btn-secondary">Filtrar</button>
            </form>
          </div>

          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Usuario</th>
                  <th>Rol</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                <%
                  if (usuarios != null && !usuarios.isEmpty()) {
                    for (int i = 0; i < usuarios.size(); i++) {
                      Usuario u = (Usuario) usuarios.get(i);
                      boolean esYo = (u.getIdUsuario() == sesionUsuario.getIdUsuario());
                %>
                  <tr>
                    <td>#<%= u.getIdUsuario() %></td>
                    <td>
                      <strong><%= u.getNombre() %></strong>
                      <% if (esYo) { %>
                        <span style="font-size:12px; color:#64748B;">(Tú)</span>
                      <% } %>
                    </td>
                    <td><span class="badge-rol"><%= u.getNombreRol() != null ? u.getNombreRol() : "Sin rol" %></span></td>
                    <td>
                      <div style="display:flex; gap:6px; align-items:center;">
                        <a href="<%= ctx %>/usuarios?editar=<%= u.getIdUsuario() %>" class="btn-sm btn-edit">Editar</a>
                        <% if (!esYo) { %>
                          <form method="post" action="<%= ctx %>/usuarios" style="display:inline;"
                                onsubmit="return confirm('¿Eliminar el usuario <%= u.getNombre() %>?');">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="idUsuario" value="<%= u.getIdUsuario() %>">
                            <button type="submit" class="btn-sm btn-del">Eliminar</button>
                          </form>
                        <% } %>
                      </div>
                    </td>
                  </tr>
                <%
                    }
                  } else {
                %>
                  <tr>
                    <td colspan="4">No se encontraron usuarios con ese criterio.</td>
                  </tr>
                <%
                  }
                %>
              </tbody>
            </table>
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