import { Link, Navigate, useSearchParams } from 'react-router-dom';
import { API_URL, urlLogin } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { EscenaBuho } from '../componentes/Mascota';
import { IconoAtras, IconoCertificado, IconoGoogle, IconoMicrosoft, Logo } from '../componentes/Iconos';

const FRASES = [
  '¡Hola! Entra con Google o Microsoft y empezamos.',
  'La primera vez tu cuenta se crea como estudiante.',
  'Tu avance se guarda solo: retomas donde te quedaste.',
];

const ERRORES = {
  cuenta_inactiva: 'Tu cuenta está desactivada. Comunícate con el administrador.',
  correo_no_verificado: 'El proveedor no confirmó tu correo electrónico.',
  proveedor: 'No se pudo completar el inicio de sesión con el proveedor.',
  sesion: 'Tu sesión expiró. Vuelve a ingresar.',
};

/** Cuentas de 03_datos_demo.sql. Vite quita este bloque al compilar para producción (import.meta.env.DEV). */
const CUENTAS_DEMO = [
  { id: 1, rol: 'Administrador', nombre: 'Administrador General' },
  { id: 2, rol: 'Instructor', nombre: 'Carla Mendoza Ríos' },
  { id: 4, rol: 'Estudiante', nombre: 'Ana Torres Quispe' },
];

function AccesoDemo() {
  return (
    <div className="acceso-demo">
      <span className="rotulo">Solo desarrollo</span>
      <p className="pequeno" style={{ margin: '0 0 10px' }}>Entrar sin cuenta, con datos de demostración:</p>
      {CUENTAS_DEMO.map((c) => (
        <a key={c.id} className="boton boton-secundario" href={`${API_URL}/api/demo/entrar/${c.id}`}>
          {c.rol}<span className="tenue pequeno">{c.nombre}</span>
        </a>
      ))}
    </div>
  );
}

export default function Login() {
  const { usuario } = useAuth();
  const [params] = useSearchParams();
  const error = ERRORES[params.get('error')];

  if (usuario) return <Navigate to="/" replace />;

  return (
    <div className="acceso">
      <section className="acceso-arte">
        <Link to="/" className="marca" aria-label="OpenAula, volver al inicio">
          <Logo className="marca-logo" />
          <div className="marca-nombre">Open<span>Aula</span></div>
        </Link>
        <div>
          <h1>Aprende, enseña y gestiona cursos en un solo lugar.</h1>
          <p>Plataforma educativa para administrar cursos, lecciones, evaluaciones y el avance de cada estudiante.</p>
        </div>
        <EscenaBuho frases={FRASES} className="acceso-dibujo" />
        <small style={{ opacity: 0.7 }}>© {new Date().getFullYear()} OpenAula</small>
      </section>

      <section className="acceso-panel">
        <div className="acceso-caja">
          <Link to="/" className="tenue pequeno enlace-volver"><IconoAtras width={14} /> Volver al inicio</Link>
          <h2>Iniciar sesión</h2>
          <p className="tenue">Ingresa con tu cuenta institucional o personal.</p>
          {error && <div className="aviso-banda">{error}</div>}
          <a className="boton boton-proveedor" href={urlLogin.google}><IconoGoogle />Continuar con Google</a>
          <a className="boton boton-proveedor" href={urlLogin.microsoft}><IconoMicrosoft />Continuar con Microsoft</a>
          {import.meta.env.DEV && <AccesoDemo />}
          <p className="tenue pequeno" style={{ marginTop: 24 }}>
            Al ingresar por primera vez se crea tu cuenta como estudiante. Un administrador puede asignarte otro rol.
          </p>
          <div className="separador-texto">¿Recibiste un certificado de OpenAula?</div>
          <Link className="boton boton-secundario" style={{ width: '100%' }} to="/verificar"><IconoCertificado />Verificar un certificado</Link>
        </div>
      </section>
    </div>
  );
}
