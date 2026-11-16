<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Historial de Paciente"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>📋 Historial Clínico</h2>
      <p>Paciente: <strong>${paciente.nombreCompleto}</strong> &nbsp;|&nbsp; Cédula: ${paciente.cedula}</p>
    </div>
    <div style="display:flex;gap:10px">
      <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva&idPaciente=${paciente.idPaciente}"
         class="btn btn-accent">➕ Nueva Evaluación</a>
      <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">← Volver</a>
    </div>
  </div>

  <div class="page-body">

    <%-- Datos del paciente --%>
    <div class="card" style="margin-bottom:22px">
      <div class="card-header"><h3>👤 Datos del Paciente</h3></div>
      <div class="card-body">
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:16px">
          <div>
            <div style="font-size:12px;color:#94a3b8">Nombre completo</div>
            <div style="font-weight:600">${paciente.nombreCompleto}</div>
          </div>
          <div>
            <div style="font-size:12px;color:#94a3b8">Cédula</div>
            <div style="font-weight:600">${paciente.cedula}</div>
          </div>
          <div>
            <div style="font-size:12px;color:#94a3b8">Fecha de nacimiento</div>
            <div style="font-weight:600">${paciente.fechaNacimiento}</div>
          </div>
          <div>
            <div style="font-size:12px;color:#94a3b8">Sexo</div>
            <div style="font-weight:600">
              <c:choose>
                <c:when test="${paciente.sexo eq 'M'}">♂ Masculino</c:when>
                <c:otherwise>♀ Femenino</c:otherwise>
              </c:choose>
            </div>
          </div>
          <div>
            <div style="font-size:12px;color:#94a3b8">Teléfono</div>
            <div style="font-weight:600">${not empty paciente.telefono ? paciente.telefono : '—'}</div>
          </div>
          <div>
            <div style="font-size:12px;color:#94a3b8">Email</div>
            <div style="font-weight:600">${not empty paciente.email ? paciente.email : '—'}</div>
          </div>
        </div>
      </div>
    </div>

    <%-- Resumen --%>
    <div style="display:flex;gap:16px;margin-bottom:22px">
      <div class="card" style="flex:1;text-align:center">
        <div class="card-body" style="padding:16px">
          <div style="font-size:28px;font-weight:700;color:var(--primary)">${evaluaciones.size()}</div>
          <div style="font-size:12px;color:#94a3b8">Evaluaciones</div>
        </div>
      </div>
      <div class="card" style="flex:1;text-align:center">
        <div class="card-body" style="padding:16px">
          <c:set var="totalPrescs" value="0"/>
          <c:forEach var="entry" items="${prescPorEval}">
            <c:set var="totalPrescs" value="${totalPrescs + entry.value.size()}"/>
          </c:forEach>
          <div style="font-size:28px;font-weight:700;color:var(--primary)">${totalPrescs}</div>
          <div style="font-size:12px;color:#94a3b8">Prescripciones</div>
        </div>
      </div>
      <div class="card" style="flex:1;text-align:center">
        <div class="card-body" style="padding:16px">
          <c:set var="totalCalcs" value="0"/>
          <c:forEach var="entry" items="${calcPorEval}">
            <c:set var="totalCalcs" value="${totalCalcs + entry.value.size()}"/>
          </c:forEach>
          <div style="font-size:28px;font-weight:700;color:var(--primary)">${totalCalcs}</div>
          <div style="font-size:12px;color:#94a3b8">Cálculos farmacológicos</div>
        </div>
      </div>
    </div>

    <%-- Evaluaciones agrupadas --%>
    <c:choose>
      <c:when test="${empty evaluaciones}">
        <div class="card">
          <div class="card-body" style="text-align:center;padding:40px;color:#94a3b8">
            <p style="font-size:18px">📭 No hay evaluaciones registradas para este paciente</p>
            <a href="${pageContext.request.contextPath}/evaluaciones?action=nueva&idPaciente=${paciente.idPaciente}"
               class="btn btn-accent" style="margin-top:12px">➕ Crear primera evaluación</a>
          </div>
        </div>
      </c:when>
      <c:otherwise>
        <c:forEach var="ev" items="${evaluaciones}" varStatus="s">
          <div class="card" style="margin-bottom:22px">
            <div class="card-header" style="flex-wrap:wrap;gap:8px">
              <h3>🩺 Evaluación #${ev.idEvaluacion}</h3>
              <div style="display:flex;align-items:center;gap:10px">
                <span style="font-size:12px;color:#94a3b8">
                  📅 ${ev.fechaRegistro.toLocalDate()}
                </span>
                <a href="${pageContext.request.contextPath}/evaluaciones?action=ver&id=${ev.idEvaluacion}"
                   class="btn btn-ghost btn-sm">Ver detalle</a>
              </div>
            </div>
            <div class="card-body">

              <%-- Diagnóstico y Motivo --%>
              <c:if test="${not empty ev.diagnostico || not empty ev.motivoConsulta}">
                <div style="margin-bottom:16px">
                  <c:if test="${not empty ev.motivoConsulta}">
                    <div style="font-size:13px;color:#64748b;margin-bottom:4px">
                      <strong>Motivo:</strong> ${ev.motivoConsulta}
                    </div>
                  </c:if>
                  <c:if test="${not empty ev.diagnostico}">
                    <div style="font-size:13px;color:#64748b">
                      <strong>Diagnóstico:</strong> ${ev.diagnostico}
                    </div>
                  </c:if>
                </div>
              </c:if>

              <%-- Signos vitales + IMC/Glasgow en grid --%>
              <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:16px">

                <%-- Signos vitales compactos --%>
                <div style="background:#f8fafc;border-radius:8px;padding:12px">
                  <div style="font-weight:600;font-size:13px;margin-bottom:8px;color:#475569">❤️ Signos Vitales</div>
                  <div style="display:grid;grid-template-columns:1fr 1fr;gap:6px;font-size:12px">
                    <div>🌡 <strong>${ev.temperatura}</strong> °C</div>
                    <div>💓 <strong>${ev.presionSistolica}/${ev.presionDiastolica}</strong> mmHg</div>
                    <div>❤️ <strong>${ev.frecuenciaCardiaca}</strong> lpm</div>
                    <div>🫁 <strong>${ev.frecuenciaRespiratoria}</strong> rpm</div>
                    <div>🩸 SpO₂ <strong>${ev.saturacionOxigeno}</strong>%</div>
                    <div>🍬 Glicemia <strong>${ev.glicemia}</strong> mg/dL</div>
                  </div>
                </div>

                <%-- IMC y Glasgow --%>
                <div style="display:flex;gap:12px">
                  <div style="flex:1;background:#f8fafc;border-radius:8px;padding:12px;text-align:center">
                    <div style="font-weight:600;font-size:13px;margin-bottom:6px;color:#475569">⚖️ IMC</div>
                    <div style="font-size:24px;font-weight:700;color:var(--primary)">${ev.imc}</div>
                    <span class="badge"
                          style="font-size:11px;padding:3px 10px;background-color:${ev.colorImc};color:white">
                      ${ev.clasificacionImc}
                    </span>
                  </div>
                  <div style="flex:1;background:#f8fafc;border-radius:8px;padding:12px;text-align:center">
                    <div style="font-weight:600;font-size:13px;margin-bottom:6px;color:#475569">🧠 Glasgow</div>
                    <div style="font-size:24px;font-weight:700;color:var(--primary)">${ev.totalGlasgow}/15</div>
                    <span class="badge"
                          style="font-size:11px;padding:3px 10px;background-color:${ev.colorGlasgow};color:white">
                      ${ev.clasificacionGlasgow}
                    </span>
                  </div>
                </div>
              </div>

              <%-- Prescripciones de esta evaluación --%>
              <c:set var="prescsEval" value="${prescPorEval[ev.idEvaluacion]}"/>
              <c:if test="${not empty prescsEval}">
                <div style="margin-bottom:12px">
                  <div style="font-weight:600;font-size:13px;margin-bottom:8px;color:#475569">
                    💊 Prescripciones (${prescsEval.size()})
                  </div>
                  <div style="display:grid;gap:8px">
                    <c:forEach var="presc" items="${prescsEval}">
                      <div style="border-left:4px solid #3b82f6;padding:10px 12px;background:#f8fafc;border-radius:4px">
                        <div style="font-weight:600;font-size:13px;color:#1e293b">
                          ${nombresMed[presc.idMedicamento]}
                        </div>
                        <div style="font-size:12px;color:#64748b;margin-top:2px">
                          <strong>Dosis:</strong> ${presc.dosis} |
                          <strong>Frecuencia:</strong> ${presc.frecuencia}
                          <c:if test="${not empty presc.duracionDias}">
                            | <strong>Duración:</strong> ${presc.duracionDias} días
                          </c:if>
                        </div>
                        <c:if test="${not empty presc.observaciones}">
                          <div style="font-size:11px;color:#94a3b8;margin-top:2px;font-style:italic">
                            📝 ${presc.observaciones}
                          </div>
                        </c:if>
                      </div>
                    </c:forEach>
                  </div>
                </div>
              </c:if>

              <%-- Cálculos farmacológicos de esta evaluación --%>
              <c:set var="calcsEval" value="${calcPorEval[ev.idEvaluacion]}"/>
              <c:if test="${not empty calcsEval}">
                <div>
                  <div style="font-weight:600;font-size:13px;margin-bottom:8px;color:#475569">
                    🧪 Cálculos Farmacológicos (${calcsEval.size()})
                  </div>
                  <div style="display:grid;gap:8px">
                    <c:forEach var="calc" items="${calcsEval}">
                      <div style="border-left:4px solid #22c55e;padding:10px 12px;background:#f0fdf4;border-radius:4px">
                        <div style="font-weight:600;font-size:13px;color:#1e293b">
                          <c:choose>
                            <c:when test="${not empty calc.idMedicamento}">
                              ${nombresMed[calc.idMedicamento]}
                            </c:when>
                            <c:otherwise>Cálculo de goteo</c:otherwise>
                          </c:choose>
                        </div>
                        <div style="font-size:12px;color:#64748b;margin-top:2px">
                          <c:if test="${not empty calc.volumenMl}">
                            <strong>Volumen:</strong> ${calc.volumenMl} mL |
                          </c:if>
                          <c:if test="${not empty calc.horasTotales}">
                            <strong>Horas:</strong> ${calc.horasTotales}h |
                          </c:if>
                          <c:if test="${not empty calc.gotasMinuto}">
                            <strong>Goteo:</strong> ${calc.gotasMinuto} gotas/min
                          </c:if>
                          <c:if test="${not empty calc.microgotasMinuto}">
                            | ${calc.microgotasMinuto} µgotas/min
                          </c:if>
                        </div>
                      </div>
                    </c:forEach>
                  </div>
                </div>
              </c:if>

              <%-- Si no tiene ni prescripciones ni cálculos --%>
              <c:if test="${empty prescsEval && empty calcsEval}">
                <div style="font-size:12px;color:#94a3b8;font-style:italic">
                  Sin prescripciones ni cálculos registrados en esta evaluación.
                </div>
              </c:if>

            </div>
          </div>
        </c:forEach>
      </c:otherwise>
    </c:choose>

  </div>
</main>
</body>
</html>
