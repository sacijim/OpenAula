import { useEffect, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { useBuho } from '../componentes/Buho';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import {
  IconoAtras, IconoCheck, IconoDescarga, IconoDocumento, IconoEnlace, IconoExamen, IconoLibro, IconoMegafono, IconoTexto, IconoVideo, IconoAbajo,
} from '../componentes/Iconos';

/** Flecha hacia la derecha: la de «atrás», girada. */
function IconoSiguiente(props) {
  return <IconoAtras {...props} style={{ transform: 'scaleX(-1)' }} />;
}
import { ESTADOS_INTENTO, TIPOS_LECCION, duracion, fechaCorta, fechaHora, idYoutube, plural, urlIncrustable, urlSegura } from '../utilidades';
import Anuncios from './curso/Anuncios';
import { TextoConFormato, videosEnTexto } from '../componentes/Formato';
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

/** Separa los materiales: el video principal (su crédito), videos complementarios, descargas y referencias. */
function clasificar(leccion) {
  const principal = idYoutube(leccion.urlRecurso);
  const grupos = { credito: null, videos: [], descargas: [], referencias: [], archivoVideo: null };
  for (const m of leccion.materiales) {
    const id = m.tipo === 'ENLACE' ? idYoutube(m.url) : null;
    if (m.tipo === 'ARCHIVO' && esVideo(m)) {
      // Un MP4 subido se ve dentro de la lección: el primero como video principal si no hay uno de YouTube.
      if (!principal && !grupos.archivoVideo) grupos.archivoVideo = m;
      else grupos.videos.push(m);
      if (m.permitirDescarga) grupos.descargas.push(m);
    } else if (m.tipo === 'ARCHIVO') grupos.descargas.push(m);
    else if (id && id === principal && !grupos.credito) grupos.credito = m;
    else if (id) grupos.videos.push({ ...m, idVideo: id });
    else grupos.referencias.push(m);
  }
  return grupos;
}

const esVideo = (m) => /\.mp4$/i.test(m.archivoNombre ?? '');

/**
 * Video subido a OpenAula (MP4). El archivo está protegido por la sesión, así que se pide con el token
 * y se reproduce desde la memoria del navegador; solo se descarga cuando la persona pulsa «Reproducir».
 */
function VideoArchivo({ material }) {
  const avisar = useAvisos();
  const [url, setUrl] = useState(null);
  const [cargando, setCargando] = useState(false);
  useEffect(() => () => { if (url) URL.revokeObjectURL(url); }, [url]);
  const reproducir = async () => {
    setCargando(true);
    try {
      const { data } = await api.get(`/materiales/${material.id}/descarga`, { responseType: 'blob', timeout: 120000 });
      setUrl(URL.createObjectURL(new Blob([data], { type: 'video/mp4' })));
    } catch (err) {
      avisar(mensajeError(err), 'error');
    } finally {
      setCargando(false);
    }
  };
  return (
    <div className="video-marco">
      {url
        ? <video src={url} controls autoPlay playsInline />
        : (
          <button type="button" className="video-portada" onClick={reproducir} disabled={cargando}>
            <span className="video-play" aria-hidden="true"><IconoVideo /></span>
            <span>{cargando ? 'Cargando el video…' : `Reproducir: ${material.nombre}`}</span>
          </button>
        )}
    </div>
  );
}

/** Video de YouTube insertado en la página (modo sin cookies de seguimiento), sin salir de OpenAula. */
function Video({ id, titulo, perezoso = false }) {
  return (
    <div className="video-marco">
      <iframe src={`https://www.youtube-nocookie.com/embed/${encodeURIComponent(id)}?rel=0`} title={titulo}
              loading={perezoso ? 'lazy' : undefined} allowFullScreen
              allow="accelerometer; encrypted-media; gyroscope; picture-in-picture; fullscreen"
              sandbox="allow-scripts allow-same-origin allow-presentation" />
    </div>
  );
}

function VistaLeccion({ leccion, matriculado, onMarcar, anterior, siguiente, onIr }) {
  const avisar = useAvisos();
  const buho = useBuho();
  // Koda sabe qué lección está abierta mientras esta vista esté en pantalla.
  useEffect(() => {
    buho.setLeccion({ id: leccion.id, titulo: leccion.titulo });
    return () => buho.setLeccion(null);
  }, [buho, leccion.id, leccion.titulo]);
  const clasificados = clasificar(leccion);
  const { credito, descargas, referencias, archivoVideo } = clasificados;
  // Los videos que ya van entre los párrafos de la lección no se repiten arriba ni en «Más videos».
  const enTexto = videosEnTexto(leccion.contenido);
  const videos = clasificados.videos.filter((m) => !m.idVideo || !enTexto.has(m.idVideo));
  const principalUrl = idYoutube(leccion.urlRecurso);
  const principal = enTexto.has(principalUrl) ? null : principalUrl;
  const otroVideo = !principalUrl && urlIncrustable(leccion.urlRecurso);
  const enlace = !principalUrl && !otroVideo && urlSegura(leccion.urlRecurso);
  const pestanas = [
    { id: 'apuntes', texto: 'Apuntes', icono: IconoTexto, n: null },
    descargas.length > 0 && { id: 'descargas', texto: 'Descargas', icono: IconoDescarga, n: descargas.length },
    videos.length > 0 && { id: 'videos', texto: 'Más videos', icono: IconoVideo, n: videos.length },
    referencias.length > 0 && { id: 'referencias', texto: 'Para profundizar', icono: IconoEnlace, n: referencias.length },
  ].filter(Boolean);
  const [pestana, setPestana] = useState('apuntes');

  return (
    <div className="leccion-vista">
      {principal && <>
        <Video id={principal} titulo={leccion.titulo} />
        {credito && <p className="video-credito">Video: «{credito.nombre}» · {credito.descripcion}</p>}
      </>}
      {archivoVideo && <VideoArchivo material={archivoVideo} />}
      {otroVideo && <div className="video-marco"><iframe src={otroVideo} title={leccion.titulo} allowFullScreen sandbox="allow-scripts allow-same-origin allow-presentation" /></div>}

      <div className="tarjeta tarjeta-cuerpo">
        <div className="leccion-cabecera">
          <div>
            <span className="pequeno tenue">{TIPOS_LECCION[leccion.tipo]} · {duracion(leccion.duracionMin)}</span>
            <h1>{leccion.titulo}</h1>
            {leccion.descripcion && <p className="tenue">{leccion.descripcion}</p>}
          </div>
          <div className="acciones">
            <button type="button" className="boton boton-secundario boton-pequeno" onClick={buho.abrir}>Preguntar a Koda</button>
            {matriculado && (leccion.completada
              ? <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => onMarcar(false)}><IconoCheck />Completada</button>
              : <button type="button" className="boton boton-acento boton-pequeno" onClick={() => onMarcar(true)}><IconoCheck />Marcar como completada</button>)}
          </div>
        </div>
        {enlace && <p><a className="boton boton-secundario" href={enlace} target="_blank" rel="noopener noreferrer"><IconoEnlace />Abrir recurso</a></p>}

        {pestanas.length > 1 && (
          <div className="leccion-pestanas" role="tablist" aria-label="Contenido de la lección">
            {pestanas.map(({ id, texto, icono: Icono, n }) => (
              <button key={id} type="button" role="tab" aria-selected={pestana === id}
                      className={`leccion-pestana ${pestana === id ? 'activa' : ''}`} onClick={() => setPestana(id)}>
                <Icono />{texto}{n != null && <span className="contador">{n}</span>}
              </button>
            ))}
          </div>
        )}

        {/* El formato se convierte en elementos de React; nunca se interpreta HTML, así se evita código inyectado. */}
        {pestana === 'apuntes' && (leccion.contenido ? <TextoConFormato texto={leccion.contenido} /> : <p className="tenue">Esta lección no tiene apuntes.</p>)}

        {pestana === 'descargas' && descargas.map((m) => (
          <div key={m.id} className="material">
            <div className="leccion-info">
              <div className="leccion-icono"><IconoDocumento /></div>
              <div><div className="leccion-titulo">{m.nombre}</div>{m.descripcion && <div className="leccion-meta">{m.descripcion}</div>}</div>
            </div>
            {m.permitirDescarga && <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => descargar(m, avisar)}><IconoDescarga />Descargar</button>}
          </div>
        ))}

        {pestana === 'videos' && (
          <div className="videos-extra">
            {videos.map((m) => (
              <figure key={m.id}>
                {m.idVideo ? <Video id={m.idVideo} titulo={m.nombre} perezoso /> : <VideoArchivo material={m} />}
                <figcaption><strong>{m.nombre}</strong><span>{m.descripcion}</span></figcaption>
              </figure>
            ))}
          </div>
        )}

        {pestana === 'referencias' && <>
          <p className="pequeno tenue">Documentación oficial para profundizar. No es necesaria para seguir el curso; se abre en una pestaña aparte.</p>
          {referencias.map((m) => (
            <div key={m.id} className="material">
              <div className="leccion-info">
                <div className="leccion-icono"><IconoEnlace /></div>
                <div><div className="leccion-titulo">{m.nombre}</div>{m.descripcion && <div className="leccion-meta">{m.descripcion}</div>}</div>
              </div>
              <a className="boton boton-texto boton-pequeno" href={urlSegura(m.url) ?? undefined} target="_blank" rel="noopener noreferrer">Ver ↗</a>
            </div>
          ))}
        </>}
      </div>

      <nav className="leccion-navegacion" aria-label="Navegación entre lecciones">
        {anterior ? <button type="button" className="boton boton-secundario" onClick={() => onIr(anterior)}><IconoAtras />{anterior.titulo}</button> : <span />}
        {siguiente && <button type="button" className="boton" onClick={() => onIr(siguiente)}>{siguiente.titulo}<IconoSiguiente /></button>}
      </nav>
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
  const evaluaciones = useConsulta(`/cursos/${id}/evaluaciones`);
  // Lo que se ve va en la dirección (?leccion=, ?evaluacion=, ?pestana=): así el botón «atrás» del navegador
  // vuelve a la lección anterior, y recargar o compartir el enlace abre lo mismo.
  const [parametros, setParametros] = useSearchParams();
  const [indiceAbierto, setIndiceAbierto] = useState(false);
  // El primer pendiente se elige una sola vez: si no, al completar una lección cambiaría solo.
  const [inicial, setInicial] = useState(null);

  const lecciones = datos?.secciones.flatMap((s) => s.lecciones) ?? [];

  useEffect(() => {
    if (datos && inicial == null) setInicial((lecciones.find((l) => !l.completada) ?? lecciones[0])?.id ?? 0);
  }, [datos]); // eslint-disable-line react-hooks/exhaustive-deps

  const evaluacionActual = Number(parametros.get('evaluacion')) || null;
  const pestana = parametros.get('pestana');
  const vista = evaluacionActual ? 'evaluacion' : ['evaluaciones', 'anuncios'].includes(pestana) ? pestana : 'leccion';
  const actual = Number(parametros.get('leccion')) || inicial;
  const ir = (nuevos) => {
    setParametros(nuevos);
    setIndiceAbierto(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };
  const setVista = (v) => ir(v === 'leccion' ? { leccion: actual } : { pestana: v });

  if (cargando && !datos) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  const leccion = lecciones.find((l) => l.id === actual);
  const indiceActual = lecciones.findIndex((l) => l.id === actual);
  const publicadas = (evaluaciones.datos ?? []).filter((e) => e.estado === 'PUBLICADA');
  const deSeccion = (s) => publicadas.filter((e) => s.lecciones.some((l) => l.id === e.leccionId));
  const finales = publicadas.filter((e) => !lecciones.some((l) => l.id === e.leccionId));
  const evaluacion = publicadas.find((e) => e.id === evaluacionActual);
  const irA = (l) => ir({ leccion: l.id });
  const abrirEvaluacion = (e) => ir({ evaluacion: e.id });
  const completadas = lecciones.filter((l) => l.completada).length;
  const ItemEvaluacion = ({ e }) => (
    <button type="button" className={`aula-leccion aula-evaluacion ${vista === 'evaluacion' && e.id === evaluacionActual ? 'actual' : ''}`}
            aria-current={vista === 'evaluacion' && e.id === evaluacionActual ? 'step' : undefined} onClick={() => abrirEvaluacion(e)}>
      <span className="marca-hecho evaluacion" aria-hidden="true"><IconoExamen /></span>
      <span>{e.titulo}<small>{plural(e.preguntas, 'pregunta', 'preguntas')} · aprueba con {e.minimoAprobar} %</small></span>
    </button>
  );

  const marcar = async (completada) => {
    try {
      const { data } = await api.put(`/lecciones/${leccion.id}/completada`, { completada });
      await recargar();
      if (completada) {
        const indice = lecciones.findIndex((l) => l.id === leccion.id);
        if (lecciones[indice + 1]) irA(lecciones[indice + 1]);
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
        <aside className={`tarjeta aula-indice ${indiceAbierto ? 'abierto' : ''}`} style={{ '--linea': colorLinea(datos.categoriaId) }} aria-label="Lecciones del curso">
          {/* En pantallas angostas el índice se pliega para que la lección quede a la vista. */}
          <button type="button" className="aula-indice-boton" aria-expanded={indiceAbierto} onClick={() => setIndiceAbierto(!indiceAbierto)}>
            <span><strong>Contenido del curso</strong><small>{completadas} de {lecciones.length} lecciones{leccion && vista === 'leccion' ? ` · ahora: ${leccion.titulo}` : ''}</small></span>
            <IconoAbajo className="aula-indice-flecha" />
          </button>
          <div className="aula-indice-lista">
          {datos.secciones.map((s) => (
            <div key={s.id}>
              <div className="aula-seccion">{s.orden}. {s.titulo}</div>
              {s.lecciones.map((l) => (
                <button key={l.id} type="button" className={`aula-leccion ${l.completada ? 'hecha' : ''} ${vista === 'leccion' && l.id === actual ? 'actual' : ''}`}
                        aria-current={vista === 'leccion' && l.id === actual ? 'step' : undefined}
                        onClick={() => irA(l)}>
                  <span className={`marca-hecho ${l.completada ? 'si' : ''}`} {...(l.completada ? { role: 'img', 'aria-label': 'Completada' } : { 'aria-hidden': true })}>{l.completada && <IconoCheck />}</span>
                  <span>{l.titulo}</span>
                  {vista === 'leccion' && l.id === actual && <span className="estas-aqui" aria-hidden="true">estás aquí</span>}
                </button>
              ))}
              {deSeccion(s).map((e) => <ItemEvaluacion key={e.id} e={e} />)}
            </div>
          ))}
          {finales.length > 0 && (
            <div>
              <div className="aula-seccion">Evaluación final</div>
              {finales.map((e) => <ItemEvaluacion key={e.id} e={e} />)}
            </div>
          )}
          </div>
        </aside>
        <section>
          <div className="pestanas">
            <button type="button" className={`pestana ${vista === 'leccion' ? 'activa' : ''}`} onClick={() => setVista('leccion')}><IconoLibro />Lección</button>
            <button type="button" className={`pestana ${vista === 'evaluaciones' ? 'activa' : ''}`} onClick={() => setVista('evaluaciones')}><IconoExamen />Evaluaciones</button>
            <button type="button" className={`pestana ${vista === 'anuncios' ? 'activa' : ''}`} onClick={() => setVista('anuncios')}><IconoMegafono />Anuncios</button>
          </div>
          {vista === 'leccion' && (leccion
            ? <VistaLeccion key={leccion.id} leccion={leccion} matriculado={datos.matriculado} onMarcar={marcar} onIr={irA}
                            anterior={lecciones[indiceActual - 1]} siguiente={lecciones[indiceActual + 1]} />
            : <div className="tarjeta"><Vacio texto="Este curso aún no tiene lecciones." /></div>)}
          {vista === 'evaluaciones' && <ListaEvaluaciones cursoId={id} gestiona={!datos.matriculado} />}
          {vista === 'evaluacion' && evaluacion && <TarjetaEvaluacion key={evaluacion.id} evaluacion={evaluacion} gestiona={!datos.matriculado} />}
          {vista === 'anuncios' && <Anuncios cursoId={id} puedeEditar={false} />}
        </section>
      </div>
    </>
  );
}
