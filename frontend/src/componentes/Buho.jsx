import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { IconoCerrar } from './Iconos';
import Buhito, { sinMovimiento, useEscritura } from './Mascota';

const BuhoContext = createContext(null);

/** Desde una pantalla: avisar qué lección está abierta o abrir el panel. */
export function useBuho() {
  return useContext(BuhoContext);
}

const SUGERENCIAS = ['¿Qué curso me recomiendas?', '¿Cómo voy en mis cursos?'];
const SUGERENCIAS_GESTION = ['¿Qué puedo hacer con mi rol?', '¿Cómo preparo un curso?'];
const SUGERENCIAS_LECCION = ['Explícame esta lección con un ejemplo', '¿Cuáles son las ideas principales?'];
/** Lo que acepta el servidor por turno y lo que reenvía de la conversación. */
const MAXIMO_TEXTO = 4000;
const MAXIMO_TURNOS = 10;

function Panel({ leccion, onCerrar, onActividad }) {
  const esEstudiante = useAuth().esRol('ESTUDIANTE');
  const [activo, setActivo] = useState(null);
  const [mensajes, setMensajes] = useState([]);
  const [borrador, setBorrador] = useState('');
  const [error, setError] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const entrada = useRef(null);
  const historial = useRef(null);
  const abierto = leccion !== undefined;
  // La respuesta más reciente se escribe letra por letra mientras Búho «habla».
  const [nueva, setNueva] = useState(null);
  const { escrito, escribiendo } = useEscritura(nueva?.texto);

  useEffect(() => {
    onActividad(enviando ? 'pensando' : escribiendo ? 'hablando' : null);
  }, [enviando, escribiendo, onActividad]);

  useEffect(() => {
    if (!abierto) return;
    entrada.current?.focus();
    if (activo === null) {
      api.get('/asistente/estado')
        .then(({ data }) => setActivo(data.activo))
        .catch((err) => setError(mensajeError(err)));
    }
  }, [abierto, activo]);

  // Escape cierra aunque el foco haya quedado fuera del panel.
  useEffect(() => {
    if (!abierto) return undefined;
    const tecla = (e) => e.key === 'Escape' && onCerrar();
    window.addEventListener('keydown', tecla);
    return () => window.removeEventListener('keydown', tecla);
  }, [abierto, onCerrar]);

  useEffect(() => {
    if (historial.current) historial.current.scrollTop = historial.current.scrollHeight;
  }, [mensajes, enviando, abierto]);

  const enviar = async (texto) => {
    const pregunta = texto.trim();
    if (!pregunta || enviando) return;
    const conversacion = [...mensajes, { rol: 'usuario', texto: pregunta }];
    setMensajes(conversacion);
    setBorrador('');
    setError(null);
    setEnviando(true);
    try {
      const { data } = await api.post('/asistente', {
        mensajes: conversacion.slice(-MAXIMO_TURNOS).map((m) => ({ rol: m.rol, texto: m.texto.slice(0, MAXIMO_TEXTO) })),
        leccionId: leccion?.id ?? null,
      }, { timeout: 90000 });
      const respuesta = { rol: 'asistente', texto: data.respuesta };
      setMensajes([...conversacion, respuesta]);
      setNueva(respuesta);
    } catch (err) {
      // La pregunta vuelve a la caja para reintentar sin escribirla otra vez.
      setMensajes(mensajes);
      setBorrador(pregunta);
      setError(mensajeError(err));
    } finally {
      setEnviando(false);
      entrada.current?.focus();
    }
  };

  // El componente sigue montado al cerrar, para no perder la conversación.
  if (!abierto) return null;

  return (
    <section id="buho-panel" className="buho-panel" role="dialog" aria-label="Búho, asistente de estudio">
      <header className="buho-cabecera">
        <div>
          <strong>Búho asistente</strong>
          <span>{leccion ? `Lección: ${leccion.titulo}` : (esEstudiante ? 'Dudas sobre tus cursos' : 'Dudas sobre OpenAula')}</span>
        </div>
        <button type="button" className="icono-boton" onClick={onCerrar} aria-label="Cerrar el asistente"><IconoCerrar /></button>
      </header>
      <div className="buho-historial" ref={historial} role="log" aria-live="polite">
        {activo === false && <p className="aviso-banda">El asistente no está activado en este servidor.</p>}
        {activo && mensajes.length === 0 && (
          <div className="buho-sugerencias">
            <p>Pregúntame lo que no entiendas. No resuelvo tareas ni evaluaciones, pero te ayudo a razonarlas.</p>
            {(leccion ? SUGERENCIAS_LECCION : esEstudiante ? SUGERENCIAS : SUGERENCIAS_GESTION).map((s) => (
              <button key={s} type="button" className="boton boton-secundario boton-pequeno" onClick={() => enviar(s)}>{s}</button>
            ))}
          </div>
        )}
        {mensajes.map((m, i) => (
          <p key={i} className={`buho-mensaje ${m.rol}`}>
            <span className="solo-lector">{m.rol === 'usuario' ? 'Tú: ' : 'Búho: '}</span>{m === nueva ? escrito : m.texto}
          </p>
        ))}
        {enviando && <p className="buho-mensaje asistente tenue">Búho está pensando…</p>}
      </div>
      {error && <p className="buho-error" role="alert">{error}</p>}
      <form className="buho-envio" onSubmit={(e) => { e.preventDefault(); enviar(borrador); }}>
        <textarea ref={entrada} rows={2} maxLength={MAXIMO_TEXTO} value={borrador} readOnly={activo === false}
                  aria-label="Tu pregunta" placeholder="Escribe tu pregunta" onChange={(e) => setBorrador(e.target.value)}
                  onKeyDown={(e) => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); enviar(borrador); } }} />
        <button type="submit" className="boton" disabled={!activo || enviando || !borrador.trim()}>Enviar</button>
      </form>
      <p className="buho-nota">Respuestas generadas por IA: pueden tener errores.</p>
    </section>
  );
}

