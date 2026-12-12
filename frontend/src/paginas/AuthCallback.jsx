import { useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { Cargando } from '../componentes/Comunes';

/**
 * Página a la que vuelve el usuario después de Google o Microsoft.
 * El backend deja el JWT en el fragmento de la URL (#token=...); se guarda y se borra de la barra.
 */
export default function AuthCallback() {
  const { iniciarConToken } = useAuth();
  const navegar = useNavigate();
  const procesado = useRef(false);

  useEffect(() => {
    if (procesado.current) return;
    procesado.current = true;
    const jwt = new URLSearchParams(window.location.hash.slice(1)).get('token');
    window.history.replaceState(null, '', window.location.pathname);
    if (!jwt) {
      navegar('/login?error=proveedor', { replace: true });
      return;
    }
    iniciarConToken(jwt).then(() => navegar('/', { replace: true }));
  }, [iniciarConToken, navegar]);

  return <Cargando texto="Iniciando sesión…" />;
}
