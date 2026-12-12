import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, token } from '../api/cliente';

const AuthContext = createContext(null);

/**
 * Guarda quién inició sesión y lo comparte con toda la aplicación,
 * como una credencial visible desde cualquier pantalla.
 */
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [cargando, setCargando] = useState(true);

  const cargarPerfil = useCallback(async () => {
    if (!token.leer()) {
      setUsuario(null);
      setCargando(false);
      return;
    }
    try {
      const { data } = await api.get('/auth/yo');
      setUsuario(data);
    } catch {
      token.borrar();
      setUsuario(null);
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => { cargarPerfil(); }, [cargarPerfil]);

  const iniciarConToken = useCallback(async (jwt) => {
    token.guardar(jwt);
    setCargando(true);
    await cargarPerfil();
  }, [cargarPerfil]);

  const cerrarSesion = useCallback(() => {
    token.borrar();
    setUsuario(null);
  }, []);

  const valor = useMemo(() => ({
    usuario,
    cargando,
    iniciarConToken,
    cerrarSesion,
    tiene: (permiso) => Boolean(usuario?.permisos?.includes(permiso)),
    esRol: (rol) => usuario?.rol === rol,
  }), [usuario, cargando, iniciarConToken, cerrarSesion]);

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
