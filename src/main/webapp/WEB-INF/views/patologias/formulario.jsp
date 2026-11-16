<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esEdicion" value="${not empty patologia.idPatologia}"/>
<% request.setAttribute("pageTitle","Patología"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>${esEdicion ? '✏ Editar Patología' : '➕ Nueva Patología'}</h2>
      <p>${esEdicion ? 'Modificar datos de la patología' : 'Registrar nueva patología en el catálogo'}</p>
    </div>
    <a href="${pageContext.request.contextPath}/patologias" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:600px;margin:0 auto">
      <div class="card-header"><h3>🩺 Datos de la Patología</h3></div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/patologias">
          <input type="hidden" name="action" value="${esEdicion ? 'actualizar' : 'guardar'}">
          <input type="hidden" name="idPatologia" value="${patologia.idPatologia}">

          <div class="form-group" style="margin-bottom:16px">
            <label for="tipo">Tipo *</label>
            <select id="tipo" name="tipo" class="form-control" required>
              <option value="ENFERMEDAD" ${patologia.tipo eq 'ENFERMEDAD' ? 'selected' : ''}>Enfermedad</option>
              <option value="ALERGIA" ${patologia.tipo eq 'ALERGIA' ? 'selected' : ''}>Alergia</option>
            </select>
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="codigoCie">Código CIE-10</label>
            <input id="codigoCie" name="codigoCie" type="text" class="form-control"
                   placeholder="Ej: I10" value="${patologia.codigoCie}">
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="nombre">Nombre *</label>
            <input id="nombre" name="nombre" type="text" class="form-control"
                   placeholder="Ej: Hipertensión" required value="${patologia.nombre}">
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="descripcion">Descripción</label>
            <textarea id="descripcion" name="descripcion" class="form-control" rows="3">${patologia.descripcion}</textarea>
          </div>

          <c:if test="${esEdicion}">
            <div class="form-group" style="margin-bottom:24px">
              <label for="estado">Estado</label>
              <select id="estado" name="estado" class="form-control">
                <option value="ACTIVO"   ${patologia.estado eq 'ACTIVO'   ? 'selected' : ''}>✅ Activo</option>
                <option value="INACTIVO" ${patologia.estado eq 'INACTIVO' ? 'selected' : ''}>🔴 Inactivo</option>
              </select>
            </div>
          </c:if>

          <div style="display:flex;gap:12px;justify-content:flex-end">
            <a href="${pageContext.request.contextPath}/patologias" class="btn btn-ghost">Cancelar</a>
            <button type="submit" class="btn btn-primary">
              ${esEdicion ? '💾 Guardar cambios' : '✅ Registrar Patología'}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
