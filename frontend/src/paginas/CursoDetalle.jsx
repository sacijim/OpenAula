import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { API_URL, api, mensajeError } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';
import { Cargando, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoAtras, IconoCheck } from '../componentes/Iconos';
import { NIVELES, duracion, fechaCorta, plural, portadaDe, urlIncrustable } from '../utilidades';
import { PortadaCurso } from '../componentes/Portada';
import { Etiquetas } from './Catalogo';

/** Ficha pública de un curso publicado, con el botón para matricularse. */
export default function CursoDetalle() {
  const { id } = useParams();
  const navegar = useNavigate();
  const avisar = useAvisos();
  const { datos: curso, cargando, error } = useConsulta(`/cursos/${id}`);
  const esEstudiante = useAuth().esRol('ESTUDIANTE');
  const mios = useConsulta(esEstudiante ? '/matriculas/mias' : null);
  const [enviando, setEnviando] = useState(false);

  if (cargando) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  const matriculado = mios.datos?.some((m) => m.curso.id === curso.id);
  const video = urlIncrustable(curso.videoUrl);
  const imagen = portadaDe(curso, API_URL);

  const matricularme = async () => {
    setEnviando(true);
    try {
      await api.post(`/cursos/${id}/matricula`);
      avisar('¡Te matriculaste! Ya puedes empezar.');
      navegar(`/aula/${id}`);
    } catch (err) {
      avisar(mensajeError(err), 'error');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <>
      <Link to="/catalogo" className="tenue pequeno"><IconoAtras width={14} /> Catálogo</Link>
      <div className="ficha">
        <div className="ficha-texto">
          <span className="pequeno">{curso.categoria} · {NIVELES[curso.nivel]} · {duracion(curso.duracionMin)} · {plural(curso.lecciones, 'lección', 'lecciones')}</span>
          <h1 style={{ marginTop: 6 }}>{curso.titulo}</h1>
          <p>Por {[curso.instructor, ...curso.colaboradores.map((c) => c.nombre)].join(', ')}</p>
          <Etiquetas lista={curso.etiquetas} />
          {curso.disponibleHasta && (
            <p className={curso.finalizado ? 'texto-peligro' : 'texto-aviso'}>
              {curso.finalizado ? 'Este curso finalizó el' : 'Disponible hasta el'} {fechaCorta(curso.disponibleHasta)}
            </p>
          )}
          <div className="ficha-accion">
            {!esEstudiante ? <span className="pequeno tenue">Solo las cuentas de estudiante se matriculan.</span>
              : matriculado ? <Link className="boton boton-acento" to={`/aula/${id}`}>Ir al aula</Link>
              : !curso.finalizado && <button type="button" className="boton" disabled={enviando} onClick={matricularme}>Matricularme</button>}
          </div>
        </div>
        <div className="curso-portada">{imagen ? <img src={imagen} alt="" /> : <PortadaCurso curso={curso} />}</div>
      </div>
      <div className="rejilla rejilla-2">
        <div className="tarjeta tarjeta-cuerpo">
          <h2>Descripción</h2>
          <p className="pre">{curso.descripcion ?? 'Sin descripción.'}</p>
          {curso.objetivos && <>
            <h2>Lo que aprenderás</h2>
            {curso.objetivos.split('\n').filter(Boolean).map((o, i) => (
              <div key={i} className="fila-linea" style={{ marginTop: 8 }}><IconoCheck width={18} color="var(--acento)" />{o}</div>
            ))}
          </>}
        </div>
        <div className="tarjeta tarjeta-cuerpo">
          {video && <iframe className="video" src={video} title="Video de presentación" allowFullScreen sandbox="allow-scripts allow-same-origin allow-presentation" />}
          <h3 style={{ marginTop: 14 }}>Requisitos</h3>
          <p className="pre">{curso.requisitos ?? 'Ninguno.'}</p>
          <h3>Público objetivo</h3>
          <p className="pre">{curso.publicoObjetivo ?? '—'}</p>
        </div>
      </div>
    </>
  );
}
