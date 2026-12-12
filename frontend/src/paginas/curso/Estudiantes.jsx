import { BarraProgreso, Cargando, Insignia, Vacio, useConsulta } from '../../componentes/Comunes';
import { fecha, iniciales } from '../../utilidades';

const ESTADOS = { ACTIVA: 'Activa', COMPLETADA: 'Completada', ANULADA: 'Anulada' };

export default function Estudiantes({ cursoId }) {
  const { datos, cargando, error } = useConsulta(`/cursos/${cursoId}/estudiantes`);
  return (
    <>
      <div className="encabezado"><div><h2>Estudiantes</h2><p>Personas matriculadas y su avance en el curso.</p></div></div>
      <div className="tarjeta">
        {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="Aún no hay estudiantes matriculados." /> : (
          <table className="datos">
            <thead><tr><th>Estudiante</th><th>Matrícula</th><th>Estado</th><th style={{ width: 220 }}>Avance</th></tr></thead>
            <tbody>
              {datos.map((m) => (
                <tr key={m.id}>
                  <td>
                    <div className="leccion-info">
                      <div className="avatar">{iniciales(m.estudiante)}</div>
                      <div className="celda-principal"><strong>{m.estudiante}</strong><span>{m.email}</span></div>
                    </div>
                  </td>
                  <td>{fecha(m.fecha)}</td>
                  <td><Insignia valor={m.estado} texto={ESTADOS[m.estado]} /></td>
                  <td><BarraProgreso valor={m.progreso} /><span className="pequeno tenue">{m.progreso} %</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}
