<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>NurseLogic – Acceso Denegado</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="login-page">
  <div class="login-card" style="text-align:center">
    <div style="font-size:60px;margin-bottom:16px">⚠️</div>
    <h1 style="font-size:22px;color:#1e3a5f;margin-bottom:8px">Acceso no autorizado</h1>
    <p style="color:#94a3b8;margin-bottom:24px">
      Tu sesión ha expirado o no tienes permisos para esta página.
    </p>
    <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg"
       style="justify-content:center;width:100%">
      🔐 Iniciar Sesión
    </a>
  </div>
</div>
</body>
</html>
