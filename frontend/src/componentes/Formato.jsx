import { Fragment, useEffect, useRef, useState } from 'react';
import { idYoutube, urlSegura } from '../utilidades';

/*
 * Texto con formato para las lecciones, sin HTML.
 * El instructor escribe marcas sencillas (como en un chat) y aquí se convierten en
 * elementos de React. Nunca se interpreta HTML: si alguien escribe <script>, se ve
 * como texto. Es como un molde de galletas: solo salen las formas que el molde permite.
 *
 *   # Título          ## Subtítulo        > Nota destacada
 *   - viñeta          1. paso numerado
 *   **negrita**       *cursiva*           `código`        [texto](https://enlace)
 *   Varias líneas seguidas que son solo `código` forman un bloque de código (`` deja una línea vacía).
 *   Entre una línea ``` y la siguiente ``` el texto se muestra tal cual, como bloque de código.
 *   ![descripción](/img-cursos/…) muestra una imagen del propio sitio (solo de esa carpeta).
 *   @video(https://www.youtube.com/watch?v=…) Pie   inserta un video de YouTube entre los párrafos.
 */

const VIDEO = /^@video\((\S+)\)\s*(.*)$/;

/** Identificador de YouTube válido (11 caracteres) de una línea @video(...); si no lo es, null. */
function videoDeLinea(linea) {
  const m = VIDEO.exec(linea.trim());
  const id = m && idYoutube(m[1]);
  return id && /^[\w-]{11}$/.test(id) ? { id, pie: m[2] } : null;
}

/** Videos de YouTube que el texto ya muestra entre sus párrafos (para no repetirlos en otro lugar). */
export function videosEnTexto(texto) {
  return new Set((texto ?? '').split('\n').map(videoDeLinea).filter(Boolean).map((v) => v.id));
}

