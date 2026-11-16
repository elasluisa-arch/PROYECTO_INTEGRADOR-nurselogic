<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Historial de Cálculos Farmacológicos"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>💊 Historial de Cálculos Farmacológicos</h2>
      <p>Todos los cálculos de goteo guardados</p>
    </div>
    <a href="${pageContext.request.contextPath}/farmacologico" class="btn btn-primary">
      ➕ Nuevo Cálculo
    </a>
  </div>

  <div class="page-body">

    <c:choose>
      <c:when test="${empty calculos}">
        <div class="card" style="text-align:center;padding:60px 20px">
          <div style="font-size:48px;margin-bottom:16px">💊</div>
          <h3 style="color:#64748b;margin-bottom:8px">No hay cálculos guardados</h3>
          <p style="color:#94a3b8;margin-bottom:20px">Realiza el primer cálculo farmacológico</p>
          <a href="${pageContext.request.contextPath}/farmacologico" class="btn btn-primary">➕ Nuevo Cálculo</a>
        </div>
      </c:when>
      <c:otherwise>
        <div class="card">
          <div class="card-header">
            <h3>📋 Cálculos Registrados (${calculos.size()})</h3>
          </div>
          <div class="card-body" style="padding:0">
            <table class="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Paciente</th>
                  <th>Volumen</th>
                  <th>Duración</th>
                  <th>Tipo Gotero</th>
                  <th>Gotas/min</th>
                  <th>Microgotas/min</th>
                  <th>Fecha</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="c" items="${calculos}">
                  <c:set var="pac" value="${pacienteMap[c.idPaciente]}"/>
                  <tr>
                    <td><strong>#${c.idCalculo}</strong></td>
                    <td>
                      <c:choose>
                        <c:when test="${not empty pac}">
                          ${pac.nombres} ${pac.apellidos}
                        </c:when>
                        <c:otherwise><span style="color:#94a3b8">—</span></c:otherwise>
                      </c:choose>
                    </td>
                    <td>${c.volumenMl} mL</td>
                    <td>${c.horasTotales} h</td>
                    <td>
                      <span class="badge ${c.tipoGoteo == 'MACRO' ? 'badge-info' : 'badge-warning'}">
                        ${c.tipoGoteo}
                      </span>
                    </td>
                    <td><strong style="color:var(--primary)">${c.gotasMinuto}</strong></td>
                    <td><strong style="color:var(--success)">${c.microgotasMinuto}</strong></td>
                    <td style="font-size:12px;color:#64748b">
                      ${c.fechaRegistro}
                    </td>
                    <td>
                      <a href="${pageContext.request.contextPath}/farmacologico?action=ver&id=${c.idCalculo}"
                         class="btn btn-sm btn-ghost">👁 Ver</a>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
</body>
</html>
