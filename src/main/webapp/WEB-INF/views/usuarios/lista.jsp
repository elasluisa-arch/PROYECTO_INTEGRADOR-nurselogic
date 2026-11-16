<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle","Usuarios del Sistema"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>👤 Usuarios del Sistema</h2>
      <p>Gestión de cuentas de acceso</p>
    </div>
    <a href="${pageContext.request.contextPath}/usuarios?action=nuevo" class="btn btn-primary">
      ➕ Nuevo Usuario
    </a>
  </div>

  <div class="page-body">

    <c:if test="${not empty sessionScope.flash}">
      <div class="alert-box alert-success">✅ ${sessionScope.flash}</div>
      <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
      <div class="alert-box alert-error">⚠ ${sessionScope.flashError}</div>
      <c:remove var="flashError" scope="session"/>
    </c:if>

    <div class="card">
      <div class="card-header">
        <h3>Lista de Usuarios</h3>
        <span style="font-size:12px;color:#94a3b8">${usuarios.size()} usuarios registrados</span>
      </div>
      <div class="table-wrap">
        <table class="nl-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Nombre Completo</th>
              <th>Usuario</th>
              <th>Perfil</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty usuarios}">
                <tr><td colspan="6" style="text-align:center;color:#94a3b8;padding:32px">
                  No hay usuarios registrados.
                </td></tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="u" items="${usuarios}" varStatus="s">
                  <tr>
                    <td style="color:#94a3b8">${s.count}</td>
                    <td>
                      <div style="display:flex;align-items:center;gap:10px">
                        <div style="width:36px;height:36px;background:var(--primary-light);border-radius:50%;
                                    display:flex;align-items:center;justify-content:center;
                                    color:#fff;font-weight:600;font-size:14px;flex-shrink:0">
                          ${u.nombreCompleto.substring(0,1).toUpperCase()}
                        </div>
                        <strong>${u.nombreCompleto}</strong>
                      </div>
                    </td>
                    <td style="font-family:monospace;color:#475569">${u.usuario}</td>
                    <td>
                      <span class="badge badge-activo">${u.perfil.nombrePerfil}</span>
                    </td>
                    <td>
                      <c:choose>
                        <c:when test="${u.estado eq 'ACTIVO'}">
                          <span class="badge badge-activo">● Activo</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge badge-inactivo">○ Inactivo</span>
                        </c:otherwise>
                      </c:choose>
                    </td>
                    <td>
                      <div style="display:flex;gap:6px;flex-wrap:wrap">
                        <a href="${pageContext.request.contextPath}/usuarios?action=editar&id=${u.idUsuario}"
                           class="btn btn-ghost btn-sm">✏ Editar</a>
                        <a href="${pageContext.request.contextPath}/usuarios?action=toggleEstado&id=${u.idUsuario}"
                           class="btn btn-ghost btn-sm"
                           title="${u.estado eq 'ACTIVO' ? 'Desactivar' : 'Activar'} usuario">
                          ${u.estado eq 'ACTIVO' ? '🔴 Desactivar' : '🟢 Activar'}
                        </a>
                        <a href="${pageContext.request.contextPath}/usuarios?action=eliminar&id=${u.idUsuario}"
                           class="btn btn-danger btn-sm"
                           onclick="return confirm('¿Eliminar al usuario ${u.nombreCompleto}?')">🗑</a>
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

    <!-- Info de perfiles -->
    <div class="card" style="margin-top:20px">
      <div class="card-header"><h3>📋 Perfiles disponibles</h3></div>
      <div class="card-body">
        <div style="display:flex;gap:16px;flex-wrap:wrap">
          <div style="display:flex;align-items:center;gap:8px;padding:10px 16px;
                      background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0">
            <span style="font-size:18px">🛡️</span>
            <div>
              <div style="font-weight:600;font-size:13px">Administrador</div>
              <div style="font-size:11px;color:#94a3b8">Acceso total al sistema</div>
            </div>
          </div>
          <div style="display:flex;align-items:center;gap:8px;padding:10px 16px;
                      background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0">
            <span style="font-size:18px">🩺</span>
            <div>
              <div style="font-weight:600;font-size:13px">Enfermero/a</div>
              <div style="font-size:11px;color:#94a3b8">Evaluaciones y cálculos</div>
            </div>
          </div>
          <div style="display:flex;align-items:center;gap:8px;padding:10px 16px;
                      background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0">
            <span style="font-size:18px">👨‍⚕️</span>
            <div>
              <div style="font-weight:600;font-size:13px">Médico</div>
              <div style="font-size:11px;color:#94a3b8">Visualización clínica</div>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</main>
</body>
</html>
