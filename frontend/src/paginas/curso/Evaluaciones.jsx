import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, mensajeError } from '../../api/cliente';
import { useAvisos } from '../../contexto/AvisosContext';
import { Campo, Cargando, Insignia, Modal, Vacio, useConsulta } from '../../componentes/Comunes';
import { IconoLapiz, IconoMas } from '../../componentes/Iconos';
import { plural } from '../../utilidades';

export function FormEvaluacion({ cursoId, evaluacion, onCerrar, onGuardado }) {
  const avisar = useAvisos();
  const contenido = useConsulta(`/cursos/${cursoId}/contenido`);
  const [datos, setDatos] = useState({
    titulo: evaluacion?.titulo ?? '', instrucciones: evaluacion?.instrucciones ?? '', leccionId: evaluacion?.leccionId ?? '',
    minimoAprobar: evaluacion?.minimoAprobar ?? 70, tiempoLimiteMin: evaluacion?.tiempoLimiteMin ?? '',
    intentosMax: evaluacion?.intentosMax ?? '', ordenAleatorio: evaluacion?.ordenAleatorio ?? false,
  });
  const cambiar = (c) => (e) => setDatos({ ...datos, [c]: e.target.value });
  const lecciones = contenido.datos?.secciones.flatMap((s) => s.lecciones) ?? [];

  const guardar = async (e) => {
    e.preventDefault();
    const cuerpo = {
      ...datos,
      leccionId: datos.leccionId ? Number(datos.leccionId) : null,
      minimoAprobar: Number(datos.minimoAprobar),
      tiempoLimiteMin: datos.tiempoLimiteMin ? Number(datos.tiempoLimiteMin) : null,
      intentosMax: datos.intentosMax ? Number(datos.intentosMax) : null,
    };
    try {
      const { data } = evaluacion
        ? await api.put(`/evaluaciones/${evaluacion.id}`, cuerpo)
        : await api.post(`/cursos/${cursoId}/evaluaciones`, cuerpo);
      avisar(evaluacion ? 'Configuración guardada' : 'Evaluación creada');
      onGuardado(data);
      onCerrar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <Modal titulo={evaluacion ? 'Configurar evaluación' : 'Nueva evaluación'} onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="submit" form="form-evaluacion" className="boton">{evaluacion ? 'Guardar' : 'Crear'}</button>
    </>}>
      <form id="form-evaluacion" onSubmit={guardar}>
        <Campo etiqueta="Título *">
          <input type="text" required maxLength={150} value={datos.titulo} onChange={cambiar('titulo')} />
        </Campo>
        <Campo etiqueta="Instrucciones">
          <textarea rows={3} maxLength={5000} value={datos.instrucciones} onChange={cambiar('instrucciones')} />
        </Campo>
        <Campo etiqueta="Asociar a una lección (opcional)">
          <select value={datos.leccionId} onChange={cambiar('leccionId')}>
            <option value="">Evaluación general del curso</option>
            {lecciones.map((l) => <option key={l.id} value={l.id}>{l.titulo}</option>)}
          </select>
        </Campo>
        <div className="fila-campos">
          <Campo etiqueta="Mínimo para aprobar (%)">
            <input type="number" min={0} max={100} required value={datos.minimoAprobar} onChange={cambiar('minimoAprobar')} />
          </Campo>
          <Campo etiqueta="Tiempo límite (min)">
            <input type="number" min={1} max={600} placeholder="Sin límite" value={datos.tiempoLimiteMin} onChange={cambiar('tiempoLimiteMin')} />
          </Campo>
          <Campo etiqueta="Intentos máximos">
            <input type="number" min={1} max={50} placeholder="Ilimitados" value={datos.intentosMax} onChange={cambiar('intentosMax')} />
          </Campo>
        </div>
        <label className="casilla">
          <input type="checkbox" checked={datos.ordenAleatorio} onChange={(e) => setDatos({ ...datos, ordenAleatorio: e.target.checked })} />
          Mostrar las preguntas en orden aleatorio
        </label>
      </form>
    </Modal>
  );
}

export default function Evaluaciones({ cursoId }) {
  const navegar = useNavigate();
  const [nueva, setNueva] = useState(false);
  const { datos, cargando, error } = useConsulta(`/cursos/${cursoId}/evaluaciones`);

  return (
    <>
      <div className="encabezado">
        <div><h2>Evaluaciones</h2><p>Exámenes del curso con calificación automática o manual.</p></div>
        <button type="button" className="boton" onClick={() => setNueva(true)}><IconoMas />Nueva evaluación</button>
      </div>
      <div className="tarjeta">
        {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="Aún no hay evaluaciones." /> : (
          <table className="datos">
            <thead><tr><th>Evaluación</th><th>Ubicación</th><th className="centro">Preguntas</th><th className="centro">Mínimo</th><th className="centro">Intentos</th><th>Estado</th><th className="centro">Acciones</th></tr></thead>
            <tbody>
              {datos.map((e) => (
                <tr key={e.id}>
                  <td className="celda-principal"><strong>{e.titulo}</strong><span>{plural(e.puntajeTotal, 'punto', 'puntos')}</span></td>
                  <td>{e.leccion ?? 'General del curso'}</td>
                  <td className="centro">{e.preguntas}</td>
                  <td className="centro">{e.minimoAprobar} %</td>
                  <td className="centro">{e.intentosRealizados}</td>
                  <td><Insignia valor={e.estado} texto={e.estado === 'PUBLICADA' ? 'Publicada' : 'Borrador'} /></td>
                  <td className="centro"><Link className="icono-boton" to={`/evaluaciones/${e.id}`} title="Editar"><IconoLapiz /></Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      {nueva && <FormEvaluacion cursoId={cursoId} onCerrar={() => setNueva(false)} onGuardado={(e) => navegar(`/evaluaciones/${e.id}`)} />}
    </>
  );
}
