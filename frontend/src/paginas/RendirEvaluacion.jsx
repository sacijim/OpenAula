import { useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { Cargando, Confirmar, Vacio } from '../componentes/Comunes';
import { IconoAtras, IconoReloj } from '../componentes/Iconos';

function Reloj({ venceEn, onAgotado }) {
  const [restante, setRestante] = useState(() => new Date(venceEn) - Date.now());
  useEffect(() => {
    const t = setInterval(() => {
      const r = new Date(venceEn) - Date.now();
      setRestante(r);
      if (r <= 0) { clearInterval(t); onAgotado(); }
    }, 1000);
    return () => clearInterval(t);
  }, [venceEn, onAgotado]);
  const s = Math.max(0, Math.floor(restante / 1000));
  return <span className="reloj"><IconoReloj width={16} /> {String(Math.floor(s / 60)).padStart(2, '0')}:{String(s % 60).padStart(2, '0')}</span>;
}

export default function RendirEvaluacion() {
  const { id } = useParams();
  const navegar = useNavigate();
  const avisar = useAvisos();
  const [intento, setIntento] = useState(null);
  const [error, setError] = useState(null);
  const [respuestas, setRespuestas] = useState({});
  const [confirmar, setConfirmar] = useState(false);
  const [salir, setSalir] = useState(false);
  const enviado = useRef(false);
  const iniciado = useRef(false);

  useEffect(() => {
    if (iniciado.current) return;
    iniciado.current = true;
    api.post(`/evaluaciones/${id}/intentos`).then(({ data }) => setIntento(data)).catch((err) => setError(mensajeError(err)));
  }, [id]);

  const enviar = async () => {
    if (enviado.current) return;
    enviado.current = true;
    const lista = intento.preguntas.map((p) => ({ preguntaId: p.id, ...respuestas[p.id] }));
    try {
      const { data } = await api.post(`/intentos/${intento.intentoId}/envio`, { respuestas: lista });
      avisar('Evaluación enviada');
      navegar(`/intentos/${data.intentoId}`, { replace: true });
    } catch (err) {
      enviado.current = false;
      avisar(mensajeError(err), 'error');
    }
  };

  if (error) return <Vacio texto={error} />;
  if (!intento) return <Cargando texto="Preparando la evaluación…" />;

  const respondidas = intento.preguntas.filter((p) => respuestas[p.id]?.opcionId || respuestas[p.id]?.texto?.trim()).length;

  return (
    <>
      <button type="button" className="boton-texto tenue pequeno enlace-volver" onClick={() => setSalir(true)}><IconoAtras width={14} /> Salir de la evaluación</button>
      <div className="encabezado" style={{ marginTop: 10 }}>
        <div>
          <h1>{intento.titulo}</h1>
          {intento.instrucciones && <p className="pre">{intento.instrucciones}</p>}
        </div>
        <div className="acciones">
          {intento.venceEn && <Reloj venceEn={intento.venceEn} onAgotado={enviar} />}
          <span className="pequeno tenue">{respondidas}/{intento.preguntas.length} respondidas</span>
        </div>
      </div>

      {intento.preguntas.map((p, i) => (
        <div key={p.id} className="pregunta">
          <div className="pregunta-cabecera">
            <h3 className="pre">{i + 1}. {p.enunciado}</h3>
            <span className="pequeno tenue">{p.puntaje} pt</span>
          </div>
          {p.opciones.length > 0 ? p.opciones.map((o) => (
            <label key={o.id} className="opcion-respuesta">
              <input type="radio" name={`p${p.id}`} checked={respuestas[p.id]?.opcionId === o.id}
                     onChange={() => setRespuestas({ ...respuestas, [p.id]: { opcionId: o.id } })} />
              {o.texto}
            </label>
          )) : p.tipo === 'ENSAYO' ? (
            <textarea rows={5} maxLength={10000} placeholder="Escribe tu respuesta" value={respuestas[p.id]?.texto ?? ''}
                      onChange={(e) => setRespuestas({ ...respuestas, [p.id]: { texto: e.target.value } })} />
          ) : (
            <input type="text" maxLength={255} placeholder="Tu respuesta" value={respuestas[p.id]?.texto ?? ''}
                   onChange={(e) => setRespuestas({ ...respuestas, [p.id]: { texto: e.target.value } })} />
          )}
        </div>
      ))}

      <div className="acciones" style={{ justifyContent: 'flex-end' }}>
        <button type="button" className="boton" onClick={() => setConfirmar(true)}>Enviar respuestas</button>
      </div>
      {salir && (
        <Confirmar titulo="Salir de la evaluación" textoBoton="Salir" onCerrar={() => setSalir(false)}
                   onConfirmar={() => (window.history.state?.idx > 0 ? navegar(-1) : navegar('/mis-cursos'))}
                   mensaje={`Tus respuestas no se guardan si sales ahora${intento.venceEn ? ' y el tiempo sigue corriendo' : ''}. Al volver, el intento seguirá abierto${intento.venceEn ? ' hasta que se acabe el tiempo' : ''}.`} />
      )}
      {confirmar && (
        <Confirmar titulo="Enviar evaluación" textoBoton="Enviar" onCerrar={() => setConfirmar(false)} onConfirmar={enviar}
                   mensaje={`Respondiste ${respondidas} de ${intento.preguntas.length} preguntas. Después de enviar no podrás cambiar tus respuestas.`} />
      )}
    </>
  );
}
