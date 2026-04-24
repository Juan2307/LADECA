const Actualizar = (() => {

  const CAMPOS = ['u-usuarioId', 'u-cedula', 'u-nombre', 'u-apellido', 'u-usuarioModificacion'];

  function limpiar() {
    CAMPOS.forEach(id => document.getElementById(id).value = '');
    document.getElementById('u-activo').value        = 'S';
    document.getElementById('u-estadoRegistro').value = 'ACTIVO';
  }

  async function actualizar() {
    const usuarioId           = document.getElementById('u-usuarioId').value.trim();
    const nombre              = document.getElementById('u-nombre').value.trim();
    const apellido            = document.getElementById('u-apellido').value.trim();
    const cedula              = document.getElementById('u-cedula').value;
    const activo              = document.getElementById('u-activo').value;
    const estadoRegistro      = document.getElementById('u-estadoRegistro').value;
    const usuarioModificacion = document.getElementById('u-usuarioModificacion').value.trim();

    if (!usuarioId || !nombre || !apellido || !cedula || !usuarioModificacion) {
      showToast('Completa todos los campos obligatorios (*)', 'error');
      return;
    }

    setLoading('btn-actualizar', true);
    try {
      const res  = await ApiConsole.fetchAndLog(ENDPOINTS.actualizar, {
        method:  'PUT',
        headers: API_HEADERS,
        body:    JSON.stringify({ usuarioId, nombre, apellido, cedula: Number.parseFloat(cedula), activo, estadoRegistro, usuarioModificacion })
      });
      const json = await res.json();

      if (res.ok) {
        showToast(`Usuario "${json.data?.message}" actualizado correctamente`, 'success');
        limpiar();
      } else if (res.status === 404) {
        showToast('Usuario no encontrado con ese ID', 'error');
      } else {
        showToast(`Error ${res.status}: ${json.status?.statusDescription || 'Error desconocido'}`, 'error');
      }
    } catch (err) {
      showToast('Error de conexión: ' + err.message, 'error');
    } finally {
      setLoading('btn-actualizar', false);
    }
  }

  return { actualizar, limpiar };
})();
