<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Nueva Prescripción"); %>
<%@ include file="../includes/header.jsp" %>

<% String hoy = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()); %>

<div class="topbar">
  <div class="topbar-title">
    <h2>💊 Nueva Prescripción Médica</h2>
    <p>Registra los medicamentos recetados en esta evaluación</p>
  </div>
  <a href="${pageContext.request.contextPath}/evaluaciones" class="btn btn-ghost">← Volver</a>
</div>

<div class="page-body">

  <c:if test="${not empty error}">
    <div class="alert-box alert-error">⚠ <c:out value="${error}"/></div>
  </c:if>

  <div class="card" style="max-width:680px;margin:0 auto">
    <div class="card-header">
      <h3>📋 Datos de la Prescripción</h3>
    </div>
    <div class="card-body">
      <form method="post" action="${pageContext.request.contextPath}/prescripciones">

        <%-- Evaluación asociada --%>
        <div class="form-section">
          <div class="form-section-title">🩺 Evaluación Clínica</div>
          <c:choose>
            <c:when test="${not empty evaluacion}">
              <input type="hidden" name="idEvaluacion" value="${evaluacion.idEvaluacion}"/>
              <div class="form-group">
                <label>Evaluación asociada</label>
                <input type="text" class="form-control" readonly
                       value="Evaluación #${evaluacion.idEvaluacion} — ${evaluacion.diagnostico}"
                       style="background:#f1f5f9;color:#64748b">
              </div>
            </c:when>
            <c:otherwise>
              <div class="form-group">
                <label for="idEvaluacion">ID de Evaluación <span class="req">*</span></label>
                <input type="number" id="idEvaluacion" name="idEvaluacion" class="form-control"
                       required min="1" placeholder="Número de evaluación">
              </div>
            </c:otherwise>
          </c:choose>
        </div>

        <%-- Medicamentos múltiples --%>
        <div class="form-section">
          <div class="form-section-title">🩺 Medicamentos</div>
          <div id="medRows">
            <div class="med-row" style="margin-bottom:18px;padding-bottom:18px;border-bottom:1px dashed #e2e8f0">
              <div class="form-group">
                <label style="display:flex;justify-content:space-between;align-items:center;">
                  <span>Medicamento <span class="req">*</span></span>
                  <a href="${pageContext.request.contextPath}/medicamentos?action=nuevo" style="font-size:12px;color:var(--primary-light);text-decoration:none;">➕ Nuevo Medicamento</a>
                </label>
                <select name="idMedicamento" class="form-control medicamento-select" required>
                  <option value="">-- Seleccione un medicamento --</option>
                  <c:forEach var="m" items="${medicamentos}">
                    <option value="${m.idMedicamento}"
                            data-forma="<c:out value="${m.formaFarmaceutica}"/>"
                            data-vias="<c:out value="${m.viaAdministracion}"/>">
                      <c:out value="${m.nombre}"/> — <c:out value="${m.concentracion}"/>
                    </option>
                  </c:forEach>
                </select>
              </div>

              <%-- NUEVO: Vía de administración, filtrada dinámicamente --%>
              <div class="form-group via-admin-group" style="display:none">
                <label>Vía de administración <span class="req">*</span></label>
                <select name="viaAdministracion" class="form-control via-admin-select">
                  <option value="">-- Seleccione --</option>
                </select>
                <small class="via-admin-hint" style="color:#94a3b8;font-size:11px;display:none;margin-top:4px">
                  ⚠ Este medicamento solo puede administrarse por las vías indicadas.
                </small>
              </div>

              <div class="form-grid">
                <div class="form-group">
                  <label>Dosis <span class="req">*</span></label>
                  <input type="text" name="dosis" class="form-control dosis-input" required placeholder="Ej: 500mg, 1 tableta">
                </div>
                <div class="form-group">
                  <label>Frecuencia <span class="req">*</span></label>
                  <select name="frecuencia" class="form-control frecuencia-select" required>
                    <option value="">-- Seleccione --</option>
                    <option value="Cada 4 horas">Cada 4 horas</option>
                    <option value="Cada 6 horas">Cada 6 horas</option>
                    <option value="Cada 8 horas">Cada 8 horas</option>
                    <option value="Cada 12 horas">Cada 12 horas</option>
                    <option value="Una vez al día">Una vez al día</option>
                    <option value="Dos veces al día">Dos veces al día</option>
                    <option value="Tres veces al día">Tres veces al día</option>
                    <option value="Según necesidad">Según necesidad</option>
                    <option value="__otro__">Otro...</option>
                  </select>
                  <input type="text" name="frecuenciaOtro" class="form-control frecuencia-otro"
                         placeholder="Escriba la frecuencia personalizada..."
                         style="display:none;margin-top:6px">
                </div>
                <div class="form-group">
                  <label>Días de tratamiento <span class="req">*</span></label>
                  <input type="number" name="dias" class="form-control" required min="1" max="365" placeholder="Ej: 7">
                </div>
              </div>
              <div class="form-group" style="margin-top:14px">
                <label>Observaciones</label>
                <textarea name="observaciones" class="form-control" rows="2" placeholder="Indicaciones especiales..." style="resize:vertical"></textarea>
              </div>
              <button type="button" class="btn btn-danger btn-sm remove-row" style="margin-top:10px;">Quitar</button>
            </div>
          </div>
          <button type="button" id="addMedication" class="btn btn-ghost" style="margin-top:8px;">+ Añadir otro medicamento</button>
        </div>

        <script>
          // ── Mapas de referencia ──────────────────────────────
          var VIA_LABELS = {
            'IV': 'Intravenosa (IV)',
            'IM': 'Intramuscular (IM)',
            'SC': 'Subcutánea (SC)',
            'Oral': 'Oral'
          };

          var DOSIS_PLACEHOLDER = {
            'Tableta': 'Ej: 1 tableta, 500mg',
            'Ampolla': 'Ej: 1 ampolla, 2mL',
            'Vial': 'Ej: 1 vial, 1g',
            'Frasco': 'Ej: 1 frasco, 100mL',
            'Bolsa': 'Ej: 1 bolsa, 500mL',
            'Jeringa prellenada': 'Ej: 1 jeringa, 40mg',
            'Pluma/Vial': 'Ej: 1 pluma, 10 UI'
          };

          // ── Actualiza vía de administración y placeholder según medicamento ──
          function actualizarCamposMedicamento(selectMedicamento) {
            var row = selectMedicamento.closest('.med-row');
            var viaGroup = row.querySelector('.via-admin-group');
            var viaSelect = row.querySelector('.via-admin-select');
            var viaHint = row.querySelector('.via-admin-hint');
            var dosisInput = row.querySelector('.dosis-input');

            var opt = selectMedicamento.options[selectMedicamento.selectedIndex];
            var vias = opt ? (opt.getAttribute('data-vias') || '') : '';
            var forma = opt ? (opt.getAttribute('data-forma') || '') : '';

            // Reconstruir opciones de vía
            viaSelect.innerHTML = '<option value="">-- Seleccione --</option>';

            if (vias) {
              var listaVias = vias.split(',').map(function(v){ return v.trim(); }).filter(Boolean);
              listaVias.forEach(function(v) {
                var option = document.createElement('option');
                option.value = v;
                option.textContent = VIA_LABELS[v] || v;
                viaSelect.appendChild(option);
              });
              viaGroup.style.display = '';
              viaSelect.required = true;

              // Si solo hay una vía posible, seleccionarla automáticamente
              if (listaVias.length === 1) {
                viaSelect.value = listaVias[0];
              }
              viaHint.style.display = listaVias.length > 1 ? '' : 'none';
            } else {
              viaGroup.style.display = 'none';
              viaSelect.required = false;
            }

            // Actualizar placeholder de dosis según forma farmacéutica
            if (forma && DOSIS_PLACEHOLDER[forma]) {
              dosisInput.placeholder = DOSIS_PLACEHOLDER[forma];
            } else {
              dosisInput.placeholder = 'Ej: 500mg, 1 tableta';
            }
          }

          // Delegación de eventos: funciona incluso en filas añadidas dinámicamente
          document.addEventListener('change', function(e) {
            if (e.target && e.target.classList.contains('medicamento-select')) {
              actualizarCamposMedicamento(e.target);
            }
          });

          document.getElementById('addMedication').addEventListener('click', function() {
            var medRows = document.getElementById('medRows');
            var newRow = medRows.firstElementChild.cloneNode(true);
            newRow.querySelectorAll('input, select, textarea').forEach(function(el) { el.value = ''; });
            newRow.querySelectorAll('.frecuencia-otro').forEach(function(el) { el.style.display = 'none'; });
            newRow.querySelector('.via-admin-group').style.display = 'none';
            newRow.querySelector('.via-admin-select').innerHTML = '<option value="">-- Seleccione --</option>';
            newRow.querySelector('.dosis-input').placeholder = 'Ej: 500mg, 1 tableta';
            medRows.appendChild(newRow);
          });

          document.addEventListener('click', function(e) {
            if (e.target && e.target.classList.contains('remove-row')) {
              var medRows = document.getElementById('medRows');
              if (medRows.querySelectorAll('.med-row').length > 1) {
                e.target.closest('.med-row').remove();
              }
            }
          });

          // ── "Otro" en frecuencia: mostrar/ocultar campo de texto ──
          document.addEventListener('change', function(e) {
            if (e.target && e.target.classList.contains('frecuencia-select')) {
              var otroInput = e.target.closest('.form-group').querySelector('.frecuencia-otro');
              if (e.target.value === '__otro__') {
                otroInput.style.display = '';
                otroInput.required = true;
                otroInput.focus();
              } else {
                otroInput.style.display = 'none';
                otroInput.required = false;
                otroInput.value = '';
              }
            }
          });

          // ── Al enviar: reemplazar valor "__otro__" por el texto libre ──
          document.querySelector('form').addEventListener('submit', function() {
            this.querySelectorAll('.frecuencia-select').forEach(function(sel) {
              if (sel.value === '__otro__') {
                var otroInput = sel.closest('.form-group').querySelector('.frecuencia-otro');
                if (otroInput.value.trim()) {
                  var opt = document.createElement('option');
                  opt.value = otroInput.value.trim();
                  opt.selected = true;
                  sel.appendChild(opt);
                }
              }
            });
          });
        </script>

        <div style="display:flex;gap:12px;margin-top:20px">
          <button type="submit" class="btn btn-primary btn-lg" style="flex:1;justify-content:center">
            ✅ Registrar Prescripción
          </button>
          <a href="${pageContext.request.contextPath}/evaluaciones"
             class="btn btn-ghost btn-lg" style="flex:1;text-align:center;justify-content:center">Cancelar</a>
        </div>
      </form>
    </div>
  </div>

</div>

<footer class="main-footer">
  <span>🏥 NurseLogic</span> &middot; © 2026 NurseLogic · Todos los derechos reservados.
</footer>

<style>.req{color:var(--warning)}</style>
</main>
</body>
</html>