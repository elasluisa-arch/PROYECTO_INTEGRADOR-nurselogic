<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", request.getAttribute("paramObj") != null ? "Editar ParÃ¡metro" : "Nuevo ParÃ¡metro"); %>
<%@ include file="../includes/header.jsp" %>

<div class="hosp-page">

  <div class="hosp-page-header">
    <div>
      <h2>âš™ï¸ ${not empty paramObj ? 'Editar ParÃ¡metro de Alerta' : 'Nuevo ParÃ¡metro de Alerta'}</h2>
      <p>ConfiguraciÃ³n de rangos para evaluaciÃ³n de signos vitales</p>
    </div>
    <a href="${pageContext.request.contextPath}/parametros" class="btn-pill btn-pill-ghost">â† Volver a la Lista</a>
  </div>

  <c:if test="${not empty error}">
    <div class="hosp-alert hosp-alert-error">âš  <c:out value="${error}"/></div>
  </c:if>

  <div class="hosp-card">
    <div class="hosp-card-header">
      <h3>âš™ï¸ DefiniciÃ³n de Rangos</h3>
    </div>
    <div class="hosp-card-body" style="padding:24px">
      <form method="post" action="${pageContext.request.contextPath}/parametros">
        <input type="hidden" name="action" value="${not empty paramObj ? 'actualizar' : 'guardar'}">
        <c:if test="${not empty paramObj}">
          <input type="hidden" name="idParametro" value="${paramObj.idParametro}">
        </c:if>

        <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:16px;margin-bottom:20px">
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">CÃ“DIGO ÃšNICO *</label>
            <input type="text" name="codigo" class="form-control" required placeholder="Ej: temperatura, glicemia"
                   value="<c:out value='${paramObj.codigo}'/>">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">NOMBRE SIGNO VITAL *</label>
            <input type="text" name="nombre" class="form-control" required placeholder="Ej: Temperatura Corporal"
                   value="<c:out value='${paramObj.nombre}'/>">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">UNIDAD DE MEDIDA</label>
            <input type="text" name="unidad" class="form-control" placeholder="Ej: Â°C, mmHg, mg/dL"
                   value="<c:out value='${paramObj.unidad}'/>">
          </div>
        </div>

        <h4 style="font-size:14px;color:#0f172a;margin-bottom:12px;margin-top:20px;border-bottom:1px solid #e2e8f0;padding-bottom:6px">
          ðŸŸ¢ Rangos Normales
        </h4>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:20px">
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃNIMO NORMAL</label>
            <input type="number" step="0.01" name="minNormal" class="form-control" value="${paramObj.minNormal}">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃXIMO NORMAL</label>
            <input type="number" step="0.01" name="maxNormal" class="form-control" value="${paramObj.maxNormal}">
          </div>
        </div>

        <h4 style="font-size:14px;color:#0f172a;margin-bottom:12px;margin-top:20px;border-bottom:1px solid #e2e8f0;padding-bottom:6px">
          ðŸŸ¡ Rangos de Alerta Leve / Moderado
        </h4>
        <div style="display:grid;grid-template-columns:1fr 1fr 1fr 1fr;gap:16px;margin-bottom:20px">
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃN LEVE</label>
            <input type="number" step="0.01" name="minLeve" class="form-control" value="${paramObj.minLeve}">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃX LEVE</label>
            <input type="number" step="0.01" name="maxLeve" class="form-control" value="${paramObj.maxLeve}">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃN MODERADO</label>
            <input type="number" step="0.01" name="minModerado" class="form-control" value="${paramObj.minModerado}">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃX MODERADO</label>
            <input type="number" step="0.01" name="maxModerado" class="form-control" value="${paramObj.maxModerado}">
          </div>
        </div>

        <h4 style="font-size:14px;color:#0f172a;margin-bottom:12px;margin-top:20px;border-bottom:1px solid #e2e8f0;padding-bottom:6px">
          ðŸ”´ Rangos de Alerta Severa
        </h4>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:24px">
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃN SEVERO</label>
            <input type="number" step="0.01" name="minSevero" class="form-control" value="${paramObj.minSevero}">
          </div>
          <div class="form-group">
            <label style="font-weight:600;font-size:12px;color:#475569">MÃX SEVERO</label>
            <input type="number" step="0.01" name="maxSevero" class="form-control" value="${paramObj.maxSevero}">
          </div>
        </div>

        <div style="display:flex;gap:12px;justify-content:flex-end">
          <a href="${pageContext.request.contextPath}/parametros" class="btn-pill btn-pill-ghost">Cancelar</a>
          <button type="submit" class="btn-pill btn-pill-blue">ðŸ’¾ Guardar ConfiguraciÃ³n</button>
        </div>
      </form>
    </div>
  </div>

</div>

<footer class="hosp-footer">
  <div><span class="f-brand">ðŸ¥ NurseLogic</span></div>
  <div class="f-right">Â© 2026 NurseLogic Â· Todos los derechos reservados.</div>
</footer>
<script src="${pageContext.request.contextPath}/assets/js/theme-ui.js"></script>
</div>
</body>
</html>

