<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", request.getAttribute("perfil") != null ? "Editar Perfil" : "Nuevo Perfil"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🛡️ ${perfil != null ? 'Editar Perfil' : 'Nuevo Perfil'}</h2>
      <p>Configure los detalles del rol</p>
    </div>
    <a href="${pageContext.request.contextPath}/perfiles" class="btn btn-ghost">← Volver a la lista</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:600px">
      <div class="card-header">
        <h3>Datos del Perfil</h3>
      </div>
      <div class="card-body">
        <form action="${pageContext.request.contextPath}/perfiles" method="POST">
          <input type="hidden" name="action" value="${perfil != null ? 'actualizar' : 'crear'}">
          <c:if test="${perfil != null}">
            <input type="hidden" name="idPerfil" value="${perfil.idPerfil}">
          </c:if>

          <div class="form-group" style="margin-bottom:16px">
            <label for="nombrePerfil">Nombre del Perfil *</label>
            <input type="text" id="nombrePerfil" name="nombrePerfil" class="form-control"
                   value="${perfil.nombrePerfil}" required placeholder="Ej: Administrador">
          </div>

          <c:if test="${perfil != null}">
              <div class="form-group" style="margin-bottom:16px">
                <label for="estado">Estado *</label>
                <select id="estado" name="estado" class="form-control">
                  <option value="ACTIVO" ${perfil.estado eq 'ACTIVO' ? 'selected' : ''}>Activo</option>
                  <option value="INACTIVO" ${perfil.estado eq 'INACTIVO' ? 'selected' : ''}>Inactivo</option>
                </select>
              </div>
          </c:if>

          <div style="margin-top:24px;display:flex;gap:12px;justify-content:flex-end">
            <a href="${pageContext.request.contextPath}/perfiles" class="btn btn-ghost">Cancelar</a>
            <button type="submit" class="btn btn-primary">
              ${perfil != null ? '💾 Guardar Cambios' : '➕ Crear Perfil'}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
