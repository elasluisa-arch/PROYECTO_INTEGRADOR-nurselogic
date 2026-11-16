<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Nueva Evaluación Clínica"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>🩺 Nueva Evaluación Clínica</h2>
      <p>Registro de signos vitales y parámetros clínicos</p>
    </div>
    <a href="${pageContext.request.contextPath}/evaluaciones" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/evaluaciones" style="max-width:900px;margin:0 auto">

      <!-- Paciente -->
      <div class="card" style="margin-bottom:20px">
        <div class="card-header"><h3>👤 Paciente</h3></div>
        <div class="card-body">
          <div class="form-group">
            <label for="idPaciente">Seleccionar Paciente *</label>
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
        </div>
      </div>

      <!-- Signos Vitales -->
      <div class="card" style="margin-bottom:20px">
        <div class="card-header"><h3>❤️ Signos Vitales</h3></div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-group">
              <label for="temperatura">Temperatura (°C)</label>
              <input id="temperatura" name="temperatura" type="number"
                     step="0.1" min="30" max="45" class="form-control" placeholder="Ej: 36.5">
            </div>
            <div class="form-group">
              <label for="presionSistolica">P. Sistólica (mmHg)</label>
              <input id="presionSistolica" name="presionSistolica" type="number"
                     min="60" max="250" class="form-control" placeholder="Ej: 120">
            </div>
            <div class="form-group">
              <label for="presionDiastolica">P. Diastólica (mmHg)</label>
              <input id="presionDiastolica" name="presionDiastolica" type="number"
                     min="40" max="150" class="form-control" placeholder="Ej: 80">
            </div>
            <div class="form-group">
              <label for="frecuenciaCardiaca">Frec. Cardíaca (lpm)</label>
              <input id="frecuenciaCardiaca" name="frecuenciaCardiaca" type="number"
                     min="20" max="250" class="form-control" placeholder="Ej: 72">
            </div>
            <div class="form-group">
              <label for="frecuenciaRespiratoria">Frec. Respiratoria (rpm)</label>
              <input id="frecuenciaRespiratoria" name="frecuenciaRespiratoria" type="number"
                     min="5" max="60" class="form-control" placeholder="Ej: 16">
            </div>
            <div class="form-group">
              <label for="saturacionOxigeno">SpO₂ (%)</label>
              <input id="saturacionOxigeno" name="saturacionOxigeno" type="number"
                     step="0.1" min="50" max="100" class="form-control" placeholder="Ej: 98">
            </div>
            <div class="form-group">
              <label for="glicemia">Glicemia (mg/dL)</label>
              <input id="glicemia" name="glicemia" type="number"
                     step="0.1" min="20" max="800" class="form-control" placeholder="Ej: 90">
            </div>
          </div>
        </div>
      </div>

      <!-- Antropometría -->
      <div class="card" style="margin-bottom:20px">
        <div class="card-header"><h3>⚖️ Antropometría</h3></div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-group">
              <label for="peso">Peso (kg)</label>
              <input id="peso" name="peso" type="number"
                     step="0.1" min="1" max="500" class="form-control" placeholder="Ej: 70.5">
            </div>
            <div class="form-group">
              <label for="estatura">Estatura (m)</label>
              <input id="estatura" name="estatura" type="number"
                     step="0.01" min="0.5" max="2.5" class="form-control" placeholder="Ej: 1.70">
            </div>
          </div>
          <p style="font-size:12px;color:#94a3b8;margin-top:8px">
            💡 El IMC se calculará automáticamente.
          </p>
        </div>
      </div>

      <!-- Escala de Glasgow -->
      <div class="card" style="margin-bottom:24px">
        <div class="card-header"><h3>🧠 Escala de Glasgow</h3></div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-group">
              <label for="ocular">Apertura Ocular (1-4)</label>
              <select id="ocular" name="ocular" class="form-control">
                <option value="">-- Seleccionar --</option>
                <option value="4">4 – Espontánea</option>
                <option value="3">3 – A la voz</option>
                <option value="2">2 – Al dolor</option>
                <option value="1">1 – Sin respuesta</option>
              </select>
            </div>
            <div class="form-group">
              <label for="verbal">Respuesta Verbal (1-5)</label>
              <select id="verbal" name="verbal" class="form-control">
                <option value="">-- Seleccionar --</option>
                <option value="5">5 – Orientado</option>
                <option value="4">4 – Confuso</option>
                <option value="3">3 – Palabras inapropiadas</option>
                <option value="2">2 – Sonidos incomprensibles</option>
                <option value="1">1 – Sin respuesta</option>
              </select>
            </div>
            <div class="form-group">
              <label for="motora">Respuesta Motora (1-6)</label>
              <select id="motora" name="motora" class="form-control">
                <option value="">-- Seleccionar --</option>
                <option value="6">6 – Obedece órdenes</option>
                <option value="5">5 – Localiza el dolor</option>
                <option value="4">4 – Retirada al dolor</option>
                <option value="3">3 – Flexión patológica</option>
                <option value="2">2 – Extensión patológica</option>
                <option value="1">1 – Sin respuesta</option>
              </select>
            </div>
          </div>
          <p style="font-size:12px;color:#94a3b8;margin-top:8px">
            💡 El puntaje total y clasificación Glasgow se calculan automáticamente.
          </p>
        </div>
      </div>

      <div style="display:flex;gap:12px;justify-content:flex-end">
        <a href="${pageContext.request.contextPath}/evaluaciones" class="btn btn-ghost">Cancelar</a>
        <button type="submit" class="btn btn-primary btn-lg">
          🩺 Registrar Evaluación y Generar Alertas
        </button>
      </div>
    </form>
  </div>
</main>
</body>
</html>
