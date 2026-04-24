const API_BASE = 'http://localhost:8081/service/seg/usuario';

const API_HEADERS = {
  'Content-Type':  'application/json',
  'X-RqUID':       '1',
  'X-Channel':     'WEB',
  'X-CompanyId':   'LADECA',
  'X-IPAddr':      '127.0.0.1'
};

const ENDPOINTS = {
  crear:     `${API_BASE}/api/usuarios/v1/crear`,
  actualizar:`${API_BASE}/api/usuarios/v1/actualizar`,
  consultar: `${API_BASE}/api/usuarios/v1/consultar`
};
