<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Perfiles del Sistema"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🛡️ Perfiles del Sistema</h2>
      <p>Gestión de roles</p>
    </div>
    <a href="${pageContext.request.contextPath}/perfiles?action=nuevo" class="btn btn-primary">
      ➕ Nuevo Perfil
    </a>
  </div>

  <div class="page-body">
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>
    <div class="card">
      <div class="card-header">
        <h3>Lista de Perfiles</h3>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre del Perfil</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="p" items="${perfilesList}">
              <tr>
                <td>${p.idPerfil}</td>
                <td><strong>${p.nombrePerfil}</strong></td>
                <td>
                  <c:choose>
                    <c:when test="${p.estado eq 'ACTIVO'}">
                      <span class="badge badge-activo">● Activo</span>
                    </c:when>
                    <c:otherwise>
                      <span class="badge badge-inactivo">○ Inactivo</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <div style="display:flex;gap:6px">
                    <a href="${pageContext.request.contextPath}/perfiles?action=editar&id=${p.idPerfil}" class="btn btn-ghost btn-sm">✏ Editar</a>
                    <c:choose>
                        <c:when test="${p.estado eq 'ACTIVO'}">
                            <a href="${pageContext.request.contextPath}/perfiles?action=inactivar&id=${p.idPerfil}" class="btn btn-ghost btn-sm">🔴 Desactivar</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/perfiles?action=reactivar&id=${p.idPerfil}" class="btn btn-ghost btn-sm">🟢 Activar</a>
                        </c:otherwise>
                    </c:choose>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</main>
</body>
</html>
