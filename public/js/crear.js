const Crear = (() => {

  const CAMPOS = ['c-usuarioId', 'c-cedula', 'c-nombre', 'c-apellido', 'c-usuarioCreacion'];

  function limpiar() {
    CAMPOS.forEach(id => document.getElementById(id).value = '');
    document.getElementById('c-activo').value        = 'S';
    document.getElementById('c-estadoRegistro').value = 'ACTIVO';
  }

  async function crear() {
    const usuarioId       = document.getElementById('c-usuarioId').value.trim();
    const nombre          = document.getElementById('c-nombre').value.trim();
    const apellido        = document.getElementById('c-apellido').value.trim();
    const cedula          = document.getElementById('c-cedula').value;
    const activo          = document.getElementById('c-activo').value;
    const estadoRegistro  = document.getElementById('c-estadoRegistro').value;
    const usuarioCreacion = document.getElementById('c-usuarioCreacion').value.trim();

    if (!usuarioId || !nombre || !apellido || !cedula || !usuarioCreacion) {
      showToast('Completa todos los campos obligatorios (*)', 'error');
      return;
    }

    setLoading('btn-crear', true);
    try {
      const res  = await ApiConsole.fetchAndLog(ENDPOINTS.crear, {
        method:  'POST',
        headers: API_HEADERS,
        body:    JSON.stringify({ usuarioId, nombre, apellido, cedula: Number.parseFloat(cedula), activo, estadoRegistro, usuarioCreacion })
      });
      const json = await res.json();

      if (res.status === 201) {
        showToast(`Usuario "${json.data?.message}" creado exitosamente`, 'success');
        limpiar();
      } else if (res.status === 409) {
        showToast('El usuario ya existe (ID duplicado)', 'error');
      } else {
        showToast(`Error ${res.status}: ${json.status?.statusDescription || 'Error desconocido'}`, 'error');
      }
    } catch (err) {
      showToast('Error de conexión: ' + err.message, 'error');
    } finally {
      setLoading('btn-crear', false);
    }
  }

  return { crear, limpiar };
})();
