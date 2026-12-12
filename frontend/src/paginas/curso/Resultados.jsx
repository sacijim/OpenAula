import { Link } from 'react-router-dom';
import { Cargando, Insignia, Vacio, useConsulta } from '../../componentes/Comunes';
import { ESTADOS_INTENTO, fechaHora } from '../../utilidades';

export default function Resultados({ cursoId }) {
  const { datos, cargando, error } = useConsulta(`/cursos/${cursoId}/resultados`);
  return (
    <>
      <div className="encabezado"><div><h2>Resultados</h2><p>Intentos de los estudiantes. Los ensayos esperan tu calificación.</p></div></div>
      <div className="tarjeta">
        {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="Aún no hay intentos registrados." /> : (
          <table className="datos">
            <thead><tr><th>Estudiante</th><th>Evaluación</th><th>Enviado</th><th className="centro">Puntaje</th><th className="centro">Nota</th><th>Estado</th><th /></tr></thead>
            <tbody>
              {datos.map((r) => (
                <tr key={r.intentoId}>
                  <td><strong>{r.estudiante}</strong></td>
                  <td>{r.evaluacion}</td>
                  <td>{fechaHora(r.fin)}</td>
                  <td className="centro">{r.puntaje ?? '—'} / {r.puntajeMaximo}</td>
                  <td className="centro">{r.porcentaje != null ? `${r.porcentaje} %` : '—'}</td>
                  <td>
                    {r.aprobado == null
                      ? <Insignia valor={r.estado} texto={ESTADOS_INTENTO[r.estado]} />
                      : <Insignia valor={r.aprobado ? 'aprobado' : 'desaprobado'} texto={r.aprobado ? 'Aprobado' : 'Desaprobado'} />}
                  </td>
                  <td>{r.estado !== 'EN_CURSO' && <Link to={`/intentos/${r.intentoId}`}>{r.estado === 'POR_CALIFICAR' ? 'Calificar' : 'Ver detalle'}</Link>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}
