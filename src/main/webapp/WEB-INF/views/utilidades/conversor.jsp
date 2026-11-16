<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("pageTitle", "Conversor Farmacológico"); %>
<%@ include file="../includes/header.jsp" %>

  <div class="topbar">
    <div class="topbar-title">
      <h2>Calculadora de Conversiones</h2>
      <p>Herramienta rápida de unidades de medida</p>
    </div>
  </div>

  <div class="page-body">
    <c:if test="${not empty error}">
      <div class="alert-box alert-error">⚠ ${error}</div>
    </c:if>

    <div class="card" style="max-width:500px;margin:0 auto">
      <div class="card-header">
        <h3>Conversor</h3>
      </div>
      <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/conversor">
          <div class="form-group">
            <label for="tipoConversion">Tipo de Conversión</label>
            <select id="tipoConversion" name="tipoConversion" class="form-control" required onchange="toggleFields()">
              <option value="g_a_mg">Gramos (g) a Miligramos (mg)</option>
              <option value="mg_a_g">Miligramos (mg) a Gramos (g)</option>
              <option value="l_a_ml">Litros (L) a Mililitros (ml/cc)</option>
              <option value="ml_a_l">Mililitros (ml/cc) a Litros (L)</option>
              <option value="regla_tres">Regla de Tres (Dosificación)</option>
            </select>
          </div>
          
          <div id="campos_simples">
            <div class="form-group">
              <label for="valor">Valor a convertir</label>
              <input type="number" step="0.01" id="valor" name="valor" class="form-control" placeholder="Ej: 2.5" required>
            </div>
          </div>
          
          <div id="campos_regla_tres" style="display:none;">
            <div class="form-group" style="margin-bottom:12px;">
              <label for="dosisIndicada">Dosis Indicada (Requerida)</label>
              <input type="number" step="0.01" id="dosisIndicada" name="dosisIndicada" class="form-control" placeholder="Ej: 200">
            </div>
            <div class="form-group" style="margin-bottom:12px;">
              <label for="dosisPresentacion">Dosis de la Presentación</label>
              <input type="number" step="0.01" id="dosisPresentacion" name="dosisPresentacion" class="form-control" placeholder="Ej: 500">
            </div>
            <div class="form-group">
              <label for="volumenPresentacion">Volumen de la Presentación (mL)</label>
              <input type="number" step="0.01" id="volumenPresentacion" name="volumenPresentacion" class="form-control" placeholder="Ej: 5">
            </div>
          </div>

          <script>
            function toggleFields() {
                const tipo = document.getElementById('tipoConversion').value;
                if (tipo === 'regla_tres') {
                    document.getElementById('campos_simples').style.display = 'none';
                    document.getElementById('campos_regla_tres').style.display = 'block';
                    document.getElementById('valor').required = false;
                    document.getElementById('dosisIndicada').required = true;
                    document.getElementById('dosisPresentacion').required = true;
                    document.getElementById('volumenPresentacion').required = true;
                } else {
                    document.getElementById('campos_simples').style.display = 'block';
                    document.getElementById('campos_regla_tres').style.display = 'none';
                    document.getElementById('valor').required = true;
                    document.getElementById('dosisIndicada').required = false;
                    document.getElementById('dosisPresentacion').required = false;
                    document.getElementById('volumenPresentacion').required = false;
                }
            }
            // Al cargar la página
            document.addEventListener("DOMContentLoaded", toggleFields);
          </script>
          
          <div style="display:flex;gap:12px;justify-content:flex-end;margin-top:24px">
            <button type="submit" class="btn btn-primary">Calcular</button>
          </div>
        </form>

        <c:if test="${not empty resultado}">
          <div style="margin-top:24px; padding: 16px; background-color: #f0fdf4; border: 1px solid #bbf7d0; border-radius: 8px; color: #166534; font-weight: bold; text-align: center;">
            ${resultado}
          </div>
        </c:if>
      </div>
    </div>
  </div>
</main>
</body>
</html>
