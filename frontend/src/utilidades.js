/** Textos y formatos compartidos por varias pantallas. */

export const ESTADOS_CURSO = {
  BORRADOR: 'Borrador', EN_REVISION: 'En revisión', PUBLICADO: 'Publicado', ARCHIVADO: 'Archivado',
};
export const NIVELES = { PRINCIPIANTE: 'Principiante', INTERMEDIO: 'Intermedio', AVANZADO: 'Avanzado' };
export const TIPOS_LECCION = {
  VIDEO: 'Video', LECTURA: 'Lectura', DOCUMENTO: 'Documento', ENLACE: 'Enlace', PRACTICA: 'Práctica',
};
export const TIPOS_PREGUNTA = {
  OPCION_MULTIPLE: 'Opción múltiple', VERDADERO_FALSO: 'Verdadero / falso',
  RESPUESTA_CORTA: 'Respuesta corta', ENSAYO: 'Ensayo (calificación manual)',
};
export const ROLES = { ADMINISTRADOR: 'Administrador', INSTRUCTOR: 'Instructor', ESTUDIANTE: 'Estudiante' };
export const ESTADOS_INTENTO = { EN_CURSO: 'En curso', POR_CALIFICAR: 'Por calificar', CALIFICADO: 'Calificado' };

export function fecha(valor) {
  if (!valor) return '—';
  return new Date(valor).toLocaleDateString('es-PE', { day: '2-digit', month: 'short', year: 'numeric' });
}

export function fechaHora(valor) {
  if (!valor) return '—';
  return new Date(valor).toLocaleString('es-PE', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
}

export function duracion(minutos) {
  if (!minutos) return '0 min';
  const h = Math.floor(minutos / 60);
  const m = minutos % 60;
  return h ? `${h} h${m ? ` ${m} min` : ''}` : `${m} min`;
}

/** Precio en soles: «Gratis» o «S/ 39.00». */
export function precioTexto(precio) {
  const n = Number(precio) || 0;
  return n > 0 ? `S/ ${n.toFixed(2)}` : 'Gratis';
}

export const esDePago = (curso) => Number(curso?.precio) > 0;

/** "1 lección", "3 lecciones": elige singular o plural según la cantidad. */
export function plural(cantidad, singular, varios) {
  return `${cantidad} ${Number(cantidad) === 1 ? singular : varios}`;
}

export function iniciales(nombre = '') {
  return nombre.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
}

/** Identificador de un video de YouTube (watch?v=, youtu.be/), o null si el enlace no es de YouTube. */
export function idYoutube(url) {
  try {
    const u = new URL(url);
    if (u.hostname.replace(/^www\./, '') === 'youtube.com' && u.searchParams.get('v')) return u.searchParams.get('v');
    if (u.hostname === 'youtu.be') return u.pathname.slice(1) || null;
  } catch {
    return null;
  }
  return null;
}

/** Convierte un enlace de YouTube o Vimeo en su versión para incrustar; si no lo es, devuelve null. */
export function urlIncrustable(url) {
  if (!url) return null;
  try {
    const u = new URL(url);
    if (u.hostname.includes('youtube.com') && u.searchParams.get('v')) {
      return `https://www.youtube-nocookie.com/embed/${encodeURIComponent(u.searchParams.get('v'))}`;
    }
    if (u.hostname === 'youtu.be') {
      return `https://www.youtube-nocookie.com/embed/${encodeURIComponent(u.pathname.slice(1))}`;
    }
    if (u.hostname.includes('vimeo.com')) {
      const id = u.pathname.split('/').filter(Boolean).pop();
      if (/^\d+$/.test(id)) return `https://player.vimeo.com/video/${id}`;
    }
  } catch {
    return null;
  }
  return null;
}

/** Solo se muestran como enlace las direcciones http/https (bloquea "javascript:"). */
export function urlSegura(url) {
  return typeof url === 'string' && /^https?:\/\//i.test(url) ? url : null;
}

/** Fecha "2027-07-31" (sin hora) mostrada como "31 jul. 2027", sin desfase por zona horaria. */
export function fechaCorta(iso) {
  if (!iso) return '—';
  const [a, m, d] = iso.split('-').map(Number);
  return new Date(a, m - 1, d).toLocaleDateString('es-PE', { day: '2-digit', month: 'short', year: 'numeric' });
}

/**
 * Imagen de portada de un curso: la subida al servidor tiene prioridad; si no hay,
 * se usa el enlace externo (solo http/https). `version` evita ver una copia vieja tras cambiarla.
 */
export function portadaDe(curso, apiUrl, version = '') {
  if (curso?.portadaSubida) return `${apiUrl}/api/cursos/${curso.id}/portada${version ? `?v=${version}` : ''}`;
  return urlSegura(curso?.imagenUrl);
}
