<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esEdicion" value="${not empty paciente.idPaciente}"/>
<% request.setAttribute("pageTitle", request.getAttribute("paciente") != null ? "Editar Paciente" : "Nuevo Paciente"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>${esEdicion ? '✏ Editar Paciente' : '➕ Nuevo Paciente'}</h2>
      <p>${esEdicion ? 'Modificar datos del paciente' : 'Registrar un nuevo paciente en el sistema'}</p>
    </div>
    <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:700px;margin:0 auto">
      <div class="card-header">
        <h3>${esEdicion ? '📝 Editar datos' : '📋 Datos del Paciente'}</h3>
      </div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/pacientes">
          <input type="hidden" name="action" value="${esEdicion ? 'actualizar' : 'guardar'}">
          <input type="hidden" name="idPaciente" value="${paciente.idPaciente}">

          <div class="form-grid">
            <div class="form-group">
              <label for="cedula">Cédula / Documento *</label>
              <input id="cedula" name="cedula" type="text" class="form-control"
                     placeholder="10 d?gitos" required
                     value="${paciente.cedula}">
            </div>
            <div class="form-group">
              <label for="sexo">Sexo *</label>
              <select id="sexo" name="sexo" class="form-control" required>
                <option value="">-- Seleccionar --</option>
                <option value="M" ${paciente.sexo eq 'M' ? 'selected' : ''}>Masculino</option>
                <option value="F" ${paciente.sexo eq 'F' ? 'selected' : ''}>Femenino</option>
              </select>
            </div>
            <div class="form-group">
              <label for="nombres">Nombres *</label>
              <input id="nombres" name="nombres" type="text" class="form-control"
                     placeholder="Ingresa nombres" required
                     value="${paciente.nombres}">
            </div>
            <div class="form-group">
              <label for="apellidos">Apellidos *</label>
              <input id="apellidos" name="apellidos" type="text" class="form-control"
                     placeholder="Ingresa apellidos" required
                     value="${paciente.apellidos}">
            </div>
            <div class="form-group">
              <label for="fechaNacimiento">Fecha de Nacimiento</label>
              <input id="fechaNacimiento" name="fechaNacimiento" type="date" class="form-control"
                     value="${paciente.fechaNacimiento}">
            </div>
          </div>

          <div style="display:flex;gap:12px;justify-content:flex-end;margin-top:24px">
            <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">Cancelar</a>
            <button type="submit" class="btn btn-primary">
              ${esEdicion ? '💾 Actualizar' : '✅ Registrar Paciente'}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
