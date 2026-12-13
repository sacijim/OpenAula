import { useEffect, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { useBuho } from '../componentes/Buho';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import {
  IconoAtras, IconoCheck, IconoDescarga, IconoDocumento, IconoEnlace, IconoExamen, IconoLibro, IconoMegafono,
} from '../componentes/Iconos';
import { ESTADOS_INTENTO, TIPOS_LECCION, duracion, fechaCorta, fechaHora, plural, urlIncrustable, urlSegura } from '../utilidades';
import Anuncios from './curso/Anuncios';
import { TextoConFormato } from '../componentes/Formato';
import { Trayecto, colorLinea } from '../componentes/Trayecto';

/** Descarga un material protegido: se pide con el JWT y se guarda como archivo. */
async function descargar(material, avisar) {
  try {
    const { data } = await api.get(`/materiales/${material.id}/descarga`, { responseType: 'blob' });
    const enlace = document.createElement('a');
    enlace.href = URL.createObjectURL(data);
    enlace.download = material.archivoNombre ?? material.nombre;
    enlace.click();
    URL.revokeObjectURL(enlace.href);
  } catch (err) {
    avisar(mensajeError(err), 'error');
  }
}

function VistaLeccion({ leccion, matriculado, onMarcar }) {
  const avisar = useAvisos();
  const buho = useBuho();
  // El búho sabe qué lección está abierta mientras esta vista esté en pantalla.
  useEffect(() => {
    buho.setLeccion({ id: leccion.id, titulo: leccion.titulo });
    return () => buho.setLeccion(null);
  }, [buho, leccion.id, leccion.titulo]);
  const video = urlIncrustable(leccion.urlRecurso);
  const enlace = urlSegura(leccion.urlRecurso);
  return (
    <div className="tarjeta tarjeta-cuerpo">
      <span className="pequeno tenue">{TIPOS_LECCION[leccion.tipo]} · {duracion(leccion.duracionMin)}</span>
      <h1 style={{ margin: '6px 0 12px' }}>{leccion.titulo}</h1>
      <button type="button" className="boton boton-secundario boton-pequeno" style={{ marginBottom: 12 }}
              onClick={buho.abrir}>Preguntar al búho</button>
      {leccion.descripcion && <p className="tenue">{leccion.descripcion}</p>}
      {video && <iframe className="video" src={video} title={leccion.titulo} allowFullScreen sandbox="allow-scripts allow-same-origin allow-presentation" />}
      {!video && enlace && (
        <p><a className="boton boton-secundario" href={enlace} target="_blank" rel="noopener noreferrer"><IconoEnlace />Abrir recurso</a></p>
      )}
      {/* El formato se convierte en elementos de React; nunca se interpreta HTML, así se evita código inyectado. */}
      <TextoConFormato texto={leccion.contenido} />

      {leccion.materiales.length > 0 && <>
        <h3 style={{ marginTop: 20 }}>Materiales</h3>
        {leccion.materiales.map((m) => (
          <div key={m.id} className="material">
            <div className="leccion-info">
              <div className="leccion-icono">{m.tipo === 'ARCHIVO' ? <IconoDocumento /> : <IconoEnlace />}</div>
              <div><div className="leccion-titulo">{m.nombre}</div>{m.descripcion && <div className="leccion-meta">{m.descripcion}</div>}</div>
            </div>
            {m.tipo === 'ENLACE'
              ? <a className="boton boton-secundario boton-pequeno" href={urlSegura(m.url) ?? undefined} target="_blank" rel="noopener noreferrer">Abrir</a>
              : m.permitirDescarga && <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => descargar(m, avisar)}><IconoDescarga />Descargar</button>}
          </div>
        ))}
      </>}

      {matriculado && (
        <div className="acciones" style={{ justifyContent: 'flex-end', marginTop: 22 }}>
          {leccion.completada
            ? <button type="button" className="boton boton-secundario" onClick={() => onMarcar(false)}>Marcar como pendiente</button>
            : <button type="button" className="boton boton-acento" onClick={() => onMarcar(true)}><IconoCheck />Marcar como completada</button>}
        </div>
      )}
    </div>
  );
}

