/** Más estaciones que estas ya no se distinguen: se reparten a lo largo de la línea. */
const MAXIMO_ESTACIONES = 14;

/** Color de la línea de metro de un curso: el de su categoría, siempre el mismo. */
export function colorLinea(categoriaId) {
  return `var(--l${(((Number(categoriaId) || 1) - 1) % 6) + 1})`;
}

/**
 * Dibuja un curso como una línea de metro: una estación por lección.
 * Con `progreso` marca el tramo recorrido y se anuncia como barra de avance;
 * sin él es solo la línea del curso (decorativa).
 */
export function Trayecto({ progreso, lecciones, color = 'var(--primario)' }) {
  const cantidad = Math.max(2, Math.min(MAXIMO_ESTACIONES, Number(lecciones) || 0));
  const conAvance = progreso !== undefined && progreso !== null;
  const valor = Math.min(100, Math.max(0, Number(progreso) || 0));
  return (
    <div className={`trayecto ${conAvance ? '' : 'trayecto-linea'}`} style={{ '--linea': color }}
         {...(conAvance
           ? { role: 'progressbar', 'aria-label': 'Avance del curso', 'aria-valuenow': valor, 'aria-valuemin': 0, 'aria-valuemax': 100 }
           : { 'aria-hidden': true })}>
      {conAvance && <span className="trayecto-recorrido" style={{ width: `${valor}%` }} />}
      {Array.from({ length: cantidad }, (_, i) => {
        const posicion = (i / (cantidad - 1)) * 100;
        return (
          <span key={i} className={`estacion ${conAvance && valor > 0 && posicion <= valor ? 'pasada' : ''}`}
                style={{ left: `calc(6px + (100% - 12px) * ${posicion / 100})` }} />
        );
      })}
    </div>
  );
}
