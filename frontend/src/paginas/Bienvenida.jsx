import { useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Cargando, useConsulta } from '../componentes/Comunes';
import { IconoBuscar, IconoCertificado, IconoCheck, IconoGorro, IconoLibro, IconoUsuarios, Logo } from '../componentes/Iconos';
import Buhito, { EscenaBuho } from '../componentes/Mascota';
import { TarjetaCurso } from './Catalogo';
import { esDePago, plural } from '../utilidades';

const FRASES = [
  '¡Hola! Soy Koda. Te acompaño mientras aprendes.',
  'Si una lección no te queda clara, pregúntame: te la explico con otro ejemplo.',
  'No resuelvo tus evaluaciones, pero te ayudo a razonarlas.',
  'Cuando completas un curso y apruebas, recibes un certificado que cualquiera puede verificar.',
  'Entra con tu cuenta de Google o Microsoft. No necesitas otra contraseña.',
];

const PASOS = [
  { titulo: 'Entra con tu cuenta', texto: 'Usa Google o Microsoft. Tu cuenta de estudiante se crea sola la primera vez.' },
  { titulo: 'Matricúlate y avanza', texto: 'Elige un curso (gratuito o de pago con Mercado Pago), sigue sus lecciones y marca tu avance.' },
  { titulo: 'Demuestra lo aprendido', texto: 'Rinde las evaluaciones y, al aprobar, obtén un certificado con código de verificación.' },
];

const PERFILES = [
  { icono: IconoGorro, titulo: 'Estudiantes', puntos: ['Catálogo de cursos con temario a la vista', 'Racha de estudio y ranking semanal', 'Koda para resolver dudas de cada lección'] },
  { icono: IconoLibro, titulo: 'Instructores', puntos: ['Secciones, lecciones y materiales', 'Evaluaciones con cuatro tipos de pregunta', 'Estadísticas y calificación de ensayos'] },
  { icono: IconoUsuarios, titulo: 'Administración', puntos: ['Roles y permisos por persona', 'Revisión y publicación de cursos', 'Matrículas y certificados'] },
];

/** El catálogo público usa la misma tarjeta que el interno: se adaptan los nombres de los campos. */
function comoTarjeta(c) {
  return { ...c, instructor: c.instructores[0], colaboradores: c.instructores.slice(1).map((nombre) => ({ nombre })), finalizado: false };
}

function Cabecera() {
  return (
    <header className="inicio-cabecera">
      <Link to="/" className="marca" aria-label="OpenAula, inicio">
        <Logo className="marca-logo" />
        <span className="marca-nombre">Open<span>Aula</span></span>
      </Link>
      <nav aria-label="Secciones de la página">
        <a href="#cursos">Cursos</a>
        <a href="#como-funciona">Cómo funciona</a>
        <a href="#buho">Koda</a>
        <Link to="/verificar">Verificar certificado</Link>
      </nav>
      <Link className="boton" to="/login">Iniciar sesión</Link>
    </header>
  );
}

function Catalogo({ cursos }) {
  const [texto, setTexto] = useState('');
  const [categoria, setCategoria] = useState('');
  const categorias = useMemo(() => {
    const vistas = new Map();
    cursos.forEach((c) => vistas.set(c.categoriaId, c.categoria));
    return [...vistas].map(([id, nombre]) => ({ id, nombre }));
  }, [cursos]);
  const buscado = texto.trim().toLowerCase();
  const visibles = cursos.filter((c) => (!categoria || c.categoriaId === categoria)
    && (!buscado || c.titulo.toLowerCase().includes(buscado) || c.etiquetas.some((e) => e.toLowerCase().includes(buscado))));

  return (
    <>
      <div className="inicio-filtros">
        <label className="inicio-buscar">
          <IconoBuscar width={18} />
          <input type="search" placeholder="Buscar por tema o etiqueta" aria-label="Buscar cursos" value={texto}
                 onChange={(e) => setTexto(e.target.value)} />
        </label>
        {categorias.length > 1 && (
          <div className="temas" role="group" aria-label="Categoría">
            {[{ id: '', nombre: 'Todos' }, ...categorias].map((c) => (
              <button key={c.id} type="button" className={`tema ${categoria === c.id ? 'activo' : ''}`}
                      aria-pressed={categoria === c.id} onClick={() => setCategoria(c.id)}>{c.nombre}</button>
            ))}
          </div>
        )}
      </div>
      {visibles.length === 0 ? <p className="tenue">Ningún curso coincide con tu búsqueda.</p> : (
        <div className="rejilla rejilla-3">
          {visibles.map((c) => (
            <TarjetaCurso key={c.id} curso={comoTarjeta(c)} destino={`/explorar/${c.id}`}
                          pie={<Link className="boton boton-secundario" to={`/explorar/${c.id}`}>Ver temario</Link>} />
          ))}
        </div>
      )}
    </>
  );
}

