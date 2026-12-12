import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { Cargando, Vacio } from './Comunes';

/**
 * Protege una ruta: sin sesión envía al login; sin el permiso pedido muestra un aviso.
 * Es una ayuda visual: la protección real la hace el backend en cada petición.
 */
export default function RutaProtegida({ permisos, children }) {
  const { usuario, cargando, tiene } = useAuth();
  const ubicacion = useLocation();

  if (cargando) return <Cargando />;
  if (!usuario) return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />;
  if (permisos && !permisos.some(tiene)) {
    return <Vacio texto="No tienes permiso para ver esta sección." />;
  }
  return children;
}

/** Envía a cada rol a su pantalla inicial. */
export function Inicio() {
  const { usuario, cargando, tiene } = useAuth();
  if (cargando) return <Cargando />;
  if (!usuario) return <Navigate to="/login" replace />;
  const gestiona = ['CURSOS_CREAR', 'CURSOS_PUBLICAR', 'REPORTES_VER'].some(tiene);
  return <Navigate to={gestiona ? '/resumen' : '/mis-cursos'} replace />;
}
