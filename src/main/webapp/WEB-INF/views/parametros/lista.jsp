<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","ParÃ¡metros de Alerta"); %>
<%@ include file="../includes/header.jsp" %>

<div class="hosp-page">

  <div class="hosp-page-header">
    <div>
      <h2>âš™ï¸ ParÃ¡metros de Alerta (Umbrales)</h2>
      <p>ConfiguraciÃ³n de rangos normales y crÃ­ticos para signos vitales</p>
    </div>
    <a href="${pageContext.request.contextPath}/parametros?action=nuevo"
       class="btn-pill btn-pill-blue">âž• Nuevo ParÃ¡metro</a>
  </div>

  <c:if test="${not empty sessionScope.flash}">
    <div class="hosp-alert hosp-alert-success alert-auto">âœ… <c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
  </c:if>

  <div class="hosp-card">
    <div class="hosp-card-header">
      <h3>âš™ï¸ Tabla de Valores de Referencia</h3>
      <span style="font-size:12px;color:#94a3b8">${parametros.size()} parÃ¡metros configurados</span>
    </div>
    <div class="hosp-table-wrap">
      <table class="hosp-table">
        <thead>
          <tr>
            <th>CÃ³digo</th>
            <th>Nombre Signo Vital</th>
            <th>Unidad</th>
            <th>Rango Normal</th>
            <th>Rango Moderado</th>
            <th>Rango Severo</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty parametros}">
              <tr>
                <td colspan="8" style="text-align:center;color:#94a3b8;padding:40px">
                  No hay parÃ¡metros registrados.
                </td>
              </tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="p" items="${parametros}">
                <tr>
                  <td style="font-family:monospace;font-weight:600;color:#0ea5e9"><c:out value="${p.codigo}"/></td>
                  <td><strong><c:out value="${p.nombre}"/></strong></td>
                  <td><c:out value="${p.unidad}"/></td>
                  <td><span class="hosp-badge hosp-badge-active">${p.minNormal} - ${p.maxNormal}</span></td>
                  <td><span class="hosp-badge hosp-badge-warning">${p.minModerado} - ${p.maxModerado}</span></td>
                  <td><span class="hosp-badge hosp-badge-danger">${p.minSevero} - ${p.maxSevero}</span></td>
                  <td>
                    <c:choose>
                      <c:when test="${p.estado eq 'INACTIVO' or p.activo eq 0}">
                        <span class="hosp-badge hosp-badge-inactive">â—‹ Inactivo</span>
                      </c:when>
                      <c:otherwise>
                        <span class="hosp-badge hosp-badge-active">â— Activo</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td>
                    <div class="hosp-actions">
                      <a href="${pageContext.request.contextPath}/parametros?action=editar&id=${p.idParametro}"
                         class="btn-pill btn-pill-ghost btn-pill-sm">âœ Editar</a>
                      <c:choose>
                        <c:when test="${p.estado eq 'INACTIVO' or p.activo eq 0}">
                          <a href="${pageContext.request.contextPath}/parametros?action=reactivar&id=${p.idParametro}"
                             class="btn-pill btn-pill-blue btn-pill-sm">ðŸŸ¢ Reactivar</a>
                        </c:when>
                        <c:otherwise>
                          <a href="${pageContext.request.contextPath}/parametros?action=inactivar&id=${p.idParametro}"
                             class="btn-pill btn-pill-danger btn-pill-sm"
                             data-confirm="Â¿Inactivar el parÃ¡metro ${p.nombre}?">ðŸ”´ Inactivar</a>
                        </c:otherwise>
                      </c:choose>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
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

