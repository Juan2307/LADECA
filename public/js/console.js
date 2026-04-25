const ApiConsole = (() => {

  let count = 0;
  let expanded = true;
  let currentFilter = 'all';

  // ── Sintaxis highlight JSON ───────────────────────────────────────
  function highlight(json) {
    if (typeof json !== 'string') json = JSON.stringify(json, null, 2);

    let safe = json
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;');

    return safe.replaceAll(/"[^"]*"(?:\s*:)?|true|false|null|-?\d+\.?\d*/g, match => {
      if (match.startsWith('"')) {
        return match.endsWith(':')
          ? `<span class="json-key">${match}</span>`
          : `<span class="json-string">${match}</span>`;
      }
      if (match === 'true' || match === 'false') return `<span class="json-bool">${match}</span>`;
      if (match === 'null')                      return `<span class="json-null">${match}</span>`;
      return `<span class="json-number">${match}</span>`;
    });
  }

  // ── Tiempo ────────────────────────────────────────────────────────
  function now() {
    return new Date().toLocaleTimeString('es', { hour12: false });
  }

  // ── Clase de status ───────────────────────────────────────────────
  function statusClass(code) {
    if (!code)      return 'status-err';
    if (code < 300) return 'status-2xx';
    if (code < 500) return 'status-4xx';
    return 'status-5xx';
  }

  function entryCategory(code, error) {
    if (error || !code) return 'err';
    if (code < 300)     return 'ok';
    return 'error';
  }

  // ── Preview de respuesta (línea colapsada) ────────────────────────
  function previewText(body, error) {
    if (error) return error.substring(0, 70);
    if (!body) return '';
    if (body.data?.message)                 return `→ ${body.data.message}`;
    if (body.status?.statusDescription)     return body.status.statusDescription;
    if (body.data?.page?.totalElement != null)
      return `${body.data.page.totalElement} registro(s)`;
    const str = JSON.stringify(body);
    return str.length > 80 ? str.substring(0, 80) + '…' : str;
  }

  // ── Registrar entrada ─────────────────────────────────────────────
  function log({ method, url, reqBody, resStatus, resBody, ms, error }) {
    count++;
    document.getElementById('console-count').textContent = count;

    const id       = `entry-${count}`;
    const shortUrl = url.replace('http://localhost:8081/service/seg/usuario', '') || '/';
    const mClass   = `method-${method}`;
    const sCode    = error ? 'ERR' : resStatus;
    const sClass   = error ? 'status-err' : statusClass(resStatus);
    const duration = ms ? `${ms}ms` : '—';
    const category = entryCategory(resStatus, error);
    const preview  = previewText(resBody, error);

    const reqJson = reqBody ? highlight(reqBody) : '<span style="color:#484f58">vacío</span>';
    const resJson = resBody ? highlight(resBody) : '<span style="color:#484f58">vacío</span>';
    const errTxt  = error ? `<span style="color:#ffb347">${error}</span>` : null;

    const hasReq    = !!reqBody;
    const panelCls  = hasReq ? 'two-col' : 'one-col';

    const responsePanel = errTxt
      ? `<div class="section-label">ERROR</div>
         <pre class="json-block">${errTxt}</pre>`
      : `<div class="section-label">RESPONSE &nbsp;<span class="section-status ${sClass}">${resStatus}</span></div>
         <pre class="json-block">${resJson}</pre>`;

    const html = `
      <div class="console-entry entry-${category}" id="${id}" data-category="${category}">
        <button class="entry-header" onclick="ApiConsole.toggle('${id}')">
          <span class="entry-index">#${count}</span>
          <span class="entry-time">${now()}</span>
          <span class="method-badge ${mClass}">${method}</span>
          <span class="status-badge ${sClass}">${sCode}</span>
          <span class="entry-url">${shortUrl}</span>
          ${preview ? `<span class="entry-preview">${preview}</span>` : '<span class="entry-preview"></span>'}
          <span class="entry-ms">${duration}</span>
          <span class="entry-arrow">▶</span>
        </button>
        <div class="entry-body" id="${id}-body">
          <div class="entry-panels ${panelCls}">
            ${hasReq ? `<div class="entry-panel">
              <div class="section-label">REQUEST BODY</div>
              <pre class="json-block">${reqJson}</pre>
            </div>` : ''}
            <div class="entry-panel">
              ${responsePanel}
            </div>
          </div>
        </div>
      </div>`;

    const body = document.getElementById('console-body');
    body.insertAdjacentHTML('beforeend', html);
    body.scrollTop = body.scrollHeight;

    if (currentFilter !== 'all' && category !== currentFilter) {
      document.getElementById(id).style.display = 'none';
    }

    if (!expanded) expand();
    _updateCounts();
  }

  // ── Toggle entrada individual ─────────────────────────────────────
  function toggle(id) {
    const bodyEl  = document.getElementById(`${id}-body`);
    const arrowEl = document.querySelector(`#${id} .entry-arrow`);
    const isOpen  = bodyEl.classList.toggle('open');
    if (arrowEl) arrowEl.textContent = isOpen ? '▼' : '▶';
  }

  // ── Filtrar por categoría ─────────────────────────────────────────
  function filter(type) {
    currentFilter = type;
    document.querySelectorAll('.filter-btn').forEach(btn => {
      btn.classList.toggle('active', btn.dataset.filter === type);
      btn.classList.toggle('err-filter', btn.dataset.filter === 'error' && type === 'error');
    });
    document.querySelectorAll('.console-entry').forEach(entry => {
      const cat = entry.dataset.category;
      const visible = type === 'all' || cat === type || (type === 'error' && cat === 'err');
      entry.style.display = visible ? '' : 'none';
    });
  }

  function _updateCounts() {
    const all   = document.querySelectorAll('.console-entry').length;
    const ok    = document.querySelectorAll('.console-entry[data-category="ok"]').length;
    const errs  = document.querySelectorAll('.console-entry[data-category="error"], .console-entry[data-category="err"]').length;

    const allBtn = document.querySelector('.filter-btn[data-filter="all"]');
    const okBtn  = document.querySelector('.filter-btn[data-filter="ok"]');
    const errBtn = document.querySelector('.filter-btn[data-filter="error"]');

    if (allBtn) allBtn.textContent = `All ${all}`;
    if (okBtn)  okBtn.textContent  = `2xx ${ok}`;
    if (errBtn) errBtn.textContent = `Err ${errs}`;
  }

  // ── Expand / collapse consola ─────────────────────────────────────
  function expand() {
    expanded = true;
    document.getElementById('api-console').className = 'expanded';
    document.getElementById('console-toggle').textContent = '▼';
    document.body.classList.add('console-open');
  }

  function collapse() {
    expanded = false;
    document.getElementById('api-console').className = 'collapsed';
    document.getElementById('console-toggle').textContent = '▲';
    document.body.classList.remove('console-open');
  }

  function toggleConsole() {
    if (expanded) { collapse(); } else { expand(); }
  }

  // ── Limpiar ───────────────────────────────────────────────────────
  function clear() {
    document.getElementById('console-body').innerHTML = '';
    count = 0;
    currentFilter = 'all';
    document.getElementById('console-count').textContent = '0';
    document.querySelectorAll('.filter-btn').forEach(btn => {
      btn.classList.toggle('active', btn.dataset.filter === 'all');
      btn.classList.remove('err-filter');
    });
    _updateCounts();
  }

  // ── Fetch con log automático ──────────────────────────────────────
  async function fetchAndLog(url, options) {
    const start  = performance.now();
    const method = options.method || 'GET';

    let reqBody = null;
    if (options.body) {
      try       { reqBody = JSON.parse(options.body); }
      catch (e) { reqBody = options.body; }
    }

    let resBody = null;
    try {
      const res = await fetch(url, options);
      const ms  = Math.round(performance.now() - start);

      try       { resBody = await res.clone().json(); }
      catch (e) { void e; }

      log({ method, url, reqBody, resStatus: res.status, resBody, ms });
      return res;

    } catch (err) {
      const ms = Math.round(performance.now() - start);
      log({ method, url, reqBody, resStatus: null, resBody: null, ms, error: err.message });
      throw err;
    }
  }

  return { log, toggle, toggleConsole, clear, filter, fetchAndLog };
})();
