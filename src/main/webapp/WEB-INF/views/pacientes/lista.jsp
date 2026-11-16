<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Pacientes"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>👥 Pacientes</h2>
      <p>Gestión de pacientes registrados</p>
    </div>
    <a href="${pageContext.request.contextPath}/pacientes?action=nuevo" class="btn btn-primary">
      ➕ Nuevo Paciente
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
        <form method="get" action="${pageContext.request.contextPath}/pacientes" class="search-box">
          <input type="text" name="buscar" class="search-input"
                 placeholder="🔍 Buscar por nombre, apellido o cédula..."
                 value="${buscar}">
          <button type="submit" class="btn btn-accent">Buscar</button>
          <c:if test="${not empty buscar}">
            <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">✖ Limpiar</a>
          </c:if>
        </form>
      </div>
    </div>

    <!-- Tabla -->
    <div class="card">
      <div class="card-header">
        <h3>Lista de Pacientes</h3>
        <span style="font-size:12px;color:#94a3b8">${pacientes.size()} registros</span>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Cédula</th>
              <th>Nombre Completo</th>
              <th>Fecha Nacimiento</th>
              <th>Sexo</th>
              <th>Registrado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty pacientes}">
                <tr><td colspan="7" style="text-align:center;color:#94a3b8;padding:32px">
                  No hay pacientes registrados aún.
                </td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="p" items="${pacientes}" varStatus="s">
                  <tr>
                    <td style="color:#94a3b8;font-weight:500">${s.count}</td>
                    <td style="font-weight:600">${p.cedula}</td>
                    <td>${p.nombreCompleto}</td>
                    <td>${p.fechaNacimiento}</td>
                    <td>
                      <c:choose>
                        <c:when test="${p.sexo eq 'M'}"><span class="badge badge-activo">♂ Masculino</span></c:when>
                        <c:otherwise><span class="badge badge-leve">♀ Femenino</span></c:otherwise>
                      </c:choose>
                    </td>
                    <td style="color:#64748b;font-size:12px">
                      <c:choose>
                        <c:when test="${not empty p.fechaRegistro}">
                          ${p.fechaRegistro.toLocalDate()}
                        </c:when>
                        <c:otherwise><span style="color:#cbd5e1">—</span></c:otherwise>
                      </c:choose>
                    </td>
                    <td>
                      <div style="display:flex;gap:6px;flex-wrap:wrap">
                        <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva&idPaciente=${p.idPaciente}"
                           class="btn btn-accent btn-sm" title="Nueva evaluación">🩺</a>
                        <a href="${pageContext.request.contextPath}/farmacologico?idPaciente=${p.idPaciente}"
                           class="btn btn-success btn-sm" title="Cálculo farmacológico">💊</a>
                        <a href="${pageContext.request.contextPath}/pacientes?action=editar&id=${p.idPaciente}"
                           class="btn btn-ghost btn-sm">✏ Editar</a>
                        <a href="${pageContext.request.contextPath}/pacientes?action=eliminar&id=${p.idPaciente}"
                           class="btn btn-danger btn-sm"
                           onclick="return confirm('¿Eliminar paciente ${p.nombreCompleto}?')">🗑</a>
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
