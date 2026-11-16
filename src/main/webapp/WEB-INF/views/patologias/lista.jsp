<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Patologías (CIE-10)"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🩺 Catálogo de Patologías</h2>
      <p>Busca por código (Ej: I10) o por nombre (Ej: Hipertensión)</p>
    </div>
    <c:if test="${esAdmin}">
      <a href="${pageContext.request.contextPath}/patologias?action=nuevo" class="btn btn-primary">
        ➕ Nueva Patología
      </a>
    </c:if>
  </div>

  <div class="page-body">
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ <c:out value="${sessionScope.flash}"/></div>
      <c:remove var="flash" scope="session"/>
    </c:if>

    <div class="card" style="margin-bottom:16px">
      <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/patologias" style="display:flex;gap:10px;align-items:flex-end">
          <input type="hidden" name="action" value="buscar"/>
          <div class="form-group" style="flex:1;margin:0">
            <label for="q">🔍 Buscar Patología</label>
            <input type="text" id="q" name="q" class="form-control"
                   placeholder="Código CIE-10 o nombre..."
                   value="<c:out value='${busqueda}'/>">
          </div>
          <button type="submit" class="btn btn-primary">Buscar</button>
          <a href="${pageContext.request.contextPath}/patologias" class="btn btn-ghost">Ver todas</a>
        </form>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <h3>📋 Lista de Patologías</h3>
        <span style="font-size:12px;color:#94a3b8">${patologias.size()} registros</span>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>Tipo</th>
              <th>Código CIE-10</th>
              <th>Nombre</th>
              <th>Descripción</th>
              <th>Estado</th>
              <c:if test="${esAdmin}"><th>Acciones</th></c:if>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty patologias}">
                <tr><td colspan="6" style="text-align:center;color:#94a3b8;padding:40px">
                  No se encontraron Patologías.
                </td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="p" items="${patologias}">
                  <tr>
                    <td><span class="badge ${p.tipo == 'ENFERMEDAD' ? 'badge-activo' : 'badge-warning'}"><c:out value="${p.tipo}"/></span></td>
                    <td><span style="font-family:monospace;font-size:13px;background:#f1f5f9;padding:2px 6px;border-radius:4px;"><c:out value="${p.codigoCie}"/></span></td>
                    <td><strong><c:out value="${p.nombre}"/></strong></td>
                    <td style="color:#64748b;font-size:13px">
                      <c:choose>
                        <c:when test="${empty p.descripcion}">—</c:when>
                        <c:otherwise><c:out value="${p.descripcion}"/></c:otherwise>
                      </c:choose>
                    </td>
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
                    <c:if test="${esAdmin}">
                      <td>
                        <div style="display:flex;gap:6px">
                          <a href="${pageContext.request.contextPath}/patologias?action=editar&id=${p.idPatologia}"
                             class="btn btn-ghost btn-sm">✏ Editar</a>
                        </div>
                      </td>
                    </c:if>
                  </tr>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</main>
</body>
</html>
