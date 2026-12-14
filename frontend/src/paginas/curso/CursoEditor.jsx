import { useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { api, mensajeError } from '../../api/cliente';
import { useAuth } from '../../contexto/AuthContext';
import { useAvisos } from '../../contexto/AvisosContext';
import { Cargando, Confirmar, Insignia, Vacio, useConsulta } from '../../componentes/Comunes';
import {
  IconoAjustes, IconoAtras, IconoExamen, IconoGorro, IconoGrafico, IconoLibro, IconoMatricula, IconoMegafono, IconoOjo,
} from '../../componentes/Iconos';
import { ESTADOS_CURSO } from '../../utilidades';
import DatosGenerales from './DatosGenerales';
import Contenido from './Contenido';
import Evaluaciones from './Evaluaciones';
import Estudiantes from './Estudiantes';
import Resultados from './Resultados';
import Anuncios from './Anuncios';
import Estadisticas from './Estadisticas';

const PESTANAS = [
  { id: 'general', texto: 'Datos generales', icono: IconoAjustes },
  { id: 'contenido', texto: 'Contenido', icono: IconoLibro },
  { id: 'evaluaciones', texto: 'Evaluaciones', icono: IconoExamen },
  { id: 'estudiantes', texto: 'Estudiantes', icono: IconoGorro },
  { id: 'resultados', texto: 'Resultados', icono: IconoMatricula },
  { id: 'anuncios', texto: 'Anuncios', icono: IconoMegafono },
  { id: 'estadisticas', texto: 'Estadísticas', icono: IconoGrafico, permisos: ['REPORTES_VER', 'CURSOS_PUBLICAR'] },
];

export default function CursoEditor() {
  const { id } = useParams();
  const esNuevo = id === 'nuevo';
  const navegar = useNavigate();
  const avisar = useAvisos();
  const { tiene } = useAuth();
  // La pestaña va en la dirección (?pestana=contenido): «atrás» vuelve a la pestaña anterior.
  const [parametros, setParametros] = useSearchParams();
  const pestana = PESTANAS.some((p) => p.id === parametros.get('pestana')) ? parametros.get('pestana') : 'general';
  const setPestana = (p) => setParametros(p === 'general' ? {} : { pestana: p });
  const [eliminar, setEliminar] = useState(false);
  const { datos: curso, cargando, error, recargar } = useConsulta(esNuevo ? null : `/cursos/${id}`);

  if (esNuevo) {
    return (
      <>
        <Link to="/cursos" className="tenue pequeno"><IconoAtras width={14} /> Todos los cursos</Link>
        <div className="encabezado" style={{ marginTop: 10 }}>
          <div><h1>Crear curso</h1><p>Completa los datos generales; después podrás agregar contenido.</p></div>
        </div>
        <DatosGenerales onGuardado={(c) => navegar(`/cursos/${c.id}`, { replace: true })} />
      </>
    );
  }

  if (cargando && !curso) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  const accion = async (ruta, mensaje) => {
    try {
      await api.post(`/cursos/${id}/${ruta}`);
      avisar(mensaje);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const publica = tiene('CURSOS_PUBLICAR');
  return (
    <>
      <Link to="/cursos" className="tenue pequeno"><IconoAtras width={14} /> Todos los cursos</Link>
      <div className="encabezado" style={{ marginTop: 10 }}>
        <div>
          <h1>{curso.titulo}</h1>
          <p><Insignia valor={curso.estado} texto={ESTADOS_CURSO[curso.estado]} /> &nbsp;{curso.categoria} · {curso.instructor}</p>
        </div>
        <div className="acciones">
          <Link className="boton boton-secundario" to={`/aula/${id}`}><IconoOjo />Ver como estudiante</Link>
          {curso.estado === 'BORRADOR' && (
            <button type="button" className="boton boton-secundario" onClick={() => accion('enviar-revision', 'Curso enviado a revisión')}>Enviar a revisión</button>
          )}
          {publica && curso.estado !== 'PUBLICADO' && (
            <button type="button" className="boton boton-aviso" onClick={() => accion('publicar', 'Curso publicado')}>Publicar</button>
          )}
          {publica && curso.estado === 'EN_REVISION' && (
            <button type="button" className="boton boton-secundario" onClick={() => accion('borrador', 'Curso devuelto a borrador')}>Devolver a borrador</button>
          )}
          {publica && curso.estado === 'PUBLICADO' && (
            <button type="button" className="boton boton-secundario" onClick={() => accion('archivar', 'Curso archivado')}>Archivar</button>
          )}
          <button type="button" className="boton boton-peligro" onClick={() => setEliminar(true)}>Eliminar curso</button>
        </div>
      </div>
      {curso.estado !== 'PUBLICADO' && (
        <div className="aviso-banda">Este curso no es visible para los estudiantes hasta que se publique (requiere al menos una lección).</div>
      )}

      <div className="pestanas" role="tablist">
        {PESTANAS.filter((p) => !p.permisos || p.permisos.some(tiene)).map(({ id: p, texto, icono: Icono }) => (
          <button key={p} type="button" role="tab" aria-selected={pestana === p}
                  className={`pestana ${pestana === p ? 'activa' : ''}`} onClick={() => setPestana(p)}>
            <Icono />{texto}
          </button>
        ))}
      </div>

      {pestana === 'general' && <DatosGenerales curso={curso} onGuardado={recargar} />}
      {pestana === 'contenido' && <Contenido cursoId={id} onCambio={recargar} />}
      {pestana === 'evaluaciones' && <Evaluaciones cursoId={id} />}
      {pestana === 'estudiantes' && <Estudiantes cursoId={id} />}
      {pestana === 'resultados' && <Resultados cursoId={id} />}
      {pestana === 'anuncios' && <Anuncios cursoId={id} />}
      {pestana === 'estadisticas' && <Estadisticas cursoId={id} />}

      {eliminar && (
        <Confirmar titulo="Eliminar curso" onCerrar={() => setEliminar(false)}
                   mensaje={`Se eliminará "${curso.titulo}" con todo su contenido. Esta acción no se puede deshacer.`}
                   onConfirmar={async () => {
                     try {
                       await api.delete(`/cursos/${id}`);
                       avisar('Curso eliminado');
                       navegar('/cursos');
                     } catch (err) { avisar(mensajeError(err), 'error'); }
                   }} />
      )}
    </>
  );
}