function ListaEvaluaciones({ cursoId, gestiona }) {
  const { datos, cargando, error } = useConsulta(`/cursos/${cursoId}/evaluaciones`);
  if (cargando) return <Cargando />;
  if (error) return <Vacio texto={error} />;
  const visibles = datos.filter((e) => e.estado === 'PUBLICADA');
  if (visibles.length === 0) return <div className="tarjeta"><Vacio texto="Este curso no tiene evaluaciones publicadas." /></div>;
  return visibles.map((e) => <TarjetaEvaluacion key={e.id} evaluacion={e} gestiona={gestiona} />);
}

function TarjetaEvaluacion({ evaluacion: e, gestiona }) {
  const intentos = useConsulta(gestiona ? null : `/evaluaciones/${e.id}/mis-intentos`);
  const usados = intentos.datos?.length ?? 0;
  const agotado = e.intentosMax != null && usados >= e.intentosMax && !intentos.datos?.some((i) => i.estado === 'EN_CURSO');
  return (
    <div className="tarjeta tarjeta-cuerpo">
      <div className="pregunta-cabecera">
        <div>
          <h3>{e.titulo}</h3>
          <span className="pequeno tenue">
            {plural(e.preguntas, 'pregunta', 'preguntas')} · mínimo {e.minimoAprobar} % · {e.tiempoLimiteMin ? `${e.tiempoLimiteMin} min` : 'sin límite'} ·
            {e.intentosMax ? ` ${usados}/${e.intentosMax} intentos` : ` ${usados} intento(s)`}
          </span>
        </div>
        {!gestiona && (agotado
          ? <span className="insignia">Intentos agotados</span>
          : <Link className="boton" to={`/evaluaciones/${e.id}/rendir`}>Rendir</Link>)}
      </div>
      {e.instrucciones && <p className="pre tenue">{e.instrucciones}</p>}
      {intentos.datos?.map((i) => (
        <div key={i.intentoId} className="material">
          <span className="pequeno">Intento del {fechaHora(i.inicio)}</span>
          <div className="acciones">
            {i.aprobado == null
              ? <Insignia valor={i.estado} texto={ESTADOS_INTENTO[i.estado]} />
              : <Insignia valor={i.aprobado ? 'aprobado' : 'desaprobado'} texto={`${i.porcentaje} % · ${i.aprobado ? 'Aprobado' : 'Desaprobado'}`} />}
            {i.estado !== 'EN_CURSO' && <Link className="pequeno" to={`/intentos/${i.intentoId}`}>Ver</Link>}
          </div>
        </div>
      ))}
    </div>
  );
}

