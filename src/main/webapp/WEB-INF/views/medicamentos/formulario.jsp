<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esEdicion" value="${not empty medicamento.idMedicamento}"/>
<% request.setAttribute("pageTitle","Medicamento"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>${esEdicion ? '✏ Editar Medicamento' : '➕ Nuevo Medicamento'}</h2>
      <p>${esEdicion ? 'Modificar datos del medicamento' : 'Agregar nuevo medicamento al catálogo'}</p>
    </div>
    <a href="${pageContext.request.contextPath}/medicamentos" class="btn btn-ghost">← Volver</a>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:600px;margin:0 auto">
      <div class="card-header"><h3>💉 Datos del Medicamento</h3></div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/medicamentos">
          <input type="hidden" name="action" value="${esEdicion ? 'actualizar' : 'guardar'}">
          <input type="hidden" name="idMedicamento" value="${medicamento.idMedicamento}">

          <div class="form-group" style="margin-bottom:16px">
            <label for="nombre">Nombre del Medicamento *</label>
            <input id="nombre" name="nombre" type="text" class="form-control"
                   placeholder="Ej: Ceftriaxona" required value="${medicamento.nombre}">
          </div>

          <div class="form-group" style="margin-bottom:16px">
            <label for="concentracion">Concentración (descripción)</label>
            <input id="concentracion" name="concentracion" type="text" class="form-control"
                   placeholder="Ej: 1g/10mL" value="${medicamento.concentracion}">
          </div>

          <div class="form-grid" style="margin-bottom:24px">
            <div class="form-group">
              <label for="concentracionValor">Valor Concentración</label>
              <input id="concentracionValor" name="concentracionValor" type="number"
                     step="0.0001" min="0" class="form-control"
                     placeholder="Ej: 1000" value="${medicamento.concentracionValor}">
            </div>
            <div class="form-group">
              <label for="concentracionUnid">Unidad</label>
              <select id="concentracionUnid" name="concentracionUnid" class="form-control">
                <option value="" ${empty medicamento.concentracionUnid ? 'selected' : ''}>-- Unidad --</option>
                <option value="mg" ${medicamento.concentracionUnid eq 'mg' ? 'selected' : ''}>mg</option>
                <option value="g"  ${medicamento.concentracionUnid eq 'g'  ? 'selected' : ''}>g</option>
                <option value="mcg"${medicamento.concentracionUnid eq 'mcg'? 'selected' : ''}>mcg</option>
                <option value="UI" ${medicamento.concentracionUnid eq 'UI' ? 'selected' : ''}>UI</option>
                <option value="mEq"${medicamento.concentracionUnid eq 'mEq'? 'selected' : ''}>mEq</option>
              </select>
            </div>
          </div>

          <div style="display:flex;gap:12px;justify-content:flex-end">
            <a href="${pageContext.request.contextPath}/medicamentos" class="btn btn-ghost">Cancelar</a>
            <button type="submit" class="btn btn-primary">
              ${esEdicion ? '💾 Actualizar' : '✅ Registrar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
</body>
</html>
