<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Lista de Evaluaciones"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🩺 Evaluaciones Clínicas</h2>
      <p>Historial de todas las evaluaciones registradas</p>
    </div>
    <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva" class="btn btn-primary">
      ➕ Nueva Evaluación
    </a>
  </div>

  <div class="page-body">
    <div class="card">
      <div class="card-header">
        <h3>Historial de Evaluaciones</h3>
        <span style="font-size:12px;color:#94a3b8">${evaluaciones.size()} registros</span>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Paciente ID</th>
              <th>Temperatura</th>
              <th>P. Arterial</th>
              <th>SpO₂</th>
              <th>IMC</th>
              <th>Glasgow</th>
              <th>Fecha</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty evaluaciones}">
                <tr><td colspan="9" style="text-align:center;color:#94a3b8;padding:32px">
                  No hay evaluaciones registradas.
                </td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="e" items="${evaluaciones}" varStatus="s">
                  <tr>
                    <td style="color:#94a3b8">${s.count}</td>
                    <td><strong>#${e.idPaciente}</strong></td>
                    <td>${e.temperatura} °C</td>
                    <td>${e.presionSistolica}/${e.presionDiastolica}</td>
                    <td>${e.saturacionOxigeno}%</td>
                    <td>${e.imc} <small style="color:#94a3b8">(${e.clasificacionImc})</small></td>
                    <td>${e.totalGlasgow}/15</td>
                    <td style="font-size:12px;color:#94a3b8">${e.fechaRegistro}</td>
                    <td>
                      <a href="${pageContext.request.contextPath}/evaluaciones?action=ver&id=${e.idEvaluacion}"
                         class="btn btn-accent btn-sm">👁 Ver</a>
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
