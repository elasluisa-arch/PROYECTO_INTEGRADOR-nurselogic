<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>NurseLogic – Iniciar Sesión</title>
  <meta name="description" content="Sistema clínico NurseLogic – acceso seguro para enfermería">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="login-page">
  <div class="login-card">

    <div class="logo">
      <span class="icon">🏥</span>
      <h1>NurseLogic</h1>
      <p>Sistema de Gestión Clínica</p>
    </div>

    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>
    <c:if test="${not empty param.sesionExpirada}">
      <div class="alert-box alert-warning">⏱ Tu sesión ha expirado. Inicia sesión nuevamente.</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
      <div class="form-group" style="margin-bottom:16px">
        <label for="usuario">Usuario</label>
        <input id="usuario" name="usuario" type="text" class="form-control"
               placeholder="Ingresa tu usuario" required autofocus
               value="${param.usuario}">
      </div>
      <div class="form-group" style="margin-bottom:24px">
        <label for="password">Contraseña</label>
        <input id="password" name="password" type="password" class="form-control"
               placeholder="Ingresa tu contraseña" required>
      </div>
      <button type="submit" class="btn btn-primary btn-lg" style="width:100%;justify-content:center">
        🔐 Iniciar Sesión
      </button>
    </form>

    <p style="text-align:center;margin-top:20px;font-size:12px;color:#94a3b8">
      NurseLogic v1.0 &nbsp;|&nbsp; Sistema Clínico Integrado
    </p>
  </div>
</div>
</body>
</html>
