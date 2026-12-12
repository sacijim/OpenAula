import axios from 'axios';

/** Dirección del backend; se define en el archivo .env (VITE_API_URL). */
export const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');

const CLAVE_TOKEN = 'openaula_token';

export const token = {
  leer: () => localStorage.getItem(CLAVE_TOKEN),
  guardar: (valor) => localStorage.setItem(CLAVE_TOKEN, valor),
  borrar: () => localStorage.removeItem(CLAVE_TOKEN),
};

/** Cliente HTTP con Axios: todas las peticiones a la API pasan por aquí. */
export const api = axios.create({ baseURL: `${API_URL}/api`, timeout: 20000 });

// Antes de cada petición se adjunta el JWT en la cabecera Authorization.
api.interceptors.request.use((config) => {
  const jwt = token.leer();
  if (jwt) config.headers.Authorization = `Bearer ${jwt}`;
  return config;
});

// Si el backend responde 401 (token vencido o inválido), se cierra la sesión.
api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    if (error.response?.status === 401 && token.leer()) {
      token.borrar();
      window.location.assign('/login?error=sesion');
    }
    return Promise.reject(error);
  },
);

/** Extrae un mensaje legible del error que devolvió el backend. */
export function mensajeError(error) {
  const datos = error?.response?.data;
  if (datos?.errores) return Object.values(datos.errores).join('. ');
  if (datos?.mensaje) return datos.mensaje;
  if (error?.code === 'ECONNABORTED') return 'El servidor tardó demasiado en responder';
  if (!error?.response) return 'No se pudo conectar con el servidor';
  return 'Ocurrió un error inesperado';
}

/** Direcciones que inician el login con cada proveedor (las atiende Spring Security). */
export const urlLogin = {
  google: `${API_URL}/oauth2/authorization/google`,
  microsoft: `${API_URL}/oauth2/authorization/microsoft`,
};
