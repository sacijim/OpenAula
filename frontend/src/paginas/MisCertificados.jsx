import { Link } from 'react-router-dom';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import { duracion, fecha } from '../utilidades';

/** Certificados obtenidos por el estudiante. */
export default function MisCertificados() {
  const { datos, cargando, error } = useConsulta('/certificados/mios');

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Mis certificados</h1>
          <p>Se emiten al completar todas las lecciones de un curso y aprobar sus evaluaciones.</p>
        </div>
      </div>
      {cargando && <Cargando />}
      {error && <Vacio texto={error} />}
      {datos && datos.length === 0 && (
        <div className="tarjeta"><Vacio texto="Aún no tienes certificados. Completa un curso para obtener el primero.">
          <Link to="/mis-cursos" className="boton boton-secundario" style={{ marginTop: 12 }}>Ir a mis cursos</Link>
        </Vacio></div>
      )}
      {datos?.length > 0 && (
        <div className="rejilla rejilla-3">
          {datos.map((c) => (
            <div key={c.id} className="tarjeta certificado-ficha">
              <div className="tarjeta-cuerpo" style={{ display: 'grid', gap: 6 }}>
                <h3>{c.curso}</h3>
                <span className="tenue pequeno">Instructor: {c.instructor}{c.duracionMin ? ` · ${duracion(c.duracionMin)}` : ''}</span>
                <span className="pequeno">Emitido el {fecha(c.emitidoEn)} · <b>{c.codigo}</b></span>
                {c.revocado && <Insignia valor="anulada" texto="Revocado" />}
                <div className="curso-pie">
                  <Link className="boton boton-pequeno" to={`/verificar/${c.codigo}`}>Ver e imprimir</Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
