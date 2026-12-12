import { BarraProgreso, Cargando, Vacio, useConsulta } from '../../componentes/Comunes';

function Cifra({ valor, texto }) {
  return (
    <div className="tarjeta cifra">
      <span className="rotulo">{texto}</span>
      <div className="cifra-valor">{valor}</div>
    </div>
  );
}

/** Pestaña Estadísticas: avance de los estudiantes y desempeño en las evaluaciones del curso. */
export default function Estadisticas({ cursoId }) {
  const { datos: e, cargando, error } = useConsulta(`/cursos/${cursoId}/estadisticas`);
  if (cargando && !e) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  const mayorTramo = Math.max(1, ...e.avance.map((t) => t.estudiantes));
  return (
    <>
      <div className="rejilla rejilla-4" style={{ marginBottom: 16 }}>
        <Cifra valor={e.matriculados} texto="Matriculados" />
        <Cifra valor={`${e.avancePromedio} %`} texto="Avance promedio" />
        <Cifra valor={e.completados} texto="Terminaron" />
        <Cifra valor={e.certificados} texto="Certificados" />
      </div>

      <div className="rejilla rejilla-2">
        <div className="tarjeta tarjeta-cuerpo">
          <h3 style={{ marginBottom: 14 }}>Distribución del avance</h3>
          {e.matriculados === 0 ? <Vacio texto="Aún no hay estudiantes matriculados." /> : e.avance.map((t) => (
            <div key={t.nombre} className="grafico-fila">
              <span className="grafico-etiqueta">{t.nombre}</span>
              <div className="grafico-barra"><div style={{ width: `${(t.estudiantes / mayorTramo) * 100}%` }} /></div>
              <span className="grafico-valor">{t.estudiantes}</span>
            </div>
          ))}
        </div>

        <div className="tarjeta tarjeta-cuerpo">
          <h3 style={{ marginBottom: 14 }}>Evaluaciones</h3>
          {e.evaluaciones.length === 0 ? <Vacio texto="El curso no tiene evaluaciones." /> : e.evaluaciones.map((v) => (
            <div key={v.id} className="estadistica-evaluacion">
              <strong>{v.titulo}</strong>
              <div className="curso-meta">
                <span>{v.estudiantes} estudiante(s) · {v.intentos} intento(s)</span>
                <span>Promedio: {v.promedio == null ? '—' : `${v.promedio} %`}</span>
              </div>
              <div className="curso-meta">
                <span style={{ color: 'var(--acento)' }}>Aprobados: {v.aprobados}</span>
                <span style={{ color: 'var(--peligro)' }}>Desaprobados: {v.desaprobados}</span>
                {v.porCalificar > 0 && <span style={{ color: 'var(--aviso)' }}>Por calificar: {v.porCalificar}</span>}
              </div>
            </div>
          ))}
        </div>
      </div>

      <div className="tarjeta" style={{ marginTop: 16 }}>
        <div className="tarjeta-cuerpo" style={{ paddingBottom: 0 }}><h3>Avance por lección</h3></div>
        {e.lecciones.length === 0 ? <Vacio texto="El curso aún no tiene lecciones." /> : (
          <div className="tabla-envoltura">
            <table className="datos">
              <thead><tr><th>Sección</th><th>Lección</th><th className="centro">Completada por</th><th style={{ width: 200 }}>Porcentaje</th></tr></thead>
              <tbody>
                {e.lecciones.map((l) => (
                  <tr key={l.id}>
                    <td className="tenue">{l.seccion}</td>
                    <td>{l.titulo}</td>
                    <td className="centro">{l.completadas} de {e.matriculados}</td>
                    <td><BarraProgreso valor={l.porcentaje} /><span className="pequeno tenue">{l.porcentaje} %</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