const EN_LINEA = /(\*\*[^*]+\*\*|\*[^*\s][^*]*\*|`[^`]+`|\[[^\]]+\]\([^)\s]+\))/g;

/** Convierte las marcas de una línea (negrita, cursiva, código, enlaces) en elementos. */
function enLinea(texto, clave) {
  return texto.split(EN_LINEA).map((parte, i) => {
    const k = `${clave}-${i}`;
    if (parte.startsWith('**') && parte.endsWith('**') && parte.length > 4) return <strong key={k}>{parte.slice(2, -2)}</strong>;
    if (parte.startsWith('`') && parte.endsWith('`') && parte.length > 2) return <code key={k}>{parte.slice(1, -1)}</code>;
    if (parte.startsWith('*') && parte.endsWith('*') && parte.length > 2) return <em key={k}>{parte.slice(1, -1)}</em>;
    const enlace = /^\[([^\]]+)\]\(([^)\s]+)\)$/.exec(parte);
    if (enlace) {
      const url = urlSegura(enlace[2]);
      return url
        ? <a key={k} href={url} target="_blank" rel="noopener noreferrer">{enlace[1]}</a>
        : <Fragment key={k}>{enlace[1]}</Fragment>;
    }
    return <Fragment key={k}>{parte}</Fragment>;
  });
}

/** Agrupa las líneas en bloques: títulos, listas, citas y párrafos. */
function bloques(texto) {
  const resultado = [];
  let actual = null;
  const cerrar = () => { if (actual) resultado.push(actual); actual = null; };
  let cerco = null;
  for (const linea of texto.replace(/\r/g, '').split('\n')) {
    const t = linea.trimEnd();
    let m;
    // Bloque cercado con ```: cada línea se guarda tal cual, incluso vacía o con comillas invertidas.
    if (t.trim() === '```') {
      if (cerco) { resultado.push(cerco); cerco = null; } else { cerrar(); cerco = { tipo: 'codigo', lineas: [], cercado: true }; }
      continue;
    }
    if (cerco) { cerco.lineas.push(linea); continue; }
    if (!t.trim()) { cerrar(); continue; }
    // Imagen: solo archivos del propio sitio en /img-cursos/, nunca direcciones externas.
    if ((m = /^!\[([^\]]*)\]\((\/img-cursos\/[\w\-./]+\.(?:png|jpg|webp))\)$/.exec(t.trim())) && !m[2].includes('..')) {
      cerrar(); resultado.push({ tipo: 'imagen', lineas: [m[1], m[2]] }); continue;
    }
    // Video de YouTube intercalado en el texto (solo YouTube, con un identificador válido).
    const video = videoDeLinea(t);
    if (video) { cerrar(); resultado.push({ tipo: 'video', lineas: [video.id, video.pie] }); continue; }
    if ((m = /^(#{1,2})\s+(.*)$/.exec(t))) { cerrar(); resultado.push({ tipo: m[1].length === 1 ? 'h3' : 'h4', lineas: [m[2]] }); continue; }
    if ((m = /^\s*[-*]\s+(.*)$/.exec(t))) { if (actual?.tipo !== 'ul') { cerrar(); actual = { tipo: 'ul', lineas: [] }; } actual.lineas.push(m[1]); continue; }
    if ((m = /^\s*\d+[.)]\s+(.*)$/.exec(t))) { if (actual?.tipo !== 'ol') { cerrar(); actual = { tipo: 'ol', lineas: [] }; } actual.lineas.push(m[1]); continue; }
    if ((m = /^`([^`]*)`$/.exec(t))) { if (actual?.tipo !== 'codigo') { cerrar(); actual = { tipo: 'codigo', lineas: [] }; } actual.lineas.push(m[1]); continue; }
    if ((m = /^>\s?(.*)$/.exec(t))) { if (actual?.tipo !== 'cita') { cerrar(); actual = { tipo: 'cita', lineas: [] }; } actual.lineas.push(m[1]); continue; }
    if (actual?.tipo !== 'p') { cerrar(); actual = { tipo: 'p', lineas: [] }; }
    actual.lineas.push(t);
  }
  cerrar();
  if (cerco) resultado.push(cerco);
  return resultado;
}

/** Bloque de código con botón para copiarlo al portapapeles. */
function BloqueCodigo({ codigo }) {
  const [copiado, setCopiado] = useState(false);
  useEffect(() => {
    if (!copiado) return undefined;
    const t = setTimeout(() => setCopiado(false), 1800);
    return () => clearTimeout(t);
  }, [copiado]);
  const copiar = async () => {
    try { await navigator.clipboard.writeText(codigo); setCopiado(true); } catch { /* sin permiso de portapapeles */ }
  };
  return (
    <div className="codigo-envoltura">
      <button type="button" className="codigo-copiar" onClick={copiar} aria-live="polite">{copiado ? 'Copiado ✓' : 'Copiar'}</button>
      <pre className="codigo"><code>{codigo}</code></pre>
    </div>
  );
}

/** Muestra un texto con formato. */
export function TextoConFormato({ texto, className = '' }) {
  if (!texto) return null;
  return (
    <div className={`texto-formato ${className}`}>
      {bloques(texto).map((b, i) => {
        const conSaltos = (lineas) => lineas.map((l, j) => (
          <Fragment key={j}>{j > 0 && <br />}{enLinea(l, `${i}-${j}`)}</Fragment>
        ));
        switch (b.tipo) {
          case 'h3': return <h3 key={i}>{enLinea(b.lineas[0], i)}</h3>;
          case 'h4': return <h4 key={i}>{enLinea(b.lineas[0], i)}</h4>;
          case 'ul': return <ul key={i}>{b.lineas.map((l, j) => <li key={j}>{enLinea(l, `${i}-${j}`)}</li>)}</ul>;
          case 'ol': return <ol key={i}>{b.lineas.map((l, j) => <li key={j}>{enLinea(l, `${i}-${j}`)}</li>)}</ol>;
          case 'cita': return <blockquote key={i}>{conSaltos(b.lineas)}</blockquote>;
          case 'imagen': return (
            <figure key={i} className="formato-imagen">
              <img src={b.lineas[1]} alt={b.lineas[0]} loading="lazy" />
              {b.lineas[0] && <figcaption>{b.lineas[0]}</figcaption>}
            </figure>
          );
          case 'video': return (
            <figure key={i} className="formato-video">
              <div className="video-marco">
                <iframe src={`https://www.youtube-nocookie.com/embed/${b.lineas[0]}?rel=0`} title={b.lineas[1] || 'Video de la lección'}
                        loading="lazy" allowFullScreen allow="accelerometer; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                        sandbox="allow-scripts allow-same-origin allow-presentation" />
              </div>
              {b.lineas[1] && <figcaption>{enLinea(b.lineas[1], `${i}-pie`)}</figcaption>}
            </figure>
          );
          // Una sola línea de código queda en su párrafo; dos o más forman un bloque.
          case 'codigo': return b.lineas.length > 1 || b.cercado
            ? <BloqueCodigo key={i} codigo={b.lineas.join('\n')} />
            : <p key={i}><code>{b.lineas[0]}</code></p>;
          default: return <p key={i}>{conSaltos(b.lineas)}</p>;
        }
      })}
    </div>
  );
}

