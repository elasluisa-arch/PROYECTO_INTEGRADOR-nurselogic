<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", "Categorías de Medicamentos"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>Categorías de Medicamentos</h2>
      <p>Gestión de clasificaciones farmacológicas</p>
    </div>
    <a href="${pageContext.request.contextPath}/categorias-medicamento?action=formulario" class="btn btn-primary">
      + Nueva Categoría
    </a>
  </div>

  <div class="page-body">
    <c:if test="${not empty flash}">
      <div class="alert-box alert-success">✅ ${flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Nombre</th>
            <th>Estado</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="cat" items="${categorias}">
            <tr>
              <td>${cat.idCategoria}</td>
              <td>${cat.nombre}</td>
              <td><span class="badge ${cat.estado eq 'ACTIVO' ? 'badge-activo' : 'badge-inactivo'}">${cat.estado}</span></td>
            </tr>
          </c:forEach>
          <c:if test="${empty categorias}">
            <tr><td colspan="3" style="text-align:center">No hay categorías registradas.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</main>
</body>
</html>
