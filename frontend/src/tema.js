/** Diseños disponibles; los colores de cada uno están en estilos.css ([data-tema]). */
export const TEMAS = [
  { id: 'bosque', nombre: 'Bosque', muestra: ['#1f5a44', '#b7c88d', '#d9a441'] },
  { id: 'atardecer', nombre: 'Atardecer', muestra: ['#c93a22', '#ffb72b', '#7b2d5b'] },
];

const CLAVE = 'openaula_tema';

export function leerTema() {
  let guardado = null;
  try { guardado = localStorage.getItem(CLAVE); } catch { /* navegador sin almacenamiento: se usa el principal */ }
  return TEMAS.some((t) => t.id === guardado) ? guardado : TEMAS[0].id;
}

/** Cambia el diseño al instante y lo recuerda en este navegador. */
export function aplicarTema(id) {
  document.documentElement.dataset.tema = id;
  try { localStorage.setItem(CLAVE, id); } catch { /* sin almacenamiento, dura hasta recargar */ }
}
