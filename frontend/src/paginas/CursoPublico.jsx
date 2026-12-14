import { Link, useParams } from 'react-router-dom';
import { API_URL } from '../api/cliente';
import { Cargando, useConsulta } from '../componentes/Comunes';
import { IconoAtras, IconoCheck, IconoDocumento, IconoEnlace, IconoPractica, IconoTexto, IconoVideo, Logo } from '../componentes/Iconos';
import Buhito from '../componentes/Mascota';
import { PortadaCurso } from '../componentes/Portada';
import { NIVELES, TIPOS_LECCION, duracion, esDePago, plural, portadaDe, precioTexto } from '../utilidades';
import { Etiquetas } from './Catalogo';

const ICONOS = { VIDEO: IconoVideo, LECTURA: IconoTexto, DOCUMENTO: IconoDocumento, ENLACE: IconoEnlace, PRACTICA: IconoPractica };

/** Antes de ir al login se recuerda el curso, para volver a él después de entrar (ver AuthCallback). */
export const CLAVE_DESTINO = 'openaula_destino';

function Lista({ texto }) {
  return texto.split('\n').filter(Boolean).map((o, i) => (
    <div key={i} className="fila-linea" style={{ marginTop: 8 }}><IconoCheck width={18} color="var(--acento)" />{o}</div>
  ));
}

/** Ficha de un curso para visitantes sin cuenta: datos y temario, sin el contenido de las lecciones. */
export default function CursoPublico() {
  const { id } = useParams();
  const { datos: curso, cargando, error } = useConsulta(`/publico/cursos/${id}`);

  const recordar = () => {
    try { sessionStorage.setItem(CLAVE_DESTINO, `/catalogo/${id}`); } catch { /* sin almacenamiento vuelve al inicio */ }
  };

  let cuerpo;
  if (cargando) cuerpo = <Cargando />;
  else if (error) {
    cuerpo = (
      <div className="vacio">
        <Buhito estado="pensando" className="vacio-buho" />
        <div>Este curso no existe o ya no está disponible.</div>
        <Link className="boton" to="/#cursos">Ver los cursos</Link>
      </div>
    );
  } else {
    const imagen = portadaDe(curso, API_URL);
    cuerpo = (
      <>
        <div className="ficha">
          <div className="ficha-texto">
            <span className="pequeno">{precioTexto(curso.precio)} · {curso.categoria} · {NIVELES[curso.nivel]} · {duracion(curso.duracionMin)} · {plural(curso.lecciones, 'lección', 'lecciones')}</span>
            <h1 style={{ marginTop: 6 }}>{curso.titulo}</h1>
            <p>Por {curso.instructores.join(', ')}</p>
            <Etiquetas lista={curso.etiquetas} />
            <div className="ficha-accion">
              <Link className="boton boton-grande" to="/login" onClick={recordar}>
                {esDePago(curso) ? `Inicia sesión para comprarlo · ${precioTexto(curso.precio)}` : 'Inicia sesión para matricularte'}
              </Link>
            </div>
          </div>
          <div className="curso-portada">{imagen ? <img src={imagen} alt="" /> : <PortadaCurso curso={curso} />}</div>
        </div>
        <div className="rejilla rejilla-2">
          <div className="tarjeta tarjeta-cuerpo">
            <h2>Descripción</h2>
            <p className="pre">{curso.descripcion ?? 'Sin descripción.'}</p>
            {curso.objetivos && <><h2>Lo que aprenderás</h2><Lista texto={curso.objetivos} /></>}
            {curso.requisitos && <><h3 style={{ marginTop: 22 }}>Requisitos</h3><p className="pre">{curso.requisitos}</p></>}
            {curso.publicoObjetivo && <><h3>Para quién es</h3><p className="pre">{curso.publicoObjetivo}</p></>}
          </div>
          <div className="tarjeta tarjeta-cuerpo">
            <h2>Temario</h2>
            <ol className="temario">
              {curso.temario.map((s, i) => (
                <li key={i}>
                  <h3><span className="temario-numero">{i + 1}</span>{s.titulo}</h3>
                  <ul>
                    {s.lecciones.map((l, j) => {
                      const Icono = ICONOS[l.tipo] ?? IconoTexto;
                      return (
                        <li key={j}>
                          <Icono width={16} aria-hidden="true" />
                          <span>{l.titulo}</span>
                          <span className="tenue pequeno">{TIPOS_LECCION[l.tipo]}{l.duracionMin ? ` · ${duracion(l.duracionMin)}` : ''}</span>
                        </li>
                      );
                    })}
                  </ul>
                </li>
              ))}
            </ol>
          </div>
        </div>
      </>
    );
  }

  return (
    <div className="inicio">
      <header className="inicio-cabecera">
        <Link to="/" className="marca" aria-label="OpenAula, inicio">
          <Logo className="marca-logo" />
          <span className="marca-nombre">Open<span>Aula</span></span>
        </Link>
        <Link className="boton" to="/login" onClick={recordar}>Iniciar sesión</Link>
      </header>
      <main className="inicio-seccion">
        <Link to="/#cursos" className="tenue pequeno"><IconoAtras width={14} /> Todos los cursos</Link>
        {cuerpo}
      </main>
    </div>
  );
}
