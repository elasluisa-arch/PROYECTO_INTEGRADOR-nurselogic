/* ============================================================
   NurseLogic – theme-ui.js
   Micro-interacciones y UX enhancements
   © 2026 NurseLogic · Todos los derechos reservados.
   ============================================================ */

document.addEventListener('DOMContentLoaded', function () {

  /* ── Auto-dismiss flash messages ─── */
  document.querySelectorAll('.hosp-alert, .alert-auto').forEach(el => {
    setTimeout(() => {
      el.style.transition = 'opacity .5s, transform .5s';
      el.style.opacity = '0'; el.style.transform = 'translateY(-8px)';
      setTimeout(() => el.remove(), 500);
    }, 4500);
  });

  /* ── Confirm antes de inactivar/eliminar ─── */
  document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', function (e) {
      if (!confirm(this.dataset.confirm)) e.preventDefault();
    });
  });

  /* ── Table row click highlight ─── */
  document.querySelectorAll('table.hosp-table tbody tr').forEach(tr => {
    tr.style.cursor = 'default';
  });

  /* ── Input focus animate border ─── */
  document.querySelectorAll('.hosp-input').forEach(input => {
    input.addEventListener('focus', () => input.parentElement.classList.add('focused'));
    input.addEventListener('blur',  () => input.parentElement.classList.remove('focused'));
  });

  /* ── Stat card counter animation ─── */
  document.querySelectorAll('.hosp-stat-val[data-count]').forEach(el => {
    const target = parseInt(el.dataset.count, 10);
    if (isNaN(target) || target === 0) return;
    let current = 0;
    const step = Math.ceil(target / 30);
    const timer = setInterval(() => {
      current = Math.min(current + step, target);
      el.textContent = current;
      if (current >= target) clearInterval(timer);
    }, 30);
  });

  /* ── Mobile nav toggle ─── */
  const navToggle = document.getElementById('hospNavToggle');
  const navMenu   = document.getElementById('hospNavMenu');
  if (navToggle && navMenu) {
    navToggle.addEventListener('click', () => {
      navMenu.classList.toggle('open');
    });
  }

  /* ── Search highlight ─── */
  const searchInput = document.querySelector('.hosp-search-input');
  if (searchInput) {
    searchInput.addEventListener('input', function () {
      const val = this.value.toLowerCase();
      document.querySelectorAll('table.hosp-table tbody tr').forEach(row => {
        row.style.display = row.textContent.toLowerCase().includes(val) ? '' : 'none';
      });
    });
  }

  /* ── Form validation feedback ─── */
  document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', function (e) {
      let valid = true;
      form.querySelectorAll('[required]').forEach(input => {
        if (!input.value.trim()) {
          input.style.borderColor = '#ef4444';
          input.style.boxShadow = '0 0 0 3px rgba(239,68,68,.12)';
          valid = false;
          input.addEventListener('input', () => {
            input.style.borderColor = '';
            input.style.boxShadow = '';
          }, { once: true });
        }
      });
      if (!valid) e.preventDefault();
    });
  });

});