/** Página de inicio para quien todavía no inició sesión: qué es OpenAula y qué cursos ofrece. */
export default function Bienvenida() {
  const navegar = useNavigate();
  const { datos: cursos, cargando, error } = useConsulta('/publico/cursos');
  const [codigo, setCodigo] = useState('');
  const lecciones = cursos?.reduce((t, c) => t + c.lecciones, 0) ?? 0;

  return (
    <div className="inicio">
      <Cabecera />

      <section className="inicio-heroe">
        <div className="inicio-heroe-texto">
          <span className="inicio-sello">Plataforma de cursos en línea</span>
          <h1>Aprende a tu ritmo, con un búho que <em>nunca</em> se cansa de explicarte.</h1>
          <p>
            Cursos organizados en lecciones, evaluaciones y certificados que cualquiera puede verificar.
            Y cuando algo no se entienda, Koda, nuestro búho, te lo explica de otra manera.
          </p>
          <div className="acciones">
            <a className="boton boton-grande" href="#cursos">Ver los cursos</a>
            <Link className="boton boton-secundario boton-grande" to="/login">Crear mi cuenta</Link>
          </div>
          {cursos?.length > 0 && (
            <dl className="inicio-cifras">
              <div><dt>Cursos abiertos</dt><dd>{cursos.length}</dd></div>
              <div><dt>Lecciones</dt><dd>{lecciones}</dd></div>
              <div><dt>Cursos gratis</dt><dd>{cursos.filter((c) => !esDePago(c)).length}</dd></div>
            </dl>
          )}
        </div>
        <EscenaBuho frases={FRASES} />
      </section>

      <section id="cursos" className="inicio-seccion">
        <div className="inicio-titulo">
          <span className="inicio-sello">Catálogo</span>
          <h2>Revisa el temario antes de matricularte</h2>
          <p>Cada curso muestra sus secciones y lecciones. Para matricularte solo necesitas iniciar sesión.</p>
        </div>
        {cargando ? <Cargando /> : error ? <p className="aviso-banda">{error}</p>
          : cursos.length === 0 ? <p className="tenue">Aún no hay cursos publicados. Vuelve pronto.</p>
          : <Catalogo cursos={cursos} />}
      </section>

      <section id="como-funciona" className="inicio-seccion inicio-banda">
        <div className="inicio-titulo">
          <span className="inicio-sello">Cómo funciona</span>
          <h2>Tres pasos, de la primera lección al certificado</h2>
        </div>
        <ol className="inicio-pasos">
          {PASOS.map((p, i) => (
            <li key={p.titulo}>
              <span className="inicio-paso-numero" aria-hidden="true">{i + 1}</span>
              <h3>{p.titulo}</h3>
              <p>{p.texto}</p>
            </li>
          ))}
        </ol>
      </section>

      <section id="buho" className="inicio-seccion inicio-buho">
        <div className="inicio-buho-dibujo"><Buhito estado="saludando" gorro mirar /></div>
        <div>
          <span className="inicio-sello">Tu compañero de estudio</span>
          <h2>Koda conoce la lección que estás viendo</h2>
          <p>
            Dentro del aula, Koda responde tus preguntas sobre la lección abierta y sobre tus cursos, con ejemplos
            sencillos. Está pensado para que entiendas, no para darte las respuestas de una evaluación: mientras
            rindes una, se retira.
          </p>
          <ul className="inicio-lista">
            <li><IconoCheck width={18} />Explica con otras palabras y con ejemplos</li>
            <li><IconoCheck width={18} />Te dice cómo vas en tus cursos</li>
            <li><IconoCheck width={18} />Funciona con inteligencia artificial: revisa lo importante</li>
          </ul>
        </div>
      </section>

      <section className="inicio-seccion inicio-perfiles">
        {PERFILES.map(({ icono: Icono, titulo, puntos }) => (
          <article key={titulo} className="tarjeta tarjeta-cuerpo">
            <span className="inicio-perfil-icono"><Icono /></span>
            <h3>{titulo}</h3>
            <ul>{puntos.map((p) => <li key={p}>{p}</li>)}</ul>
          </article>
        ))}
      </section>

      <section className="inicio-seccion inicio-verificar">
        <IconoCertificado width={40} />
        <div>
          <h2>¿Te mostraron un certificado de OpenAula?</h2>
          <p>Escribe su código para comprobar que es auténtico. No necesitas cuenta.</p>
        </div>
        <form onSubmit={(e) => { e.preventDefault(); if (codigo.trim()) navegar(`/verificar/${encodeURIComponent(codigo.trim().toUpperCase())}`); }}>
          <input placeholder="OA-XXXX-XXXX" aria-label="Código del certificado" value={codigo} maxLength={20}
                 onChange={(e) => setCodigo(e.target.value)} />
          <button type="submit" className="boton boton-aviso">Verificar</button>
        </form>
      </section>

      <footer className="inicio-pie">
        <span className="marca-nombre">Open<span>Aula</span></span>
        <span>© {new Date().getFullYear()} OpenAula · Proyecto académico</span>
        <Link to="/login">Iniciar sesión</Link>
      </footer>
    </div>
  );
}
