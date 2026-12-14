import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoAtras } from '../componentes/Iconos';
import { ESTADOS_INTENTO, TIPOS_PREGUNTA, fechaHora } from '../utilidades';

function Calificar({ detalle, onGuardado }) {
  const avisar = useAvisos();
  const [puntaje, setPuntaje] = useState(detalle.puntajeObtenido ?? '');
  const guardar = async () => {
    try {
      await api.put(`/respuestas/${detalle.respuestaId}/calificacion`, { puntaje: Number(puntaje) });
      avisar('Calificación guardada');
      onGuardado();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };
  return (
    <div className="acciones" style={{ marginTop: 10 }}>
      <input type="number" min={0} max={detalle.puntajeMaximo} step={0.5} value={puntaje} style={{ maxWidth: 110 }}
             onChange={(e) => setPuntaje(e.target.value)} aria-label="Puntaje" />
      <span className="pequeno tenue">de {detalle.puntajeMaximo}</span>
      <button type="button" className="boton boton-pequeno" onClick={guardar} disabled={puntaje === ''}>Guardar nota</button>
    </div>
  );
}

export default function ResultadoIntento() {
  const { id } = useParams();
  const { tiene } = useAuth();
  const { datos: r, cargando, error, recargar } = useConsulta(`/intentos/${id}`);
  if (cargando && !r) return <Cargando />;
  if (error) return <Vacio texto={error} />;
  const califica = tiene('EVALUACIONES_GESTIONAR');

  // Quien califica vuelve a los resultados del curso; el estudiante, a la evaluación dentro de su aula.
  const volver = califica
    ? { a: `/cursos/${r.cursoId}?pestana=resultados`, texto: 'Resultados del curso' }
    : { a: `/aula/${r.cursoId}?evaluacion=${r.evaluacionId}`, texto: 'Volver al curso' };

  return (
    <>
      <Link to={volver.a} className="tenue pequeno"><IconoAtras width={14} /> {volver.texto}</Link>
      <div className="encabezado" style={{ marginTop: 10 }}>
        <div>
          <span className="pequeno tenue">{r.estudiante} · enviado {fechaHora(r.fin)}</span>
          <h1 style={{ marginTop: 6 }}>{r.evaluacion}</h1>
        </div>
      </div>
      <div className="rejilla rejilla-4" style={{ marginBottom: 18 }}>
        <div className="tarjeta cifra"><span className="rotulo">Nota final</span><div className="cifra-valor">{r.porcentaje != null ? `${r.porcentaje} %` : '—'}</div></div>
        <div className="tarjeta cifra"><span className="rotulo">Puntaje</span><div className="cifra-valor">{r.puntaje ?? 0} <small className="tenue">de {r.puntajeMaximo}</small></div></div>
        <div className="tarjeta cifra">
          <span className="rotulo">Estado</span>
          {r.aprobado == null
            ? <Insignia valor={r.estado} texto={ESTADOS_INTENTO[r.estado]} />
            : <Insignia valor={r.aprobado ? 'aprobado' : 'desaprobado'} texto={r.aprobado ? 'Aprobado' : 'Desaprobado'} />}
          <div className="cifra-etiqueta" style={{ marginTop: 10 }}>
            {r.estado === 'POR_CALIFICAR' ? 'Hay respuestas de ensayo esperando calificación.' : 'Resultado definitivo.'}
          </div>
        </div>
      </div>

      {r.detalle.map((d, i) => (
        <div key={d.respuestaId} className="pregunta">
          <div className="pregunta-cabecera">
            <div>
              <span className="insignia">{TIPOS_PREGUNTA[d.tipo]}</span>
              <h3 className="pre" style={{ marginTop: 8 }}>{i + 1}. {d.enunciado}</h3>
            </div>
            <span className="pequeno">{d.puntajeObtenido ?? '—'} / {d.puntajeMaximo}</span>
          </div>
          <p className="pre" style={{ margin: '6px 0' }}><span className="tenue">Respuesta: </span>{d.respuesta ?? <em className="tenue">Sin responder</em>}</p>
          {d.correcta === true && <Insignia valor="aprobado" texto="Correcta" />}
          {d.correcta === false && d.calificada && <Insignia valor="desaprobado" texto={d.tipo === 'ENSAYO' ? 'Calificada' : 'Incorrecta'} />}
          {!d.calificada && <Insignia valor="por_calificar" texto="Pendiente de calificación" />}
          {califica && d.tipo === 'ENSAYO' && d.respuesta && <Calificar detalle={d} onGuardado={recargar} />}
        </div>
      ))}
    </>
  );
}