export default function Aula() {
  const { id } = useParams();
  const avisar = useAvisos();
  const { datos, cargando, error, recargar } = useConsulta(`/cursos/${id}/contenido`);
  const [actual, setActual] = useState(null);
  // Un aviso de anuncio llega con ?pestana=anuncios para abrir directamente esa pestaña.
  const [parametros] = useSearchParams();
  const [vista, setVista] = useState(() => (['evaluaciones', 'anuncios'].includes(parametros.get('pestana')) ? parametros.get('pestana') : 'leccion'));

  const lecciones = datos?.secciones.flatMap((s) => s.lecciones) ?? [];

  useEffect(() => {
    if (datos && !actual) {
      const pendiente = lecciones.find((l) => !l.completada) ?? lecciones[0];
      setActual(pendiente?.id ?? null);
    }
  }, [datos]); // eslint-disable-line react-hooks/exhaustive-deps

  if (cargando && !datos) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  const leccion = lecciones.find((l) => l.id === actual);

  const marcar = async (completada) => {
    try {
      const { data } = await api.put(`/lecciones/${leccion.id}/completada`, { completada });
      await recargar();
      if (completada) {
        const indice = lecciones.findIndex((l) => l.id === leccion.id);
        if (lecciones[indice + 1]) setActual(lecciones[indice + 1].id);
        avisar('¡Lección completada!');
        if (data.progreso >= 100) {
          // Al terminar todo el curso, el backend emite el certificado si ya aprobó las evaluaciones.
          const { data: mios } = await api.get('/certificados/mios');
          if (mios.some((c) => c.cursoId === Number(id) && !c.revocado)) avisar('¡Obtuviste tu certificado! Míralo en "Mis certificados".');
          else avisar('Completaste todas las lecciones. Aprueba las evaluaciones para obtener tu certificado.');
        }
      }
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <Link to={datos.puedeEditar ? `/cursos/${id}` : '/mis-cursos'} className="tenue pequeno"><IconoAtras width={14} /> {datos.puedeEditar ? 'Volver al editor' : 'Mis cursos'}</Link>
      <div className="encabezado" style={{ marginTop: 10 }}>
        <div><h1>{datos.titulo}</h1><p>Instructor: {datos.instructor}</p></div>
        {datos.matriculado && <div style={{ width: 240 }}><Trayecto progreso={datos.progreso} lecciones={lecciones.length} color={colorLinea(datos.categoriaId)} /><span className="pequeno tenue">{datos.progreso} % completado</span></div>}
      </div>
      {!datos.matriculado && <div className="aviso-banda">Vista previa del instructor: el avance no se registra.</div>}
      {datos.finalizado && (
        <div className="aviso-banda">Este curso finalizó el {fechaCorta(datos.disponibleHasta)}: puedes revisar el contenido, pero ya no se registra avance ni se pueden rendir evaluaciones.</div>
      )}

      <div className="aula">
        <aside className="tarjeta aula-indice" style={{ '--linea': colorLinea(datos.categoriaId) }} aria-label="Lecciones del curso">
          {datos.secciones.map((s) => (
            <div key={s.id}>
              <div className="aula-seccion">{s.orden}. {s.titulo}</div>
              {s.lecciones.map((l) => (
                <button key={l.id} type="button" className={`aula-leccion ${l.completada ? 'hecha' : ''} ${vista === 'leccion' && l.id === actual ? 'actual' : ''}`}
                        aria-current={vista === 'leccion' && l.id === actual ? 'step' : undefined}
                        onClick={() => { setActual(l.id); setVista('leccion'); }}>
                  <span className={`marca-hecho ${l.completada ? 'si' : ''}`} {...(l.completada ? { role: 'img', 'aria-label': 'Completada' } : { 'aria-hidden': true })}>{l.completada && <IconoCheck />}</span>
                  <span>{l.titulo}</span>
                  {vista === 'leccion' && l.id === actual && <span className="estas-aqui" aria-hidden="true">estás aquí</span>}
                </button>
              ))}
            </div>
          ))}
        </aside>
        <section>
          <div className="pestanas">
            <button type="button" className={`pestana ${vista === 'leccion' ? 'activa' : ''}`} onClick={() => setVista('leccion')}><IconoLibro />Lección</button>
            <button type="button" className={`pestana ${vista === 'evaluaciones' ? 'activa' : ''}`} onClick={() => setVista('evaluaciones')}><IconoExamen />Evaluaciones</button>
            <button type="button" className={`pestana ${vista === 'anuncios' ? 'activa' : ''}`} onClick={() => setVista('anuncios')}><IconoMegafono />Anuncios</button>
          </div>
          {vista === 'leccion' && (leccion
            ? <VistaLeccion leccion={leccion} matriculado={datos.matriculado} onMarcar={marcar} />
            : <div className="tarjeta"><Vacio texto="Este curso aún no tiene lecciones." /></div>)}
          {vista === 'evaluaciones' && <ListaEvaluaciones cursoId={id} gestiona={!datos.matriculado} />}
          {vista === 'anuncios' && <Anuncios cursoId={id} puedeEditar={false} />}
        </section>
      </div>
    </>
  );
}
