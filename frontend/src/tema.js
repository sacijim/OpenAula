/**
 * Diseños disponibles. La forma (plano técnico + mapa de metro) es la misma en los dos
 * ([data-diseno]); cambian los colores ([data-tema]). Ambos se definen en estilos.css.
 */
export const TEMAS = [
  { id: 'plano', nombre: 'Plano y metro', muestra: ['#17508f', '#c44a22', '#f2b632'] },
  { id: 'bosque', nombre: 'Bosque', muestra: ['#1f5a44', '#b7c88d', '#d9a441'] },
];

const CLAVE = 'openaula_tema';

/** Un valor guardado que ya no existe (por ejemplo, "atardecer") vuelve al diseño principal. */
export function leerTema() {
  let guardado = null;
  try { guardado = localStorage.getItem(CLAVE); } catch { /* navegador sin almacenamiento: se usa el principal */ }
  return TEMAS.some((t) => t.id === guardado) ? guardado : TEMAS[0].id;
}

/** Cambia los colores al instante. */
export function aplicarTema(id) {
  document.documentElement.dataset.diseno = 'plano';
  document.documentElement.dataset.tema = id;
}

/** Aplica el diseño que eligió la persona y lo recuerda en este navegador. */
export function elegirTema(id) {
  aplicarTema(id);
  try { localStorage.setItem(CLAVE, id); } catch { /* sin almacenamiento, dura hasta recargar */ }
}