const HERRAMIENTAS = [
  { texto: 'B', titulo: 'Negrita', envolver: ['**', '**'], estilo: { fontWeight: 800 } },
  { texto: 'I', titulo: 'Cursiva', envolver: ['*', '*'], estilo: { fontStyle: 'italic' } },
  { texto: 'H', titulo: 'Subtítulo', prefijo: '## ' },
  { texto: '•', titulo: 'Lista con viñetas', prefijo: '- ' },
  { texto: '1.', titulo: 'Lista numerada', prefijo: '1. ' },
  { texto: '❝', titulo: 'Nota destacada', prefijo: '> ' },
  { texto: '</>', titulo: 'Código', envolver: ['`', '`'] },
  { texto: '🔗', titulo: 'Enlace', envolver: ['[', '](https://)'] },
  { texto: '▶', titulo: 'Video de YouTube', linea: '@video(https://www.youtube.com/watch?v=) Pie del video' },
];

/** Área de texto con barra de formato, vista previa y opción de ampliar. */
export function EditorFormato({ valor, onCambio, maxLength = 20000, filas = 8, id }) {
  const area = useRef(null);
  const [vista, setVista] = useState(false);
  const [amplio, setAmplio] = useState(false);

  const aplicar = (h) => {
    const el = area.current;
    const ini = el.selectionStart;
    const fin = el.selectionEnd;
    let nuevo;
    let cursor;
    if (h.linea) {
      // Un video ocupa su propia línea, entre dos párrafos.
      const antes = valor.slice(0, ini);
      const separador = antes && !antes.endsWith('\n') ? '\n' : '';
      nuevo = antes + separador + h.linea + '\n' + valor.slice(fin);
      const pos = antes.length + separador.length + h.linea.indexOf(')');
      cursor = [pos, pos];
    } else if (h.envolver) {
      const [a, z] = h.envolver;
      const elegido = valor.slice(ini, fin) || (h.titulo === 'Enlace' ? 'texto del enlace' : 'texto');
      nuevo = valor.slice(0, ini) + a + elegido + z + valor.slice(fin);
      cursor = [ini + a.length, ini + a.length + elegido.length];
    } else {
      // Prefijo al inicio de cada línea seleccionada.
      const inicioLinea = valor.lastIndexOf('\n', ini - 1) + 1;
      const bloque = valor.slice(inicioLinea, fin);
      const conPrefijo = bloque.split('\n').map((l, i) => (h.prefijo === '1. ' ? `${i + 1}. ` : h.prefijo) + l).join('\n');
      nuevo = valor.slice(0, inicioLinea) + conPrefijo + valor.slice(fin);
      cursor = [inicioLinea + conPrefijo.length, inicioLinea + conPrefijo.length];
    }
    if (nuevo.length > maxLength) return;
    onCambio(nuevo);
    requestAnimationFrame(() => { el.focus(); el.setSelectionRange(...cursor); });
  };

  return (
    <div className={`editor-formato ${amplio ? 'amplio' : ''}`}>
      <div className="editor-barra" role="toolbar" aria-label="Formato del texto">
        {HERRAMIENTAS.map((h) => (
          <button key={h.titulo} type="button" className="editor-boton" title={h.titulo} aria-label={h.titulo}
                  style={h.estilo} onClick={() => aplicar(h)} disabled={vista}>{h.texto}</button>
        ))}
        <span className="editor-separador" />
        <button type="button" className={`editor-boton texto ${vista ? 'activo' : ''}`} onClick={() => setVista(!vista)}>
          {vista ? 'Editar' : 'Vista previa'}
        </button>
        <button type="button" className="editor-boton texto" onClick={() => setAmplio(!amplio)}>
          {amplio ? 'Reducir' : 'Ampliar'}
        </button>
      </div>
      {vista
        ? <div className="editor-vista">{valor ? <TextoConFormato texto={valor} /> : <span className="tenue">Nada que mostrar todavía.</span>}</div>
        : <textarea id={id} ref={area} rows={amplio ? 20 : filas} maxLength={maxLength} value={valor}
                    onChange={(e) => onCambio(e.target.value)} />}
      <span className="ayuda">**negrita**, *cursiva*, ## subtítulo, - viñeta, 1. lista, &gt; nota, [texto](https://…), @video(enlace de YouTube) pie; líneas seguidas de `código` forman un bloque. No se admite HTML.</span>
    </div>
  );
}
