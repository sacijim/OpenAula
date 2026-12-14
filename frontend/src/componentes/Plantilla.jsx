import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { ROLES, iniciales } from '../utilidades';
import Buho from './Buho';
import Campana from './Campana';
import SelectorTema from './SelectorTema';
import useTablasMoviles from './useTablasMoviles';
import {
  IconoArriba, IconoCatalogo, IconoCertificado, IconoCerrar, IconoEscudo, IconoEtiqueta, IconoGorro, IconoInicio,
  IconoLibro, IconoMatricula, IconoMenu, IconoSalir, IconoUsuarios, Logo,
} from './Iconos';

/** Menú lateral: cada opción aparece solo si el usuario tiene el permiso (y el rol, si se pide). */
const MENU = [
  { grupo: 'General', opciones: [
    { ruta: '/resumen', texto: 'Resumen', icono: IconoInicio, permisos: ['CURSOS_CREAR', 'CURSOS_PUBLICAR', 'REPORTES_VER'] },
  ] },
  { grupo: 'Personas', opciones: [
    { ruta: '/personas/administradores', texto: 'Administradores', icono: IconoEscudo, permisos: ['USUARIOS_VER'] },
    { ruta: '/personas/instructores', texto: 'Instructores', icono: IconoUsuarios, permisos: ['USUARIOS_VER'] },
    { ruta: '/personas/estudiantes', texto: 'Estudiantes', icono: IconoGorro, permisos: ['USUARIOS_VER'] },
    { ruta: '/personas/roles', texto: 'Roles y permisos', icono: IconoEscudo, permisos: ['CONFIGURACION_GESTIONAR'] },
  ] },
  { grupo: 'Académico', opciones: [
    { ruta: '/cursos', texto: 'Cursos', icono: IconoLibro, permisos: ['CURSOS_CREAR', 'CURSOS_PUBLICAR'] },
    { ruta: '/categorias', texto: 'Categorías', icono: IconoEtiqueta, permisos: ['CONFIGURACION_GESTIONAR'] },
    { ruta: '/matriculas', texto: 'Matrículas', icono: IconoMatricula, permisos: ['MATRICULAS_GESTIONAR'] },
    { ruta: '/pagos', texto: 'Pagos', icono: IconoEtiqueta, permisos: ['MATRICULAS_GESTIONAR'] },
    { ruta: '/certificados', texto: 'Certificados', icono: IconoCertificado, permisos: ['CERTIFICADOS_GESTIONAR'] },
  ] },
  { grupo: 'Aprendizaje', opciones: [
    { ruta: '/catalogo', texto: 'Catálogo', icono: IconoCatalogo, permisos: ['CURSOS_VER'] },
    { ruta: '/mis-cursos', texto: 'Mis cursos', icono: IconoGorro, permisos: ['CURSOS_VER'], rol: 'ESTUDIANTE' },
    { ruta: '/mis-certificados', texto: 'Mis certificados', icono: IconoCertificado, permisos: ['CURSOS_VER'], rol: 'ESTUDIANTE' },
  ] },
];

const TITULOS = {
  resumen: 'Resumen', personas: 'Personas', cursos: 'Cursos', categorias: 'Categorías', matriculas: 'Matrículas',
  catalogo: 'Catálogo', 'mis-cursos': 'Mis cursos', aula: 'Aula', evaluaciones: 'Evaluación', intentos: 'Resultado',
  certificados: 'Certificados', 'mis-certificados': 'Mis certificados', pagos: 'Pagos', pago: 'Pago',
};

export default function Plantilla({ children }) {
  const { usuario, tiene, esRol, cerrarSesion } = useAuth();
  const navegar = useNavigate();
  const { pathname } = useLocation();
  const seccion = pathname.split('/')[1];
  const [menuAbierto, setMenuAbierto] = useState(false);
  const [verArriba, setVerArriba] = useState(false);
  useTablasMoviles();

  // En pantallas pequeñas el menú se cierra al cambiar de página.
  useEffect(() => { setMenuAbierto(false); }, [pathname]);

  useEffect(() => {
    const alDesplazar = () => setVerArriba(window.scrollY > 500);
    window.addEventListener('scroll', alDesplazar, { passive: true });
    return () => window.removeEventListener('scroll', alDesplazar);
  }, []);

  const salir = () => {
    cerrarSesion();
    navegar('/login');
  };

  return (
    <div className="app">
      <aside className={`lateral ${menuAbierto ? 'abierto' : ''}`} aria-label="Menú principal">
        <div className="marca">
          <Logo className="marca-logo" />
          <div className="marca-nombre">Open<span>Aula</span></div>
          <button type="button" className="icono-boton solo-movil" style={{ marginLeft: 'auto' }}
                  onClick={() => setMenuAbierto(false)} aria-label="Cerrar menú"><IconoCerrar /></button>
        </div>
        <nav>
          {MENU.map(({ grupo, opciones }) => {
            const visibles = opciones.filter((o) => o.permisos.some(tiene) && (!o.rol || esRol(o.rol)));
            if (!visibles.length) return null;
            return (
              <div key={grupo}>
                <div className="menu-grupo">{grupo}</div>
                {visibles.map(({ ruta, texto, icono: Icono }) => (
                  <NavLink key={ruta} to={ruta} className={({ isActive }) => `menu-item ${isActive ? 'activo' : ''}`}>
                    <Icono />{texto}
                  </NavLink>
                ))}
              </div>
            );
          })}
        </nav>
        <div className="lateral-pie">
          <SelectorTema />
          <button type="button" className="menu-item boton-texto" onClick={salir} style={{ width: '100%' }}>
            <IconoSalir />Cerrar sesión
          </button>
        </div>
      </aside>

      {menuAbierto && <div className="velo-menu" onClick={() => setMenuAbierto(false)} aria-hidden="true" />}

      <div className="principal">
        <header className="barra">
          <div className="acciones">
            <button type="button" className="icono-boton solo-movil" onClick={() => setMenuAbierto(true)} aria-label="Abrir menú">
              <IconoMenu />
            </button>
            <div className="migas">OpenAula / <b>{TITULOS[seccion] ?? 'Inicio'}</b></div>
          </div>
          <div className="usuario">
            <Campana />
            <div className="usuario-datos">
              <strong>{usuario.nombre}</strong>
              <span>{ROLES[usuario.rol] ?? usuario.rol}</span>
            </div>
            <div className="avatar">
              {usuario.avatarUrl ? <img src={usuario.avatarUrl} alt="" referrerPolicy="no-referrer" /> : iniciales(usuario.nombre)}
            </div>
          </div>
        </header>
        <Buho>
          <main className="contenido">
            {children ?? <Outlet />}
          </main>
        </Buho>
        {verArriba && (
          <button type="button" className="boton-arriba" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
                  aria-label="Volver arriba"><IconoArriba /></button>
        )}
      </div>
    </div>
  );
}
