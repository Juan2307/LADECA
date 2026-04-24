// ── Tabs ─────────────────────────────────────────────────────────────
function switchTab(name, clickedBtn) {
  document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
  document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
  document.getElementById('tab-' + name).classList.add('active');
  clickedBtn.classList.add('active');
}

// ── Toast ─────────────────────────────────────────────────────────────
function showToast(msg, type = 'info') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = 'show ' + type;
  clearTimeout(t._timer);
  t._timer = setTimeout(() => { t.className = ''; }, 3500);
}

// ── Spinner en botón ──────────────────────────────────────────────────
function setLoading(btnId, loading) {
  const btn = document.getElementById(btnId);
  if (!btn) return;
  btn.disabled = loading;
  btn.innerHTML = loading
    ? '<span class="spinner"></span>Procesando...'
    : btn.dataset.label;
}

// ── Paginación ────────────────────────────────────────────────────────
function renderPagination(containerId, actualPage, totalPage, totalElement, onPageChange) {
  const container = document.getElementById(containerId);
  container.innerHTML = '';

  const prev = document.createElement('button');
  prev.textContent = '← Anterior';
  prev.className   = 'btn btn-primary btn-sm';
  prev.disabled    = actualPage === 0;
  prev.onclick     = () => onPageChange(actualPage);
  container.appendChild(prev);

  const next = document.createElement('button');
  next.textContent = 'Siguiente →';
  next.className   = 'btn btn-primary btn-sm';
  next.disabled    = actualPage + 1 >= totalPage;
  next.onclick     = () => onPageChange(actualPage + 2);
  container.appendChild(next);

  const info = document.createElement('span');
  info.className   = 'page-info';
  info.textContent = `Página ${actualPage + 1} de ${totalPage} · ${totalElement} registros`;
  container.appendChild(info);
}

// ── Empty state ───────────────────────────────────────────────────────
function emptyRow(cols, msg) {
  return `<tr><td colspan="${cols}">
    <div class="empty">
      <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
      </svg>
      <p>${msg}</p>
    </div>
  </td></tr>`;
}

// ── Init: guardar label original de cada botón ────────────────────────
function initButtonLabels(...ids) {
  ids.forEach(id => {
    const btn = document.getElementById(id);
    if (btn) btn.dataset.label = btn.textContent;
  });
}
