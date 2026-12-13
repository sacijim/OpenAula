import { plural } from '../utilidades';
import { useConsulta } from './Comunes';

const DIAS = [['L', 'lunes'], ['M', 'martes'], ['X', 'miércoles'], ['J', 'jueves'], ['V', 'viernes'], ['S', 'sábado'], ['D', 'domingo']];

/** Suma días a una fecha "2027-03-08" sin que la zona horaria la desplace. */
function sumarDias(iso, dias) {
  const [a, m, d] = iso.split('-').map(Number);
  const f = new Date(a, m - 1, d + dias);
  return `${f.getFullYear()}-${String(f.getMonth() + 1).padStart(2, '0')}-${String(f.getDate()).padStart(2, '0')}`;
}

/** Si una consulta falla se dice y se puede reintentar, sin tapar el resto de la página. */
function Fallo({ mensaje, reintentar }) {
  return (
    <p className="texto-peligro pequeno" role="alert">
      {mensaje} <button type="button" className="boton boton-secundario boton-pequeno" onClick={reintentar}>Reintentar</button>
    </p>
  );
}

function Racha() {
  const { datos, error, recargar } = useConsulta('/constancia/mia');
  return (
    <section className="tarjeta tarjeta-cuerpo" aria-labelledby="titulo-racha">
      <h2 id="titulo-racha">Tu racha</h2>
      {error ? <Fallo mensaje={error} reintentar={recargar} /> : !datos ? <p className="tenue">Cargando…</p> : (
        <>
          <p className="racha-valor"><strong>{datos.racha}</strong> {Number(datos.racha) === 1 ? 'día seguido' : 'días seguidos'}</p>
          <ul className="racha-semana">
            {DIAS.map(([letra, nombre], i) => {
              const fecha = sumarDias(datos.inicioSemana, i);
              const hecho = datos.diasSemana.includes(fecha);
              return (
                <li key={nombre} className={`${hecho ? 'hecho' : ''} ${fecha === datos.hoy ? 'hoy' : ''}`}>
                  <span aria-hidden="true">{letra}</span>
                  <span className="solo-lector">{nombre}: {hecho ? 'estudiaste' : 'sin actividad'}{fecha === datos.hoy ? ' (hoy)' : ''}</span>
                </li>
              );
            })}
          </ul>
          <p className="pequeno tenue">
            {datos.estudioHoy ? '¡Hoy ya cuentas!'
              : datos.racha > 0 ? 'Completa una lección o empieza una evaluación hoy para no perderla.'
              : 'Completa una lección o empieza una evaluación para iniciar tu racha.'}
          </p>
        </>
      )}
    </section>
  );
}

function Ranking() {
  const { datos, error, recargar } = useConsulta('/constancia/ranking');
  return (
    <section className="tarjeta tarjeta-cuerpo" aria-labelledby="titulo-ranking">
      <h2 id="titulo-ranking">Ranking de la semana</h2>
      {error ? <Fallo mensaje={error} reintentar={recargar} /> : !datos ? <p className="tenue">Cargando…</p>
        : datos.puestos.length === 0 ? <p className="tenue">Nadie ha estudiado todavía esta semana. ¡Sé la primera persona!</p> : (
          <ol className="ranking">
            {datos.puestos.map((p) => (
              <li key={p.puesto} className={p.yo ? 'yo' : ''}>
                <span className="ranking-puesto" aria-hidden="true">{p.puesto}</span>
                <span className="ranking-nombre">{p.nombre}{p.yo && ' (tú)'}</span>
                <span className="pequeno tenue">{plural(p.dias, 'día', 'días')} · {plural(p.lecciones, 'lección', 'lecciones')}</span>
              </li>
            ))}
          </ol>
        )}
    </section>
  );
}

export default function Constancia() {
  return (
    <div className="constancia">
      <Racha />
      <Ranking />
    </div>
  );
}
