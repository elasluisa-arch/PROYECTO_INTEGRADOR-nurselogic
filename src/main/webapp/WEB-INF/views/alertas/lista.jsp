<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Alertas ClÃ­nicas"); %>
<%@ include file="../includes/header.jsp" %>

<div class="hosp-page">

  <div class="hosp-page-header">
    <div>
      <h2>ðŸ”” Bandeja de Alertas ClÃ­nicas</h2>
      <p>Monitoreo automÃ¡tico de valores crÃ­ticos detectados en evaluaciones</p>
    </div>
  </div>

  <c:if test="${not empty sessionScope.flash}">
    <div class="hosp-alert hosp-alert-success alert-auto">âœ… <c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
  </c:if>

  <div class="hosp-card">
    <div class="hosp-card-header">
      <h3>ðŸ”” Historial y Seguimiento de Alertas</h3>
      <span style="font-size:12px;color:#94a3b8">${alertas.size()} alertas registradas</span>
    </div>
    <div class="hosp-table-wrap">
      <table class="hosp-table">
        <thead>
          <tr>
            <th>Fecha / Hora</th>
            <th>Paciente</th>
            <th>Signo Vital</th>
            <th>Valor Detectado</th>
            <th>Nivel Alerta</th>
            <th>Mensaje</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty alertas}">
              <tr>
                <td colspan="8" style="text-align:center;color:#94a3b8;padding:40px">
                  No hay alertas clÃ­nicas registradas.
                </td>
              </tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="a" items="${alertas}">
                <c:set var="ev" value="${evaluacionesMap[a.idEvaluacion]}"/>
                <tr>
                  <td style="font-size:12px;color:#64748b"><c:out value="${a.fechaRegistro}"/></td>
                  <td>
                    <strong><c:out value="${pacientesMap[ev.idPaciente]}"/></strong>
                  </td>
                  <td style="font-family:monospace;font-weight:600"><c:out value="${a.codigoParametro}"/></td>
                  <td style="font-weight:700;color:${a.colorHex}"><c:out value="${a.valor}"/></td>
                  <td>
                    <span class="hosp-badge" style="background:${a.colorHex};color:#fff;font-weight:600">
                      <c:out value="${a.nivel}"/>
                    </span>
                  </td>
                  <td style="font-size:13px"><c:out value="${a.mensaje}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${a.estado eq 'ATENDIDO'}">
                        <span class="hosp-badge hosp-badge-active">âœ… Atendido</span>
                      </c:when>
                      <c:when test="${a.estado eq 'INACTIVO'}">
                        <span class="hosp-badge hosp-badge-inactive">â—‹ Inactivo</span>
                      </c:when>
                      <c:otherwise>
                        <span class="hosp-badge hosp-badge-danger">ðŸš¨ Pendiente</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td>
                    <div class="hosp-actions">
                      <c:if test="${a.estado ne 'ATENDIDO' and a.estado ne 'INACTIVO'}">
                        <a href="${pageContext.request.contextPath}/alertas?action=atender&id=${a.idAlerta}"
                           class="btn-pill btn-pill-success btn-pill-sm">
                          âœ… Marcar Atendida
                        </a>
                      </c:if>
                      <c:if test="${a.estado ne 'INACTIVO'}">
                        <a href="${pageContext.request.contextPath}/alertas?action=inactivar&id=${a.idAlerta}"
                           class="btn-pill btn-pill-danger btn-pill-sm"
                           data-confirm="Â¿Inactivar la alerta #${a.idAlerta}?">
                          ðŸ”´ Inactivar
                        </a>
                      </c:if>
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

