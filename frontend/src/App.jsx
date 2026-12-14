import { BrowserRouter, Link, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexto/AuthContext';
import { AvisosProvider } from './contexto/AvisosContext';
import Plantilla from './componentes/Plantilla';
import RutaProtegida, { Inicio } from './componentes/RutaProtegida';
import { Cargando, Vacio } from './componentes/Comunes';
import { Logo } from './componentes/Iconos';
import Login from './paginas/Login';
import AuthCallback from './paginas/AuthCallback';
import Resumen from './paginas/Resumen';
import Usuarios from './paginas/Usuarios';
import Roles from './paginas/Roles';
import Cursos from './paginas/Cursos';
import CursoEditor from './paginas/curso/CursoEditor';
import EvaluacionEditor from './paginas/EvaluacionEditor';
import Categorias from './paginas/Categorias';
import Matriculas from './paginas/Matriculas';
import Catalogo from './paginas/Catalogo';
import CursoDetalle from './paginas/CursoDetalle';
import MisCursos from './paginas/MisCursos';
import Aula from './paginas/Aula';
import RendirEvaluacion from './paginas/RendirEvaluacion';
import ResultadoIntento from './paginas/ResultadoIntento';
import Certificados from './paginas/Certificados';
import MisCertificados from './paginas/MisCertificados';
import Verificar from './paginas/Verificar';
import CursoPublico from './paginas/CursoPublico';
import PagoResultado from './paginas/PagoResultado';
import Pagos from './paginas/Pagos';

const GESTION_CURSOS = ['CURSOS_CREAR', 'CURSOS_PUBLICAR'];

/** Dirección inexistente: dentro de la plataforma si hay sesión; si no, con la cabecera pública. */
function NoEncontrada() {
  const { usuario, cargando } = useAuth();
  const aviso = (
    <Vacio texto="Esta página no existe. Revisa la dirección.">
      <p><Link className="boton" to="/">Ir al inicio</Link></p>
    </Vacio>
  );
  if (cargando) return <Cargando />;
  if (usuario) return <Plantilla>{aviso}</Plantilla>;
  return (
    <div className="inicio">
      <header className="inicio-cabecera">
        <Link to="/" className="marca" aria-label="OpenAula, inicio"><Logo className="marca-logo" /><span className="marca-nombre">Open<span>Aula</span></span></Link>
        <Link className="boton" to="/login">Iniciar sesión</Link>
      </header>
      <main className="inicio-seccion">{aviso}</main>
    </div>
  );
}

/** Mapa de rutas de la aplicación (React Router). */
export default function App() {
  return (
    <AvisosProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/auth/callback" element={<AuthCallback />} />
            {/* Pública: cualquiera verifica un certificado sin iniciar sesión. */}
            <Route path="/verificar" element={<Verificar />} />
            <Route path="/verificar/:codigo" element={<Verificar />} />
            <Route path="/" element={<Inicio />} />
            {/* Pública: temario de un curso publicado, antes de crear la cuenta. */}
            <Route path="/explorar/:id" element={<CursoPublico />} />
            <Route element={<RutaProtegida><Plantilla /></RutaProtegida>}>
              <Route path="/resumen" element={<RutaProtegida permisos={[...GESTION_CURSOS, 'REPORTES_VER']}><Resumen /></RutaProtegida>} />
              <Route path="/personas/roles" element={<RutaProtegida permisos={['CONFIGURACION_GESTIONAR']}><Roles /></RutaProtegida>} />
              <Route path="/personas/:tipo" element={<RutaProtegida permisos={['USUARIOS_VER']}><Usuarios /></RutaProtegida>} />
              <Route path="/cursos" element={<RutaProtegida permisos={GESTION_CURSOS}><Cursos /></RutaProtegida>} />
              <Route path="/cursos/:id" element={<RutaProtegida permisos={GESTION_CURSOS}><CursoEditor /></RutaProtegida>} />
              <Route path="/evaluaciones/:id" element={<RutaProtegida permisos={['EVALUACIONES_GESTIONAR']}><EvaluacionEditor /></RutaProtegida>} />
              <Route path="/categorias" element={<RutaProtegida permisos={['CONFIGURACION_GESTIONAR']}><Categorias /></RutaProtegida>} />
              <Route path="/matriculas" element={<RutaProtegida permisos={['MATRICULAS_GESTIONAR']}><Matriculas /></RutaProtegida>} />
              <Route path="/pagos" element={<RutaProtegida permisos={['MATRICULAS_GESTIONAR']}><Pagos /></RutaProtegida>} />
              <Route path="/pago/resultado" element={<RutaProtegida rol="ESTUDIANTE"><PagoResultado /></RutaProtegida>} />
              <Route path="/certificados" element={<RutaProtegida permisos={['CERTIFICADOS_GESTIONAR']}><Certificados /></RutaProtegida>} />
              <Route path="/catalogo" element={<Catalogo />} />
              <Route path="/catalogo/:id" element={<CursoDetalle />} />
              <Route path="/mis-cursos" element={<RutaProtegida rol="ESTUDIANTE"><MisCursos /></RutaProtegida>} />
              <Route path="/mis-certificados" element={<RutaProtegida rol="ESTUDIANTE"><MisCertificados /></RutaProtegida>} />
              <Route path="/aula/:id" element={<Aula />} />
              <Route path="/evaluaciones/:id/rendir" element={<RutaProtegida rol="ESTUDIANTE"><RendirEvaluacion /></RutaProtegida>} />
              <Route path="/intentos/:id" element={<ResultadoIntento />} />
            </Route>
            <Route path="*" element={<NoEncontrada />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </AvisosProvider>
  );
}
