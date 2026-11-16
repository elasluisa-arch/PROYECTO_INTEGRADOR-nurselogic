<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.time.LocalDate" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", "Asignar Patología"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>Asignar Patología/Alergia</h2>
      <p>Añadir historial médico al paciente</p>
    </div>
    <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:700px;margin:0 auto">
      <div class="card-header">
        <h3>Formulario de Asignación</h3>
      </div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/pacientes-patologias" id="formAsignacion">
          
          <div class="form-grid">
            <div class="form-group" style="grid-column: 1 / -1;">
              <label for="idPaciente">Paciente *</label>
              <select id="idPaciente" name="idPaciente" class="form-control" required>
                <option value="">-- Seleccionar Paciente --</option>
                <c:if test="${not empty paciente}">
                   <option value="${paciente.idPaciente}" selected>${paciente.nombres} ${paciente.apellidos} - ${paciente.cedula}</option>
                </c:if>
                <c:if test="${empty paciente}">
                  <c:forEach var="p" items="${pacientes}">
                    <option value="${p.idPaciente}">${p.nombres} ${p.apellidos} - ${p.cedula}</option>
                  </c:forEach>
                </c:if>
              </select>
            </div>

            <div class="form-group" style="grid-column: 1 / -1;">
              <label for="idPatologia" style="display:flex;justify-content:space-between;align-items:center;">
                <span>Patología o Alergia *</span>
                <a href="${pageContext.request.contextPath}/patologias?action=nuevo" style="font-size:12px;color:var(--h-blue);text-decoration:none;">➕ Nueva Patología</a>
              </label>
              <select id="idPatologia" name="idPatologia" class="form-control" required>
                <option value="">-- Seleccionar Patología --</option>
                <c:forEach var="pat" items="${patologias}">
                  <option value="${pat.idPatologia}">${pat.codigoCie} - ${pat.nombre}</option>
                </c:forEach>
              </select>
            </div>

            <div class="form-group">
              <label for="fechaDiagnostico">Fecha de Diagnóstico</label>
              <input type="date" id="fechaDiagnostico" name="fechaDiagnostico" class="form-control"
                     max="<%= java.time.LocalDate.now() %>">
            </div>

            <div class="form-group" style="grid-column: 1 / -1;">
              <label for="observaciones">Observaciones</label>
              <textarea id="observaciones" name="observaciones" class="form-control" rows="3" placeholder="Añadir comentarios..."></textarea>
            </div>
          </div>

          <div style="display:flex;gap:12px;justify-content:flex-end;margin-top:24px">
            <button type="submit" class="btn btn-primary">✅ Guardar Asignación</button>
          </div>
        </form>
      </div>
    </div>
  </div>
<script>
  (function () {
    var formulario = document.getElementById('formAsignacion');
    var hayCambiosSinGuardar = false;

    formulario.addEventListener('input', function () {
      hayCambiosSinGuardar = true;
    });

    formulario.addEventListener('change', function () {
      hayCambiosSinGuardar = true;
    });

    formulario.addEventListener('submit', function () {
      hayCambiosSinGuardar = false;
    });

    window.addEventListener('beforeunload', function (e) {
      if (hayCambiosSinGuardar) {
        e.preventDefault();
        e.returnValue = '';
      }
    });
  })();
</script>
</main>
</body>
</html>
