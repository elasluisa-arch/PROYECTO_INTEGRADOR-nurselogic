<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Reportes"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>📊 Reportes del Sistema</h2>
      <p>Visualización y exportación de datos clínicos</p>
    </div>
  </div>

  <div class="page-body">

    <!-- Botones de tipo de reporte -->
    <div style="display:flex;gap:12px;margin-bottom:24px;flex-wrap:wrap">
      <a href="${pageContext.request.contextPath}/reportes?tipo=pacientes"
         class="btn ${tipoReporte eq 'pacientes' ? 'btn-primary' : 'btn-ghost'}">
        👥 Reporte de Pacientes
      </a>
      <a href="${pageContext.request.contextPath}/reportes?tipo=evaluaciones"
         class="btn ${tipoReporte eq 'evaluaciones' ? 'btn-primary' : 'btn-ghost'}">
        🩺 Reporte de Evaluaciones
      </a>
    </div>

    <!-- ══ REPORTE PACIENTES ══ -->
    <c:if test="${tipoReporte eq 'pacientes'}">
      <div class="card">
        <div class="card-header">
          <h3>👥 Pacientes Registrados — Total: ${pacientes.size()}</h3>
          <div style="display:flex;gap:10px">
            <!-- Exportar CSV (descarga automática) -->
            <a href="${pageContext.request.contextPath}/reportes?tipo=exportar_csv"
               class="btn btn-success btn-sm">
              📥 Exportar CSV (Excel)
            </a>
            <!-- Imprimir / Guardar PDF -->
            <button onclick="window.print()" class="btn btn-accent btn-sm">
              🖨️ Imprimir / PDF
            </button>
          </div>
        </div>
        <div class="table-wrap" id="tabla-reporte">
          <table class="nl-table">
            <thead>
              <tr>
                <th>#</th>
                <th>Cédula</th>
                <th>Nombres</th>
                <th>Apellidos</th>
                <th>Fecha Nac.</th>
                <th>Sexo</th>
                <th>Fecha Registro</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty pacientes}">
                  <tr><td colspan="7" style="text-align:center;color:#94a3b8;padding:32px">
                    No hay pacientes registrados.
                  </td></tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="p" items="${pacientes}" varStatus="s">
                    <tr>
                      <td style="color:#94a3b8">${s.count}</td>
                      <td style="font-weight:600">${p.cedula}</td>
                      <td>${p.nombres}</td>
                      <td>${p.apellidos}</td>
                      <td>${p.fechaNacimiento}</td>
                      <td>
                        <c:choose>
                          <c:when test="${p.sexo eq 'M'}">♂ Masculino</c:when>
                          <c:otherwise>♀ Femenino</c:otherwise>
                        </c:choose>
                      </td>
                      <td style="font-size:12px;color:#94a3b8">${p.fechaRegistro}</td>
                    </tr>
                  </c:forEach>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>
      </div>
    </c:if>

    <!-- ══ REPORTE EVALUACIONES ══ -->
    <c:if test="${tipoReporte eq 'evaluaciones'}">
      <div class="card">
        <div class="card-header">
          <h3>🩺 Evaluaciones Clínicas — Total: ${evaluaciones.size()}</h3>
          <button onclick="window.print()" class="btn btn-accent btn-sm">
            🖨️ Imprimir / PDF
          </button>
        </div>
        <div class="table-wrap">
          <table class="nl-table">
            <thead>
              <tr>
                <th>#</th>
                <th>Paciente</th>
                <th>Temperatura</th>
                <th>P. Arterial</th>
                <th>FC</th>
                <th>SpO₂</th>
                <th>IMC</th>
                <th>Glasgow</th>
                <th>Fecha</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty evaluaciones}">
                  <tr><td colspan="9" style="text-align:center;color:#94a3b8;padding:32px">
                    No hay evaluaciones registradas.
                  </td></tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="e" items="${evaluaciones}" varStatus="s">
                    <tr>
                      <td style="color:#94a3b8">${s.count}</td>
                      <td><strong>#${e.idPaciente}</strong></td>
                      <td>${e.temperatura} °C</td>
                      <td>${e.presionSistolica}/${e.presionDiastolica}</td>
                      <td>${e.frecuenciaCardiaca} lpm</td>
                      <td>${e.saturacionOxigeno}%</td>
                      <td>${e.imc} <small style="color:#94a3b8">${e.clasificacionImc}</small></td>
                      <td>${e.totalGlasgow}/15</td>
                      <td style="font-size:12px;color:#94a3b8">${e.fechaRegistro}</td>
                    </tr>
                  </c:forEach>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>
      </div>
    </c:if>

  </div>

<!-- Estilos especiales para impresión -->
<style>
@media print {
  .sidebar, .topbar, .btn, [class*="btn"] { display: none !important; }
  .main-content { margin-left: 0 !important; }
  .card { box-shadow: none !important; border: 1px solid #ccc; }
  body { background: #fff !important; }
  table.nl-table thead th { background: #1e3a5f !important; color: #fff !important; -webkit-print-color-adjust: exact; }
}
</style>

</main>
</body>
</html>
