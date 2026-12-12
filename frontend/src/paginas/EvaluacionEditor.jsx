import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { Campo, Cargando, Confirmar, Insignia, Modal, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoAjustes, IconoAtras, IconoCheck, IconoLapiz, IconoMas, IconoPapelera } from '../componentes/Iconos';
import { TIPOS_PREGUNTA, plural } from '../utilidades';
import { FormEvaluacion } from './curso/Evaluaciones';

function FormPregunta({ evaluacionId, pregunta, onCerrar, onGuardado }) {
  const avisar = useAvisos();
  const [tipo, setTipo] = useState(pregunta?.tipo ?? 'OPCION_MULTIPLE');
  const [enunciado, setEnunciado] = useState(pregunta?.enunciado ?? '');
  const [puntaje, setPuntaje] = useState(pregunta?.puntaje ?? 1);
  const [esperada, setEsperada] = useState(pregunta?.respuestaEsperada ?? '');
  const [opciones, setOpciones] = useState(
    pregunta?.tipo === 'OPCION_MULTIPLE'
      ? pregunta.opciones.map((o) => ({ texto: o.texto, correcta: o.correcta }))
      : [{ texto: '', correcta: true }, { texto: '', correcta: false }, { texto: '', correcta: false }],
  );
  const [verdadero, setVerdadero] = useState(
    pregunta?.tipo === 'VERDADERO_FALSO' ? pregunta.opciones.find((o) => o.correcta)?.texto === 'Verdadero' : true,
  );

  const guardar = async (e) => {
    e.preventDefault();
    let lista = [];
    if (tipo === 'OPCION_MULTIPLE') lista = opciones.filter((o) => o.texto.trim());
    if (tipo === 'VERDADERO_FALSO') lista = [{ texto: 'Verdadero', correcta: verdadero }, { texto: 'Falso', correcta: !verdadero }];
    const cuerpo = { tipo, enunciado, puntaje: Number(puntaje), respuestaEsperada: esperada, opciones: lista };
    try {
      if (pregunta) await api.put(`/preguntas/${pregunta.id}`, cuerpo);
      else await api.post(`/evaluaciones/${evaluacionId}/preguntas`, cuerpo);
      avisar(pregunta ? 'Pregunta actualizada' : 'Pregunta agregada');
      onGuardado();
      onCerrar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <Modal ancho titulo={pregunta ? 'Editar pregunta' : 'Nueva pregunta'} onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="submit" form="form-pregunta" className="boton">Guardar</button>
    </>}>
      <form id="form-pregunta" onSubmit={guardar}>
        <div className="fila-campos">
          <Campo etiqueta="Tipo">
            <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
              {Object.entries(TIPOS_PREGUNTA).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
            </select>
          </Campo>
          <Campo etiqueta="Puntaje">
            <input type="number" min={0.5} max={100} step={0.5} required value={puntaje} onChange={(e) => setPuntaje(e.target.value)} />
          </Campo>
        </div>
        <Campo etiqueta="Enunciado *">
          <textarea rows={3} required maxLength={5000} value={enunciado} onChange={(e) => setEnunciado(e.target.value)} />
        </Campo>

        {tipo === 'OPCION_MULTIPLE' && (
          <Campo etiqueta="Opciones (marca la correcta)">
            {opciones.map((o, i) => (
              <div key={i} className="acciones" style={{ flexWrap: 'nowrap' }}>
                <input type="radio" name="correcta" checked={o.correcta} aria-label={`Opción ${i + 1} correcta`}
                       onChange={() => setOpciones(opciones.map((x, j) => ({ ...x, correcta: i === j })))} />
                <input type="text" maxLength={500} placeholder={`Opción ${i + 1}`} value={o.texto}
                       onChange={(e) => setOpciones(opciones.map((x, j) => (i === j ? { ...x, texto: e.target.value } : x)))} />
                <button type="button" className="icono-boton peligro" disabled={opciones.length <= 2} title="Quitar opción"
                        onClick={() => setOpciones(opciones.filter((_, j) => j !== i))}><IconoPapelera /></button>
              </div>
            ))}
            {opciones.length < 10 && (
              <button type="button" className="boton boton-texto boton-pequeno" onClick={() => setOpciones([...opciones, { texto: '', correcta: false }])}>
                <IconoMas />Agregar opción
              </button>
            )}
          </Campo>
        )}

        {tipo === 'VERDADERO_FALSO' && (
          <Campo etiqueta="Respuesta correcta">
            <label className="casilla"><input type="radio" checked={verdadero} onChange={() => setVerdadero(true)} />Verdadero</label>
            <label className="casilla"><input type="radio" checked={!verdadero} onChange={() => setVerdadero(false)} />Falso</label>
          </Campo>
        )}

        {tipo === 'RESPUESTA_CORTA' && (
          <Campo etiqueta="Respuesta esperada *" ayuda="Se compara sin distinguir mayúsculas, tildes ni espacios extra.">
            <input type="text" required maxLength={255} value={esperada} onChange={(e) => setEsperada(e.target.value)} />
          </Campo>
        )}

        {tipo === 'ENSAYO' && <p className="tenue pequeno">El estudiante escribe libremente y tú asignas el puntaje desde la pestaña Resultados.</p>}
      </form>
    </Modal>
  );
}

export default function EvaluacionEditor() {
  const { id } = useParams();
  const navegar = useNavigate();
  const avisar = useAvisos();
  const evaluacion = useConsulta(`/evaluaciones/${id}`);
  const preguntas = useConsulta(`/evaluaciones/${id}/preguntas`);
  const [modal, setModal] = useState(null);

  if (evaluacion.cargando && !evaluacion.datos) return <Cargando />;
  if (evaluacion.error) return <Vacio texto={evaluacion.error} />;
  const e = evaluacion.datos;
  const bloqueada = e.intentosRealizados > 0;

  const recargarTodo = () => { evaluacion.recargar(); preguntas.recargar(); };

  const cambiarEstado = async (estado) => {
    try {
      await api.put(`/evaluaciones/${id}/estado`, { estado });
      avisar(estado === 'PUBLICADA' ? 'Evaluación publicada' : 'Evaluación pasada a borrador');
      evaluacion.recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <Link to={`/cursos/${e.cursoId}`} className="tenue pequeno"><IconoAtras width={14} /> Volver al curso</Link>
      <div className="encabezado" style={{ marginTop: 10 }}>
        <div>
          <h1>{e.titulo}</h1>
          <p>
            <Insignia valor={e.estado} texto={e.estado === 'PUBLICADA' ? 'Publicada' : 'Borrador'} /> &nbsp;
            {plural(e.preguntas, 'pregunta', 'preguntas')} · {plural(e.puntajeTotal, 'punto', 'puntos')} · mínimo {e.minimoAprobar} % ·
            {e.tiempoLimiteMin ? ` ${e.tiempoLimiteMin} min` : ' sin límite de tiempo'} ·
            {e.intentosMax ? ` ${e.intentosMax} intento(s)` : ' intentos ilimitados'}
          </p>
        </div>
        <div className="acciones">
          <button type="button" className="boton boton-secundario" onClick={() => setModal({ tipo: 'config' })}><IconoAjustes />Configuración</button>
          {e.estado === 'BORRADOR'
            ? <button type="button" className="boton boton-aviso" onClick={() => cambiarEstado('PUBLICADA')}><IconoCheck />Publicar</button>
            : <button type="button" className="boton boton-secundario" onClick={() => cambiarEstado('BORRADOR')}>Pasar a borrador</button>}
          <button type="button" className="boton boton-peligro" onClick={() => setModal({ tipo: 'eliminar' })}>Eliminar</button>
        </div>
      </div>

      {bloqueada && <div className="aviso-banda">Esta evaluación ya tiene intentos: sus preguntas no se pueden modificar.</div>}

      <div className="encabezado">
        <h2>Preguntas</h2>
        {!bloqueada && <button type="button" className="boton" onClick={() => setModal({ tipo: 'pregunta' })}><IconoMas />Nueva pregunta</button>}
      </div>

      {preguntas.cargando && !preguntas.datos ? <Cargando /> : preguntas.datos?.length === 0
        ? <div className="tarjeta"><Vacio texto="Sin preguntas. Agrega preguntas antes de publicar." /></div>
        : preguntas.datos?.map((p) => (
          <div key={p.id} className="pregunta">
            <div className="pregunta-cabecera">
              <div>
                <span className="insignia">{TIPOS_PREGUNTA[p.tipo]}</span>
                <span className="pequeno tenue"> &nbsp;{p.puntaje} punto(s)</span>
                <h3 style={{ marginTop: 8 }} className="pre">{p.orden}. {p.enunciado}</h3>
              </div>
              {!bloqueada && (
                <div className="grupo-iconos">
                  <button type="button" className="icono-boton" title="Editar" onClick={() => setModal({ tipo: 'pregunta', pregunta: p })}><IconoLapiz /></button>
                  <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => setModal({ tipo: 'quitar', pregunta: p })}><IconoPapelera /></button>
                </div>
              )}
            </div>
            {p.opciones.map((o) => (
              <div key={o.id} className={`opcion-respuesta ${o.correcta ? 'correcta' : ''}`}>
                {o.correcta ? <IconoCheck width={16} /> : <span style={{ width: 16 }} />}{o.texto}
              </div>
            ))}
            {p.respuestaEsperada && <p className="pequeno">Respuesta esperada: <strong>{p.respuestaEsperada}</strong></p>}
          </div>
        ))}

      {modal?.tipo === 'pregunta' && <FormPregunta evaluacionId={id} pregunta={modal.pregunta} onCerrar={() => setModal(null)} onGuardado={recargarTodo} />}
      {modal?.tipo === 'config' && <FormEvaluacion cursoId={e.cursoId} evaluacion={e} onCerrar={() => setModal(null)} onGuardado={evaluacion.recargar} />}
      {modal?.tipo === 'quitar' && (
        <Confirmar titulo="Eliminar pregunta" mensaje="La pregunta se eliminará de la evaluación." onCerrar={() => setModal(null)}
                   onConfirmar={async () => {
                     try { await api.delete(`/preguntas/${modal.pregunta.id}`); recargarTodo(); } catch (err) { avisar(mensajeError(err), 'error'); }
                   }} />
      )}
      {modal?.tipo === 'eliminar' && (
        <Confirmar titulo="Eliminar evaluación" mensaje={`Se eliminará "${e.titulo}" con sus preguntas.`} onCerrar={() => setModal(null)}
                   onConfirmar={async () => {
                     try { await api.delete(`/evaluaciones/${id}`); avisar('Evaluación eliminada'); navegar(`/cursos/${e.cursoId}`); } catch (err) { avisar(mensajeError(err), 'error'); }
                   }} />
      )}
    </>
  );
}
