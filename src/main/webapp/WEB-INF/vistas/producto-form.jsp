<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.Usuario" %>
<%@ page import="modelo.Producto" %>
<%@ page import="modelo.Proveedor" %>
<%@ page import="java.util.List" %>

<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    String rol = usuario.getNombreRol();
    boolean esAdmin = "Administrador".equals(rol);
    boolean esEmpleado = "Empleado".equals(rol);
    boolean puedeGestionar = esAdmin || esEmpleado;
    String ctx = request.getContextPath();

    Producto producto = (Producto) request.getAttribute("producto");
    List<Proveedor> listaProveedores = (List<Proveedor>) request.getAttribute("listaProveedores");
    if (listaProveedores == null) {
        listaProveedores = new java.util.ArrayList<>();
    }

    boolean esEdicion = (producto != null);
    String titulo = esEdicion ? "Editar producto" : "Registrar nuevo producto";
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= titulo %> | UltraPhone70</title>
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
                <a href="<%= ctx %>/productos" class="nav-link active">Inventario</a>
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
                    <span><strong><%= usuario.getNombre() %></strong> (<%= rol %>)</span>
                    <a href="<%= ctx %>/menu" class="btn-secondary">Menú principal</a>
                    <a href="<%= ctx %>/logout" class="btn-primary">Salir</a>
                </div>
            </header>

            <main class="content">
                <div class="page-header">
                    <h1><%= titulo %></h1>
                    <p>Formulario de gestión de celulares en el inventario — UltraPhone70</p>
                </div>

                <%
                    String error = (String) request.getAttribute("error");
                    if (error != null && !error.trim().isEmpty()) {
                %>
                    <div class="card-panel" style="background-color: #FEE2E2; border-left: 4px solid #DC2626; margin-bottom: 20px;">
                        <p style="font-weight:600; color:#991B1B; margin:0;"><%= error %></p>
                    </div>
                <% } %>

                <div class="card-panel">
                    <h3>Detalles del producto</h3>

                    <% if (puedeGestionar) { %>
                        <form method="post" action="<%= ctx %>/productos">
                            <input type="hidden" name="accion" value="guardar">
                            <% if (esEdicion) { %>
                                <input type="hidden" name="idCelular" value="<%= producto.getIdCelular() %>">
                            <% } %>

                            <div class="form-grid">
                                <div class="form-group">
                                    <label for="marca">Marca *</label>
                                    <input type="text" id="marca" name="marca" class="input-control"
                                           value="<%= esEdicion ? producto.getMarca() : "" %>"
                                           placeholder="Ej. Samsung, Apple, Xiaomi" required>
                                </div>

                                <div class="form-group">
                                    <label for="modelo">Modelo *</label>
                                    <input type="text" id="modelo" name="modelo" class="input-control"
                                           value="<%= esEdicion ? producto.getModelo() : "" %>"
                                           placeholder="Ej. Galaxy A55 256GB" required>
                                </div>

                                <div class="form-group">
                                    <label for="imei">IMEI / Serial *</label>
                                    <input type="text" id="imei" name="imei" class="input-control"
                                           value="<%= esEdicion ? producto.getImei() : "" %>"
                                           placeholder="Ej. 356789012345699" required>
                                </div>

                                <div class="form-group">
                                    <label for="precioCompra">Precio de Compra ($) *</label>
                                    <input type="number" step="0.01" id="precioCompra" name="precioCompra" class="input-control"
                                           value="<%= esEdicion ? producto.getPrecioCompra() : "" %>"
                                           placeholder="Ej. 1250000" required>
                                </div>

                                <div class="form-group">
                                    <label for="precioVenta">Precio de Venta ($) *</label>
                                    <input type="number" step="0.01" id="precioVenta" name="precioVenta" class="input-control"
                                           value="<%= esEdicion ? producto.getPrecioVenta() : "" %>"
                                           placeholder="Ej. 1550000" required>
                                </div>

                                <div class="form-group">
                                    <label for="stockActual">Stock Actual *</label>
                                    <input type="number" id="stockActual" name="stockActual" class="input-control"
                                           value="<%= esEdicion ? producto.getStock() : "0" %>"
                                           placeholder="Ej. 5" required>
                                </div>

                                <div class="form-group">
                                    <label for="idProveedor">Proveedor *</label>
                                    <select id="idProveedor" name="idProveedor" class="input-control" required>
                                        <option value="">-- Seleccione un proveedor --</option>
                                        <% for (Proveedor p : listaProveedores) { 
                                            boolean seleccionado = esEdicion && (producto.getIdProveedor() == p.getIdProveedor());
                                        %>
                                            <option value="<%= p.getIdProveedor() %>" <%= seleccionado ? "selected" : "" %>>
                                                <%= p.getNombreEmpresa() %>
                                            </option>
                                        <% } %>
                                    </select>
                                </div>
                            </div>

                            <div class="form-actions" style="margin-top: 20px;">
                                <button type="submit" class="btn-primary"><%= esEdicion ? "Actualizar producto" : "Guardar producto" %></button>
                                <a href="<%= ctx %>/productos" class="btn-secondary">Cancelar</a>
                            </div>
                        </form>
                    <% } else { %>
                        <p style="color:#64748B;">
                            Modo consulta: tu rol (<%= rol %>) no tiene permisos para registrar o editar productos.
                        </p>
                    <% } %>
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