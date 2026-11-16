<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Resultado Evaluación"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🩺 Resultado de Evaluación #${evaluacion.idEvaluacion}</h2>
      <p>Paciente: <strong>${paciente.nombreCompleto}</strong> &nbsp;|&nbsp; Cédula: ${paciente.cedula}</p>
    </div>
    <div style="display:flex;gap:10px">
      <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva&idPaciente=${paciente.idPaciente}"
         class="btn btn-accent">➕ Nueva Evaluación</a>
      <a href="${pageContext.request.contextPath}/evaluaciones" class="btn btn-ghost">← Volver</a>
    </div>
  </div>

  <div class="page-body">
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:22px;margin-bottom:22px">

      <!-- Signos Vitales -->
      <div class="card">
        <div class="card-header"><h3>❤️ Signos Vitales</h3></div>
        <div class="card-body">
          <table style="width:100%;border-collapse:collapse">
            <tr style="border-bottom:1px solid #f1f5f9">
              <td style="padding:10px 0;color:#64748b;font-size:13px">🌡 Temperatura</td>
              <td style="font-weight:600;text-align:right">${evaluacion.temperatura} °C</td>
            </tr>
            <tr style="border-bottom:1px solid #f1f5f9">
              <td style="padding:10px 0;color:#64748b;font-size:13px">💓 Presión Arterial</td>
              <td style="font-weight:600;text-align:right">
                ${evaluacion.presionSistolica}/${evaluacion.presionDiastolica} mmHg
              </td>
            </tr>
            <tr style="border-bottom:1px solid #f1f5f9">
              <td style="padding:10px 0;color:#64748b;font-size:13px">❤️ Frec. Cardíaca</td>
              <td style="font-weight:600;text-align:right">${evaluacion.frecuenciaCardiaca} lpm</td>
            </tr>
            <tr style="border-bottom:1px solid #f1f5f9">
              <td style="padding:10px 0;color:#64748b;font-size:13px">🫁 Frec. Respiratoria</td>
              <td style="font-weight:600;text-align:right">${evaluacion.frecuenciaRespiratoria} rpm</td>
            </tr>
            <tr style="border-bottom:1px solid #f1f5f9">
              <td style="padding:10px 0;color:#64748b;font-size:13px">🩸 SpO₂</td>
              <td style="font-weight:600;text-align:right">${evaluacion.saturacionOxigeno} %</td>
            </tr>
            <tr>
              <td style="padding:10px 0;color:#64748b;font-size:13px">🍬 Glicemia</td>
              <td style="font-weight:600;text-align:right">${evaluacion.glicemia} mg/dL</td>
            </tr>
          </table>
        </div>
      </div>

      <!-- IMC y Glasgow -->
      <div style="display:flex;flex-direction:column;gap:18px">
        <div class="card">
          <div class="card-header"><h3>⚖️ Índice de Masa Corporal</h3></div>
          <div class="card-body" style="text-align:center">
            <div style="font-size:42px;font-weight:700;color:var(--primary)">${evaluacion.imc}</div>
            <div style="font-size:13px;color:#94a3b8;margin:4px 0">kg/m²</div>
            <span class="badge badge-${evaluacion.clasificacionImc eq 'Normal' ? 'normal' : 'leve'}"
                  style="font-size:13px;padding:6px 16px">
              ${evaluacion.clasificacionImc}
            </span>
            <div style="font-size:12px;color:#94a3b8;margin-top:8px">
              Peso: ${evaluacion.peso} kg &nbsp;|&nbsp; Talla: ${evaluacion.estatura} m
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-header"><h3>🧠 Escala de Glasgow</h3></div>
          <div class="card-body" style="text-align:center">
            <div style="font-size:42px;font-weight:700;color:var(--primary)">${evaluacion.totalGlasgow}</div>
            <div style="font-size:13px;color:#94a3b8;margin:4px 0">/ 15 puntos</div>
            <span class="badge badge-${evaluacion.totalGlasgow >= 13 ? 'normal' : evaluacion.totalGlasgow >= 9 ? 'leve' : 'severo'}"
                  style="font-size:13px;padding:6px 16px">
              ${evaluacion.clasificacionGlasgow}
            </span>
            <div style="font-size:12px;color:#94a3b8;margin-top:8px">
              O:${evaluacion.ocular} V:${evaluacion.verbal} M:${evaluacion.motora}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Alertas Generadas -->
    <div class="card">
      <div class="card-header">
        <h3>🔔 Alertas Clínicas Generadas</h3>
        <span style="font-size:12px;color:#94a3b8">${alertas.size()} alertas</span>
      </div>
      <div class="card-body">
        <c:choose>
          <c:when test="${empty alertas}">
            <div style="text-align:center;padding:30px;color:#94a3b8">
              ✅ Sin alertas – Todos los parámetros dentro del rango normal
            </div>
          </c:when>
          <c:otherwise>
            <c:forEach var="a" items="${alertas}">
              <div class="alerta-item alerta-${a.nivel}">
                <div style="flex:1">
                  <div class="alerta-nivel"
                       style="color:${a.colorHex}">${a.nivel}</div>
                  <div class="alerta-mensaje">${a.mensaje}</div>
                </div>
                <div style="font-size:11px;color:#94a3b8;white-space:nowrap">${a.valor}</div>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </div>

    <!-- Acciones -->
    <div style="display:flex;gap:12px;margin-top:20px">
      <a href="${pageContext.request.contextPath}/farmacologico?idPaciente=${paciente.idPaciente}"
         class="btn btn-success">💊 Calcular Medicamento</a>
      <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">👥 Ver Pacientes</a>
    </div>

  </div>
</main>
</body>
</html>
