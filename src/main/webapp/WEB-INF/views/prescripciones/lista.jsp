<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Prescripciones"); %>
<%@ include file="../includes/header.jsp" %>

<div class="topbar">
  <div class="topbar-title">
    <h2>📋 Prescripciones Médicas</h2>
    <p>Medicamentos recetados por evaluación clínica</p>
  </div>
  <a href="${pageContext.request.contextPath}/evaluaciones" class="btn btn-ghost">← Volver a Evaluaciones</a>
</div>

<div class="page-body">

  <c:if test="${not empty sessionScope.flash}">
    <div class="alert-box alert-success alert-auto">✅ <c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
  </c:if>

  <div class="card">
    <div class="card-header">
      <h3>💊 Lista de Prescripciones</h3>
      <span style="font-size:12px;color:#94a3b8">${prescripciones.size()} prescripciones</span>
    </div>
    <div class="table-wrap">
      <table class="nl-table">
        <thead>
        <tr>
          <th>#</th>
          <th>Evaluación</th>
          <th>Medicamento (ID)</th>
          <th>Dosis</th>
          <th>Frecuencia</th>
          <th>Días</th>
          <th>Observaciones</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
          <c:when test="${empty prescripciones}">
            <tr><td colspan="7" style="text-align:center;color:#94a3b8;padding:40px">
              No hay prescripciones registradas.
            </td></tr>
          </c:when>
          <c:otherwise>
            <c:forEach var="p" items="${prescripciones}" varStatus="s">
              <tr>
                <td style="color:#94a3b8;font-size:12px">${s.count}</td>
                <td><span class="badge" style="background:rgba(14,165,233,.12);color:var(--primary-light)">Eval #${p.idEvaluacion}</span></td>
                <td>Medicamento #${p.idMedicamento}</td>
                <td><strong><c:out value="${p.dosis}"/></strong></td>
                <td><c:out value="${p.frecuencia}"/></td>
                <td>${p.duracionDias != null ? p.duracionDias : '—'}</td>
                <td style="color:#64748b;font-size:13px">
                  <c:choose>
                    <c:when test="${empty p.observaciones}">—</c:when>
                    <c:otherwise><c:out value="${p.observaciones}"/></c:otherwise>
                  </c:choose>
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

<footer class="main-footer">
  <span>🏥 NurseLogic</span> &middot; © 2026 NurseLogic · Todos los derechos reservados.
</footer>
<script src="${pageContext.request.contextPath}/assets/js/theme-ui.js"></script>
</main>
</body>
</html>