<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragmento de layout compartido: sidebar + topbar --%>
<%
    String uri     = request.getRequestURI();
    String ctx     = request.getContextPath();
    String usuario = (String) session.getAttribute("nombreUsuario");
    String perfil  = (String) session.getAttribute("perfil");
    String inicial = (usuario != null && !usuario.isEmpty())
                     ? String.valueOf(usuario.charAt(0)).toUpperCase() : "U";

    String pg = uri.contains("/pacientes")    ? "pacientes"
              : uri.contains("/evaluaciones") ? "evaluaciones"
              : uri.contains("/farmacologico")? "farmacologico"
              : uri.contains("/medicamentos") ? "medicamentos"
              : uri.contains("/usuarios")     ? "usuarios"
              : uri.contains("/reportes")     ? "reportes"
              : uri.contains("/dashboard")    ? "dashboard"
              : "";
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>NurseLogic – <%= request.getAttribute("pageTitle") != null ? request.getAttribute("pageTitle") : "Panel" %></title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<!-- ════ SIDEBAR ════ -->
<aside class="sidebar">
  <div class="sidebar-logo">
    <span class="logo-icon">🏥</span>
    <h1>NurseLogic</h1>
    <span>Sistema Clínico</span>
  </div>

  <nav class="sidebar-nav">
    <div class="nav-section">Principal</div>
    <a href="<%= ctx %>/dashboard"    class="nav-item <%= "dashboard".equals(pg)    ? "active" : "" %>">
      <span class="icon">📊</span> Dashboard
    </a>

    <div class="nav-section">Clínico</div>
    <a href="<%= ctx %>/pacientes"    class="nav-item <%= "pacientes".equals(pg)    ? "active" : "" %>">
      <span class="icon">👥</span> Pacientes
    </a>
    <a href="<%= ctx %>/evaluaciones" class="nav-item <%= "evaluaciones".equals(pg) ? "active" : "" %>">
      <span class="icon">🩺</span> Evaluaciones
    </a>
    <a href="<%= ctx %>/farmacologico" class="nav-item <%= "farmacologico".equals(pg)? "active" : "" %>">
      <span class="icon">💊</span> Cálculo Farmacológico
    </a>

    <div class="nav-section">Catálogos</div>
    <a href="<%= ctx %>/medicamentos" class="nav-item <%= "medicamentos".equals(pg) ? "active" : "" %>">
      <span class="icon">💉</span> Medicamentos
    </a>

    <div class="nav-section">Administración</div>
    <a href="<%= ctx %>/usuarios" class="nav-item <%= "usuarios".equals(pg) ? "active" : "" %>">
      <span class="icon">👤</span> Usuarios
    </a>
    <a href="<%= ctx %>/reportes" class="nav-item <%= "reportes".equals(pg) ? "active" : "" %>">
      <span class="icon">📊</span> Reportes
    </a>
  </nav>

  <div class="sidebar-footer">
    <div class="user-info">
      <div class="user-avatar"><%= inicial %></div>
      <div>
        <div class="user-name"><%= usuario != null ? usuario : "Usuario" %></div>
        <div class="user-role"><%= perfil != null ? perfil : "" %></div>
      </div>
    </div>
    <a href="<%= ctx %>/logout" class="btn-logout">🚪 Cerrar Sesión</a>
  </div>
</aside>

<!-- ════ MAIN ════ -->
<main class="main-content">
