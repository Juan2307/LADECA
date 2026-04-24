const ApiConsole = (() => {

  let count = 0;
  let expanded = true;

  // ── Sintaxis highlight JSON ───────────────────────────────────────
  function highlight(json) {
    if (typeof json !== 'string') json = JSON.stringify(json, null, 2);

    // Escapar HTML
    let safe = json
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;');

    // Colorear tokens: strings (clave o valor), booleanos, null, números
    return safe.replaceAll(/"[^"]*"(?:\s*:)?|true|false|null|\d+\.?\d*/g, match => {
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

  // ── Registrar entrada ─────────────────────────────────────────────
  function log({ method, url, reqBody, resStatus, resBody, ms, error }) {
    count++;
    document.getElementById('console-count').textContent = count;

    const id       = `entry-${count}`;
    const shortUrl = url.replaceAll('http://localhost:8081/service/seg/usuario', '');
    const mClass   = `method-${method}`;
    const sCode    = error ? 'ERR' : resStatus;
    const sClass   = error ? 'status-err' : statusClass(resStatus);
    const duration = ms ? `${ms}ms` : '—';

    const reqJson = reqBody ? highlight(reqBody) : '<span style="color:#484f58">—</span>';
    const resJson = resBody ? highlight(resBody) : '<span style="color:#484f58">—</span>';
    const errTxt  = error   ? `<span style="color:#ff7b72">${error}</span>` : null;

    const html = `
      <div class="console-entry" id="${id}">
        <button class="entry-header" onclick="ApiConsole.toggle('${id}')">
          <span class="entry-time">${now()}</span>
          <span class="entry-arrow">▶</span>
          <span class="method-badge ${mClass}">${method}</span>
          <span class="status-badge ${sClass}">${sCode}</span>
          <span class="entry-url">${shortUrl}</span>
          <span class="entry-ms">${duration}</span>
        </button>
        <div class="entry-body" id="${id}-body">
          ${reqBody ? `
          <div class="entry-section">
            <div class="section-label">REQUEST BODY</div>
            <pre class="json-block">${reqJson}</pre>
          </div>` : ''}
          ${errTxt ? `
          <div class="entry-section">
            <div class="section-label">ERROR</div>
            <pre class="json-block">${errTxt}</pre>
          </div>` : `
          <div class="entry-section">
            <div class="section-label">RESPONSE  ${resStatus}</div>
            <pre class="json-block">${resJson}</pre>
          </div>`}
        </div>
      </div>`;

    const body = document.getElementById('console-body');
    body.insertAdjacentHTML('beforeend', html);
    body.scrollTop = body.scrollHeight;

    if (!expanded) expand();
  }

  // ── Expandir / colapsar entrada individual ────────────────────────
  function toggle(id) {
    const bodyEl  = document.getElementById(`${id}-body`);
    const arrowEl = document.querySelector(`#${id} .entry-arrow`);
    const isOpen  = bodyEl.classList.toggle('open');
    if (arrowEl) arrowEl.textContent = isOpen ? '▼' : '▶';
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
    document.getElementById('console-count').textContent = '0';
  }

  // ── Fetch con log automático ──────────────────────────────────────
  async function fetchAndLog(url, options) {
    const start  = performance.now();
    const method = options.method || 'GET';

    let reqBody = null;
    if (options.body) {
      try       { reqBody = JSON.parse(options.body); }
      catch (e) { reqBody = options.body; console.warn('Request body no es JSON válido:', e.message); }
    }

    let resBody = null;
    try {
      const res = await fetch(url, options);
      const ms  = Math.round(performance.now() - start);

      try       { resBody = await res.clone().json(); }
      catch (e) { console.warn('Response body no es JSON válido:', e.message); }

      log({ method, url, reqBody, resStatus: res.status, resBody, ms });
      return res;

    } catch (err) {
      const ms = Math.round(performance.now() - start);
      log({ method, url, reqBody, resStatus: null, resBody: null, ms, error: err.message });
      throw err;
    }
  }

  return { log, toggle, toggleConsole, clear, fetchAndLog };
})();