/** Cada cuánto, como mínimo, Búho da un saltito mientras espera (milisegundos). */
const PAUSA_SALTO = 25000;

/**
 * Búho flotante y panel del asistente. Al abrirlo, Búho trepa por el borde del panel y se queda arriba;
 * piensa mientras espera la respuesta y «habla» mientras la escribe. No aparece mientras se rinde una evaluación.
 */
export default function Buho({ children }) {
  const { pathname } = useLocation();
  const rindiendo = /^\/evaluaciones\/[^/]+\/rendir/.test(pathname);
  const [abierto, setAbierto] = useState(false);
  const [leccion, setLeccion] = useState(null);
  const [trepando, setTrepando] = useState(false);
  const [actividad, setActividad] = useState(null);
  const [gesto, setGesto] = useState(null);
  const boton = useRef(null);
  // El elemento desde el que se abrió, para devolverle el foco al cerrar.
  const origen = useRef(null);

  const mover = useCallback((valor) => {
    setAbierto(valor);
    if (!sinMovimiento()) setTrepando(true);
  }, []);

  const abrir = useCallback(() => {
    origen.current = document.activeElement;
    mover(true);
  }, [mover]);

  const cerrar = useCallback(() => {
    mover(false);
    const destino = origen.current?.isConnected ? origen.current : boton.current;
    destino?.focus();
  }, [mover]);

  useEffect(() => {
    if (!trepando) return undefined;
    const t = setTimeout(() => setTrepando(false), 900);
    return () => clearTimeout(t);
  }, [trepando, abierto]);

  // Mientras espera abajo, de vez en cuando da un saltito.
  useEffect(() => {
    if (abierto || sinMovimiento()) return undefined;
    const t = setTimeout(() => {
      setGesto('saltando');
      setTimeout(() => setGesto(null), 720);
    }, PAUSA_SALTO + Math.random() * PAUSA_SALTO);
    return () => clearTimeout(t);
  }, [abierto, gesto]);

  useEffect(() => { if (rindiendo) setAbierto(false); }, [rindiendo]);

  const valor = useMemo(() => ({ abrir, setLeccion }), [abrir]);
  const estado = trepando ? 'trepando' : abierto ? (actividad ?? 'quieto') : (gesto ?? 'quieto');

  return (
    <BuhoContext.Provider value={valor}>
      {children}
      {!rindiendo && <>
        <Panel leccion={abierto ? leccion : undefined} onCerrar={cerrar} onActividad={setActividad} />
        <button ref={boton} type="button" className={`buho-boton ${abierto ? 'encima' : ''}`}
                onClick={() => (abierto ? cerrar() : abrir())}
                onMouseEnter={() => !abierto && !gesto && setGesto('saludando')}
                onMouseLeave={() => gesto === 'saludando' && setGesto(null)}
                aria-expanded={abierto} aria-controls="buho-panel" aria-label="Búho, asistente de estudio">
          <Buhito estado={estado} mirar />
        </button>
      </>}
    </BuhoContext.Provider>
  );
}
