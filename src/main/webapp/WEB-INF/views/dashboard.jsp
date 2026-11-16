<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Dashboard"); %>
<%@ include file="includes/header.jsp" %>

  <!-- TOPBAR -->
  <div class="topbar">
    <div class="topbar-title">
      <h2>📊 Dashboard</h2>
      <p>Resumen general del sistema clínico</p>
    </div>
    <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva" class="btn btn-accent">
      ➕ Nueva Evaluación
    </a>
  </div>

  <div class="page-body">

    <!-- Flash messages -->
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>

    <!-- STATS -->
    <div class="stats-grid">
      <div class="stat-card blue">
        <div class="stat-icon">👥</div>
        <div>
          <div class="stat-value">${totalPacientes}</div>
          <div class="stat-label">Pacientes Registrados</div>
        </div>
      </div>
      <div class="stat-card green">
        <div class="stat-icon">🩺</div>
        <div>
          <div class="stat-value">${totalEvaluaciones}</div>
          <div class="stat-label">Evaluaciones Clínicas</div>
        </div>
      </div>
      <div class="stat-card red">
        <div class="stat-icon">🚨</div>
        <div>
          <div class="stat-value">${alertasSeveras}</div>
          <div class="stat-label">Alertas Severas</div>
        </div>
      </div>
      <div class="stat-card orange">
        <div class="stat-icon">💊</div>
        <div>
          <div class="stat-value">${totalCalculos}</div>
          <div class="stat-label">Cálculos Farmacológicos</div>
        </div>
      </div>
    </div>

    <!-- ACCIONES RÁPIDAS + ALERTAS RECIENTES -->
    <div style="display:grid;grid-template-columns:1fr 2fr;gap:22px">

      <!-- Acciones rápidas -->
      <div class="card">
        <div class="card-header"><h3>⚡ Acciones Rápidas</h3></div>
        <div class="card-body" style="display:flex;flex-direction:column;gap:10px">
          <a href="${pageContext.request.contextPath}/pacientes?action=nuevo"
             class="btn btn-primary" style="justify-content:center">👥 Nuevo Paciente</a>
          <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva"
             class="btn btn-accent" style="justify-content:center">🩺 Nueva Evaluación</a>
          <a href="${pageContext.request.contextPath}/farmacologico"
             class="btn btn-success" style="justify-content:center">💊 Calcular Dosis</a>
          <a href="${pageContext.request.contextPath}/medicamentos?action=nuevo"
             class="btn btn-ghost" style="justify-content:center">💉 Nuevo Medicamento</a>
        </div>
      </div>

      <!-- Alertas recientes -->
      <div class="card">
        <div class="card-header">
          <h3>🔔 Alertas Recientes</h3>
          <span style="font-size:12px;color:#94a3b8">${alertasRecientes.size()} alertas</span>
        </div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty alertasRecientes}">
              <p style="color:#94a3b8;text-align:center;padding:20px">Sin alertas recientes ✅</p>
            </c:when>
            <c:otherwise>
              <c:forEach var="a" items="${alertasRecientes}" end="7">
                <div class="alerta-item alerta-${a.nivel}">
                  <div>
                    <div class="alerta-nivel">${a.nivel}</div>
                    <div class="alerta-mensaje">${a.mensaje}</div>
                  </div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>

  </div>
</main>
</body>
</html>
