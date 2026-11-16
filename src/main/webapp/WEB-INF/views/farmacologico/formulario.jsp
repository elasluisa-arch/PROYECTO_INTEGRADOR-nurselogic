<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Cálculo Farmacológico"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>💊 Cálculo Farmacológico</h2>
      <p>Calculadora de dosis y velocidad de goteo IV</p>
    </div>
    <a href="${pageContext.request.contextPath}/farmacologico" class="btn btn-ghost">↺ Limpiar</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div style="display:grid;grid-template-columns:1fr 340px;gap:22px;align-items:start">

      <!-- Formulario -->
      <form method="post" action="${pageContext.request.contextPath}/farmacologico">

        <!-- Paciente y Medicamento -->
        <div class="card" style="margin-bottom:20px">
          <div class="card-header"><h3>👤 Paciente y Medicamento</h3></div>
          <div class="card-body">
            <div class="form-grid">
              <div class="form-group">
                <label for="idPaciente">Paciente *</label>
                <select id="idPaciente" name="idPaciente" class="form-control" required>
                  <option value="">-- Seleccionar paciente --</option>
                  <c:forEach var="p" items="${pacientes}">
                    <option value="${p.idPaciente}"
                      ${idPacienteSeleccionado eq p.idPaciente ? 'selected' : ''}>
                      ${p.cedula} – ${p.nombreCompleto}
                    </option>
                  </c:forEach>
                </select>
              </div>
              <div class="form-group">
                <label for="idMedicamento">Medicamento</label>
                <select id="idMedicamento" name="idMedicamento" class="form-control">
                  <option value="">-- Sin medicamento --</option>
                  <c:forEach var="m" items="${medicamentos}">
                    <option value="${m.idMedicamento}">${m.descripcionCompleta}</option>
                  </c:forEach>
                </select>
              </div>
            </div>
          </div>
        </div>

        <!-- Dosis -->
        <div class="card" style="margin-bottom:20px">
          <div class="card-header"><h3>💉 Dosis Prescrita</h3></div>
          <div class="card-body">
            <div class="form-grid">
              <div class="form-group">
                <label for="dosisPrescrita">Dosis Prescrita</label>
                <input id="dosisPrescrita" name="dosisPrescrita" type="number"
                       step="0.01" min="0" class="form-control" placeholder="Ej: 500">
              </div>
              <div class="form-group">
                <label for="dosisUnidad">Unidad de Dosis</label>
                <select id="dosisUnidad" name="dosisUnidad" class="form-control">
                  <option value="mg">mg – Miligramos</option>
                  <option value="mcg">mcg – Microgramos</option>
                  <option value="g">g – Gramos</option>
                  <option value="UI">UI – Unidades Internacionales</option>
                  <option value="mEq">mEq – Miliequivalentes</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        <!-- Goteo IV -->
        <div class="card" style="margin-bottom:24px">
          <div class="card-header"><h3>💧 Velocidad de Goteo IV</h3></div>
          <div class="card-body">
            <div class="form-grid">
              <div class="form-group">
                <label for="volumenMl">Volumen Total (mL) *</label>
                <input id="volumenMl" name="volumenMl" type="number"
                       step="0.1" min="1" class="form-control" placeholder="Ej: 500" required>
              </div>
              <div class="form-group">
                <label for="horasTotales">Horas Totales *</label>
                <input id="horasTotales" name="horasTotales" type="number"
                       step="0.5" min="0.5" class="form-control" placeholder="Ej: 8" required>
              </div>
              <div class="form-group">
                <label for="tipoGoteo">Tipo de Gotero</label>
                <select id="tipoGoteo" name="tipoGoteo" class="form-control" id="tipoGoteo"
                        onchange="mostrarFactor(this.value)">
                  <option value="MACRO">MACRO (Factor 20 gotas/mL)</option>
                  <option value="MICRO">MICRO (Factor 60 microgotas/mL)</option>
                </select>
              </div>
            </div>
            <div class="alert-box alert-info" style="margin-top:14px">
              💡 <strong>Fórmula:</strong>
              Gotas/min = (Volumen mL × Factor) ÷ (Horas × 60)
            </div>
          </div>
        </div>

        <div style="display:flex;justify-content:flex-end">
          <button type="submit" class="btn btn-primary btn-lg">
            🧮 Calcular y Guardar
          </button>
        </div>
      </form>

      <!-- Panel de referencia -->
      <div>
        <div class="card">
          <div class="card-header"><h3>📖 Referencia</h3></div>
          <div class="card-body">
            <div class="form-section">
              <div class="form-section-title">💧 Tipos de Gotero</div>
              <table style="width:100%;font-size:13px;border-collapse:collapse">
                <tr style="border-bottom:1px solid #e2e8f0">
                  <td style="padding:8px 0;font-weight:600">MACRO</td>
                  <td style="padding:8px 0;color:#64748b">20 gotas/mL</td>
                </tr>
                <tr>
                  <td style="padding:8px 0;font-weight:600">MICRO</td>
                  <td style="padding:8px 0;color:#64748b">60 microgotas/mL</td>
                </tr>
              </table>
            </div>

            <div class="form-section">
              <div class="form-section-title">🧮 Fórmula</div>
              <div style="background:#fff;border:1px solid #e2e8f0;border-radius:8px;padding:14px;text-align:center">
                <div style="font-size:13px;color:#475569;margin-bottom:6px">Gotas / minuto</div>
                <div style="font-size:15px;font-weight:600;color:var(--primary)">
                  = (Vol × Factor) ÷ (h × 60)
                </div>
                <hr style="margin:10px 0;border-color:#f1f5f9">
                <div style="font-size:13px;color:#475569;margin-bottom:6px">Microgotas / minuto</div>
                <div style="font-size:15px;font-weight:600;color:var(--primary)">
                  = Gotas/min × 3
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</main>
</body>
</html>
