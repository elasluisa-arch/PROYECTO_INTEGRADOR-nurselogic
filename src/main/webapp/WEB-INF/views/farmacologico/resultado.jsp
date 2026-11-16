<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Resultado Cálculo Farmacológico"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>💊 Resultado del Cálculo Farmacológico</h2>
      <p>Paciente: <strong>${paciente.nombreCompleto}</strong></p>
    </div>
    <div style="display:flex;gap:10px">
      <a href="${pageContext.request.contextPath}/farmacologico?idPaciente=${paciente.idPaciente}"
         class="btn btn-accent">🔄 Nuevo Cálculo</a>
      <a href="${pageContext.request.contextPath}/farmacologico?action=historial" class="btn btn-ghost">← Historial</a>
    </div>
  </div>

  <div class="page-body" style="max-width:800px;margin:0 auto">
    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>

    <!-- Resultado Principal -->
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:18px;margin-bottom:22px">
      <div class="result-card">
        <div class="result-value">${calculo.gotasMinuto}</div>
        <div class="result-label">💧 Gotas por Minuto</div>
      </div>
      <div class="result-card" style="background:linear-gradient(135deg,#059669 0%,#10b981 100%)">
        <div class="result-value">${calculo.microgotasMinuto}</div>
        <div class="result-label">💧 Microgotas por Minuto</div>
      </div>
    </div>

    <!-- Detalle del cálculo -->
    <div class="card" style="margin-bottom:20px">
      <div class="card-header"><h3>📋 Detalle del Cálculo</h3></div>
      <div class="card-body">
        <div class="result-grid">
          <div class="result-item">
            <div class="val">${calculo.volumenMl} mL</div>
            <div class="lbl">Volumen Total</div>
          </div>
          <div class="result-item">
            <div class="val">${calculo.horasTotales} h</div>
            <div class="lbl">Duración</div>
          </div>
          <div class="result-item">
            <div class="val">${calculo.tipoGoteo}</div>
            <div class="lbl">Tipo de Gotero</div>
          </div>
          <div class="result-item">
            <div class="val">${calculo.factorGoteo}</div>
            <div class="lbl">Factor (gotas/mL)</div>
          </div>
        </div>

        <c:if test="${not empty calculo.dosisPrescrita}">
          <div class="alert-box alert-info" style="margin-top:12px">
            💉 Dosis prescrita: <strong>${calculo.dosisPrescrita} ${calculo.dosisUnidad}</strong>
            <c:if test="${not empty medicamento}">
              &nbsp;—&nbsp; Medicamento: <strong>${medicamento.descripcionCompleta}</strong>
            </c:if>
          </div>
        </c:if>
      </div>
    </div>

    <!-- Fórmula utilizada -->
    <div class="card" style="margin-bottom:20px">
      <div class="card-header"><h3>🧮 Fórmula Aplicada</h3></div>
      <div class="card-body" style="font-size:14px;color:#475569;line-height:1.8">
        <c:choose>
          <c:when test="${calculo.factorGoteo == 20}">
            <p><strong>Gotas/min</strong> = (${calculo.volumenMl} mL × 20) ÷ (${calculo.horasTotales} h × 60) = <span style="color:var(--primary);font-weight:700">${calculo.gotasMinuto}</span></p>
            <p><strong>Microgotas/min</strong> = ${calculo.gotasMinuto} × 3 = <span style="color:var(--success);font-weight:700">${calculo.microgotasMinuto}</span></p>
          </c:when>
          <c:when test="${calculo.factorGoteo == 60}">
            <p><strong>Microgotas/min</strong> = (${calculo.volumenMl} mL × 60) ÷ (${calculo.horasTotales} h × 60) = <span style="color:var(--success);font-weight:700">${calculo.microgotasMinuto}</span></p>
            <p><strong>Gotas/min</strong> = ${calculo.microgotasMinuto} ÷ 3 = <span style="color:var(--primary);font-weight:700">${calculo.gotasMinuto}</span></p>
          </c:when>
        </c:choose>
        <p>Los resultados se redondean a dos decimales.</p>
      </div>
    </div>

    <!-- Info de registro -->
    <div style="text-align:center;color:#94a3b8;font-size:12px;margin-top:12px">
      Calculado el: ${calculo.fechaRegistro} &nbsp;|&nbsp; ID Registro: #${calculo.idCalculo}
    </div>

  </div>
</main>
</body>
</html>
