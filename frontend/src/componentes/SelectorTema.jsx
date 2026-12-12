import { useState } from 'react';
import { TEMAS, aplicarTema, leerTema } from '../tema';

/** Elección entre los dos diseños de la plataforma. */
export default function SelectorTema() {
  const [actual, setActual] = useState(leerTema);
  const elegir = (id) => { aplicarTema(id); setActual(id); };
  return (
    <fieldset className="selector-tema">
      <legend>Diseño</legend>
      {TEMAS.map((t) => (
        <button key={t.id} type="button" className="tema-opcion" aria-pressed={actual === t.id} onClick={() => elegir(t.id)}>
          <span className="tema-muestra" aria-hidden="true">{t.muestra.map((c) => <i key={c} style={{ background: c }} />)}</span>
          {t.nombre}
        </button>
      ))}
    </fieldset>
  );
}
