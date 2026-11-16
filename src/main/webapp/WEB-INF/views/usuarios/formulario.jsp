<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esEdicion" value="${not empty usuario.idUsuario}"/>
<% request.setAttribute("pageTitle","Usuario"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>${esEdicion ? '✏ Editar Usuario' : '➕ Nuevo Usuario'}</h2>
      <p>${esEdicion ? 'Modificar datos de acceso' : 'Crear cuenta de acceso al sistema'}</p>
    </div>
    <a href="${pageContext.request.contextPath}/usuarios" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:580px;margin:0 auto">
      <div class="card-header"><h3>👤 Datos del Usuario</h3></div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/usuarios">
          <input type="hidden" name="action"    value="${esEdicion ? 'actualizar' : 'guardar'}">
          <input type="hidden" name="idUsuario" value="${usuario.idUsuario}">

          <div class="form-group" style="margin-bottom:16px">
            <label for="nombreCompleto">Nombre Completo *</label>
            <input id="nombreCompleto" name="nombreCompleto" type="text"
                   class="form-control" placeholder="Ej: Ana García López"
                   required value="${usuario.nombreCompleto}">
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="usuario">Nombre de Usuario *</label>
            <input id="usuario" name="usuario" type="text"
                   class="form-control" placeholder="Ej: ana.garcia"
                   required value="${usuario.usuario}"
                   autocomplete="off">
            <small style="color:#94a3b8;font-size:11px">
              Solo letras, números y puntos. Sin espacios.
            </small>
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="idPerfil">Perfil / Rol *</label>
            <select id="idPerfil" name="idPerfil" class="form-control" required>
              <option value="">-- Seleccionar perfil --</option>
              <c:forEach var="p" items="${perfiles}">
                <option value="${p.idPerfil}"
                  ${usuario.perfil.idPerfil eq p.idPerfil ? 'selected' : ''}>
                  ${p.nombrePerfil}
                </option>
              </c:forEach>
            </select>
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="password">
              Contraseña ${esEdicion ? '(dejar en blanco para no cambiar)' : '*'}
            </label>
            <input id="password" name="password" type="password"
                   class="form-control" placeholder="${esEdicion ? 'Nueva contraseña (opcional)' : 'Mínimo 6 caracteres'}"
                   ${esEdicion ? '' : 'required'} minlength="6"
                   autocomplete="new-password">
          </div>

          <c:if test="${esEdicion}">
            <div class="form-group" style="margin-bottom:24px">
              <label for="estado">Estado</label>
              <select id="estado" name="estado" class="form-control">
                <option value="ACTIVO"   ${usuario.estado eq 'ACTIVO'   ? 'selected' : ''}>✅ Activo</option>
                <option value="INACTIVO" ${usuario.estado eq 'INACTIVO' ? 'selected' : ''}>🔴 Inactivo</option>
              </select>
            </div>
          </c:if>

          <div class="alert-box alert-info" style="margin-bottom:20px">
            🔐 Una vez guardada, la contraseña se cifra con SHA-256 y no podrá ser recuperada ni vista por nadie, incluido el administrador.
          </div>

          <div style="display:flex;gap:12px;justify-content:flex-end">
            <a href="${pageContext.request.contextPath}/usuarios" class="btn btn-ghost">Cancelar</a>
            <button type="submit" class="btn btn-primary btn-lg">
              ${esEdicion ? '💾 Guardar cambios' : '✅ Crear Usuario'}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
