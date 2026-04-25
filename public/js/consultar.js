const Consultar = (() => {

  // ── Renderizar fila de usuario ──────────────────────────────────────
  function _fila(u) {
    const activoBadge = u.activo === 'S'
      ? '<span class="badge badge-activo">Activo</span>'
      : '<span class="badge badge-inactivo">Inactivo</span>';

    return `<tr>
      <td><strong>${u.usuarioId}</strong></td>
      <td>${u.nombre}</td>
      <td>${u.apellido}</td>
      <td>${u.cedula}</td>
      <td>${activoBadge}</td>
      <td>${u.estadoRegistro}</td>
      <td>${u.usuarioCreacion  || '—'}</td>
      <td>${u.fechaCreacion    || '—'}</td>
    </tr>`;
  }

  // ── Buscar ──────────────────────────────────────────────────────────
  async function buscar(page = 1) {
    const size = Number.parseInt(document.getElementById('f-size').value);
    const body = {
      page: { page, size }
    };

    const uid    = document.getElementById('f-usuarioId').value.trim();
    const cedula = document.getElementById('f-cedula').value;
    const estado = document.getElementById('f-estado').value;

    if (uid)    body.usuarioId = uid;
    if (cedula) body.cedula    = Number.parseFloat(cedula);
    if (estado) body.estado    = estado;

    const tbody = document.getElementById('tbody-usuarios');
    tbody.innerHTML = `<tr><td colspan="8" style="text-align:center;padding:2rem;color:#6c757d">Cargando...</td></tr>`;
    document.getElementById('pagination-consultar').innerHTML = '';

    try {
      const res  = await ApiConsole.fetchAndLog(ENDPOINTS.consultar, { method: 'POST', headers: API_HEADERS, body: JSON.stringify(body) });
      const json = await res.json();

      if (!res.ok) {
        tbody.innerHTML = emptyRow(8, `Sin resultados (${json.status?.statusDescription || res.status})`);
        return;
      }

      const usuarios = json.data?.usuario || [];
      const pageInfo = json.data?.page    || {};

      if (!usuarios.length) {
        tbody.innerHTML = emptyRow(8, 'Sin resultados para los filtros aplicados');
        return;
      }

      tbody.innerHTML = usuarios.map(_fila).join('');
      renderPagination('pagination-consultar', pageInfo.actualPage ?? 0, pageInfo.totalPage ?? 1, pageInfo.totalElement ?? 0, buscar);

    } catch (err) {
      tbody.innerHTML = emptyRow(8, 'Error de conexión: ' + err.message);
      showToast('No se pudo conectar con la API. ¿Está corriendo en el puerto 8081?', 'error');
    }
  }

  return { buscar };
})();
