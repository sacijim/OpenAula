import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { Cargando, Vacio } from './Comunes';
import Bienvenida from '../paginas/Bienvenida';

/**
 * Protege una ruta: sin sesión envía al login; sin el permiso pedido muestra un aviso.
 * Es una ayuda visual: la protección real la hace el backend en cada petición.
 */
export default function RutaProtegida({ permisos, rol, children }) {
  const { usuario, cargando, tiene, esRol } = useAuth();
  const ubicacion = useLocation();

  if (cargando) return <Cargando />;
  if (!usuario) return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />;
  if ((permisos && !permisos.some(tiene)) || (rol && !esRol(rol))) {
    return <Vacio texto="No tienes permiso para ver esta sección." />;
  }
  return children;
}

/** Sin sesión muestra la página de inicio; con sesión envía a cada rol a su pantalla inicial. */
export function Inicio() {
  const { usuario, cargando, tiene, esRol } = useAuth();
  if (cargando) return <Cargando />;
  if (!usuario) return <Bienvenida />;
  const gestiona = ['CURSOS_CREAR', 'CURSOS_PUBLICAR', 'REPORTES_VER'].some(tiene);
  const inicio = esRol('ESTUDIANTE') ? '/mis-cursos' : '/catalogo';
  return <Navigate to={gestiona ? '/resumen' : inicio} replace />;
}
