<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Medicamentos"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>💉 Medicamentos</h2>
      <p>Catálogo de medicamentos del sistema</p>
    </div>
    <a href="${pageContext.request.contextPath}/medicamentos?action=nuevo" class="btn btn-primary">
      ➕ Nuevo Medicamento
    </a>
  </div>

  <div class="page-body">
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
      <div class="alert-box alert-error">⚠ ${sessionScope.flashError}</div>
      <c:remove var="flashError" scope="session"/>
    </c:if>

    <!-- Búsqueda -->
    <div class="card" style="margin-bottom:20px">
      <div class="card-body" style="padding:14px 22px">
        <form method="get" action="${pageContext.request.contextPath}/medicamentos" class="search-box">
          <input type="text" name="buscar" class="search-input"
                 placeholder="🔍 Buscar medicamento..." value="${buscar}">
          <button type="submit" class="btn btn-accent">Buscar</button>
          <c:if test="${not empty buscar}">
            <a href="${pageContext.request.contextPath}/medicamentos" class="btn btn-ghost">✖ Limpiar</a>
          </c:if>
        </form>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <h3>Lista de Medicamentos</h3>
        <span style="font-size:12px;color:#94a3b8">${medicamentos.size()} registros</span>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Nombre</th>
              <th>Concentración</th>
              <th>Valor</th>
              <th>Unidad</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty medicamentos}">
                <tr><td colspan="6" style="text-align:center;color:#94a3b8;padding:32px">
                  No hay medicamentos registrados.
                </td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="m" items="${medicamentos}" varStatus="s">
                  <tr>
                    <td style="color:#94a3b8">${s.count}</td>
                    <td style="font-weight:600">${m.nombre}</td>
                    <td>${m.concentracion}</td>
                    <td>${m.concentracionValor}</td>
                    <td>${m.concentracionUnid}</td>
                    <td>
                      <div style="display:flex;gap:6px">
                        <a href="${pageContext.request.contextPath}/medicamentos?action=editar&id=${m.idMedicamento}"
                           class="btn btn-ghost btn-sm">✏ Editar</a>
                        <a href="${pageContext.request.contextPath}/medicamentos?action=eliminar&id=${m.idMedicamento}"
                           class="btn btn-danger btn-sm"
                           onclick="return confirm('¿Eliminar ${m.nombre}?')">🗑</a>
                      </div>
                    </td>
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
