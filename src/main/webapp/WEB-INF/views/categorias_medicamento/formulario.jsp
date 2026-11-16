<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", "Nueva Categoría"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>Nueva Categoría de Medicamento</h2>
      <p>Registrar una nueva clasificación</p>
    </div>
    <a href="${pageContext.request.contextPath}/categorias-medicamento" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
      <c:remove var="error" scope="session"/>
    </c:if>

    <div class="card" style="max-width:500px;margin:0 auto">
      <div class="card-header">
        <h3>Datos de la Categoría</h3>
      </div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/categorias-medicamento">
          <div class="form-group">
            <label for="nombre">Nombre de la Categoría *</label>
            <input id="nombre" name="nombre" type="text" class="form-control" placeholder="Ej: Analgésicos" required>
          </div>
          
          <div style="display:flex;gap:12px;justify-content:flex-end;margin-top:24px">
            <button type="submit" class="btn btn-primary">✅ Guardar Categoría</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
