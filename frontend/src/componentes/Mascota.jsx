import { useEffect, useRef, useState } from 'react';

/*
 * Koda, el búho mascota de OpenAula: dibujo vectorial propio (SVG), animado solo con CSS.
 * Estados: quieto, saltando, trepando, hablando, pensando y saludando (ver estilos.css, «Mascota»).
 * Con «prefers-reduced-motion» queda inmóvil.
 */

/** true si la persona pidió al sistema reducir las animaciones. */
export function sinMovimiento() {
  return typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
}

/** Las pupilas siguen al puntero, como máximo 3 unidades del dibujo hacia cada lado. */
function useMirada(activo, svg) {
  useEffect(() => {
    if (!activo || sinMovimiento()) return undefined;
    let cuadro = 0;
    const mover = (e) => {
      cancelAnimationFrame(cuadro);
      cuadro = requestAnimationFrame(() => {
        const nodo = svg.current;
        if (!nodo) return;
        const r = nodo.getBoundingClientRect();
        const dx = e.clientX - (r.left + r.width / 2);
        const dy = e.clientY - (r.top + r.height * 0.4);
        const d = Math.hypot(dx, dy) || 1;
        const k = Math.min(1, d / 260) * 3;
        nodo.style.setProperty('--mx', `${((dx / d) * k).toFixed(2)}px`);
        nodo.style.setProperty('--my', `${((dy / d) * k).toFixed(2)}px`);
      });
    };
    window.addEventListener('pointermove', mover, { passive: true });
    return () => { cancelAnimationFrame(cuadro); window.removeEventListener('pointermove', mover); };
  }, [activo, svg]);
}

export default function Buhito({ estado = 'quieto', gorro = false, mirar = false, className = '', titulo }) {
  const svg = useRef(null);
  useMirada(mirar, svg);
  const accesible = titulo ? { role: 'img', 'aria-label': titulo } : { 'aria-hidden': true };

  return (
    <svg ref={svg} viewBox="0 0 120 132" className={`buhito ${estado} ${className}`} focusable="false" {...accesible}>
      <ellipse className="m-sombra" cx="60" cy="126" rx="27" ry="4" />
      <g className="m-cuerpo">
        <g className="m-pata m-pata-i"><ellipse cx="46" cy="123" rx="7" ry="3.6" /><path d="M43 122v3M46 122v3.4M49 122v3" /></g>
        <g className="m-pata m-pata-d"><ellipse cx="74" cy="123" rx="7" ry="3.6" /><path d="M71 122v3M74 122v3.4M77 122v3" /></g>

        <path className="m-oscuro" d="M35 32 Q27 16 21 5 Q39 8 52 22 Z" />
        <path className="m-oscuro" d="M85 32 Q93 16 99 5 Q81 8 68 22 Z" />
        <path className="m-piel" d="M60 16C88 16 102 38 102 70C102 102 84 122 60 122C36 122 18 102 18 70C18 38 32 16 60 16Z" />
        <path className="m-pecho" d="M60 73C78 73 88 87 88 101C88 115 76 121 60 121C44 121 32 115 32 101C32 87 42 73 60 73Z" />
        <path className="m-plumas" d="M47 93q4.5 4 9 0M64 93q4.5 4 9 0M55.5 103q4.5 4 9 0M42 106q4 3.5 8 0M70 106q4 3.5 8 0M50 113q4 3.5 8 0M62 113q4 3.5 8 0" />

        <circle className="m-cara" cx="45" cy="54" r="20" />
        <circle className="m-cara" cx="75" cy="54" r="20" />
        <circle className="m-ojo" cx="45" cy="54" r="14" />
        <circle className="m-ojo" cx="75" cy="54" r="14" />
        <g className="m-pupilas">
          <circle className="m-pupila" cx="45" cy="55" r="7.2" />
          <circle className="m-pupila" cx="75" cy="55" r="7.2" />
          <circle className="m-brillo" cx="42.4" cy="52" r="2.5" />
          <circle className="m-brillo" cx="72.4" cy="52" r="2.5" />
        </g>
        <ellipse className="m-parpado m-parpado-i" cx="45" cy="54" rx="14.6" ry="14.6" />
        <ellipse className="m-parpado m-parpado-d" cx="75" cy="54" rx="14.6" ry="14.6" />
        <ellipse className="m-mejilla" cx="30" cy="70" rx="5.5" ry="3.2" />
        <ellipse className="m-mejilla" cx="90" cy="70" rx="5.5" ry="3.2" />

        <ellipse className="m-boca" cx="60" cy="74.5" rx="4.6" ry="3.6" />
        <path className="m-pico" d="M52.5 64Q60 59.5 67.5 64Q64 71.5 60 76Q56 71.5 52.5 64Z" />

        <path className="m-ala m-ala-i" d="M23 62C10 72 9 95 23 107C30 97 33 79 23 62Z" />
        <path className="m-ala m-ala-d" d="M97 62C110 72 111 95 97 107C90 97 87 79 97 62Z" />

        {gorro && (
          <g className="m-gorro">
            <path d="M47 20v-6h28v6q-14 6-28 0Z" />
            <path d="M34 13 61 3l27 10-27 10Z" />
            <path className="m-borla" d="M61 13l22 3v11" fill="none" />
            <circle className="m-borla-punta" cx="83" cy="28.5" r="2.6" />
          </g>
        )}
      </g>
    </svg>
  );
}

/**
 * Escribe `texto` letra por letra (como si Koda hablara). Devuelve lo escrito hasta ahora
 * y si sigue escribiendo. Sin animaciones, muestra el texto completo de inmediato.
 */
export function useEscritura(texto, msPorLetra = 22) {
  const [n, setN] = useState(0);
  useEffect(() => {
    if (!texto) { setN(0); return undefined; }
    if (sinMovimiento()) { setN(texto.length); return undefined; }
    setN(0);
    let i = 0;
    const id = setInterval(() => {
      // Avanza por palabras cortas para que se lea natural y no tarde demasiado en textos largos.
      i = Math.min(texto.length, i + (texto.length > 400 ? 4 : 1));
      setN(i);
      if (i >= texto.length) clearInterval(id);
    }, msPorLetra);
    return () => clearInterval(id);
  }, [texto, msPorLetra]);
  return { escrito: texto ? texto.slice(0, n) : '', escribiendo: Boolean(texto) && n < texto.length };
}

/** Pila de libros sobre la que trepa y se para Koda. */
function Libros() {
  return (
    <svg className="escena-libros" viewBox="0 0 260 200" aria-hidden="true" focusable="false">
      <ellipse cx="140" cy="196" rx="122" ry="5" fill="rgba(var(--sombra-rgb), 0.14)" />
      <g>
        <rect x="40" y="158" width="200" height="38" rx="6" fill="var(--d-mar)" />
        <rect x="40" y="166" width="200" height="6" fill="var(--d-crema)" opacity="0.25" />
        <path d="M232 160v34" stroke="var(--d-crema)" strokeWidth="3" opacity="0.5" />
        <rect x="70" y="176" width="70" height="8" rx="4" fill="var(--d-sol)" />
      </g>
      <g>
        <rect x="54" y="122" width="176" height="36" rx="6" fill="var(--d-coral)" />
        <path d="M54 131h176" stroke="var(--d-coral-oscuro)" strokeWidth="3" />
        <path d="M62 124v32" stroke="var(--d-crema)" strokeWidth="3" opacity="0.55" />
        <rect x="150" y="137" width="58" height="7" rx="3.5" fill="var(--d-crema)" opacity="0.8" />
      </g>
      <g>
        <rect x="34" y="90" width="186" height="32" rx="6" fill="var(--d-hoja)" />
        <path d="M34 112h186" stroke="var(--d-crema)" strokeWidth="2.5" opacity="0.35" />
        <rect x="50" y="99" width="46" height="7" rx="3.5" fill="var(--d-crema)" opacity="0.85" />
      </g>
      <g>
        <rect x="62" y="62" width="150" height="28" rx="6" fill="var(--d-baya)" />
        <path d="M204 64v24" stroke="var(--d-crema)" strokeWidth="3" opacity="0.5" />
        <rect x="80" y="72" width="74" height="7" rx="3.5" fill="var(--d-sol)" />
      </g>
    </svg>
  );
}

/**
 * Escena de la página de inicio: Koda trepa por la pila de libros, salta arriba, saluda y va dando
 * consejos en un globo. Al tocarlo salta y pasa al siguiente. Los textos son fijos: no gasta la API.
 */
export function EscenaBuho({ frases, trepar = true, className = '' }) {
  const quieto = sinMovimiento();
  const [fase, setFase] = useState(trepar && !quieto ? 'trepando' : 'listo');
  const [i, setI] = useState(0);
  const [salto, setSalto] = useState(false);
  const { escrito, escribiendo } = useEscritura(fase === 'listo' ? frases[i] : '');

  useEffect(() => {
    if (fase === 'listo') return undefined;
    const t = setTimeout(() => setFase(fase === 'trepando' ? 'saltando' : 'listo'), fase === 'trepando' ? 2600 : 720);
    return () => clearTimeout(t);
  }, [fase]);

  const siguiente = () => {
    if (fase !== 'listo' || salto) return;
    if (quieto) { setI((x) => (x + 1) % frases.length); return; }
    setSalto(true);
    setTimeout(() => { setSalto(false); setI((x) => (x + 1) % frases.length); }, 720);
  };

  // Cada consejo queda a la vista unos segundos y pasa al siguiente.
  useEffect(() => {
    if (fase !== 'listo' || escribiendo || quieto) return undefined;
    const t = setTimeout(siguiente, 7000);
    return () => clearTimeout(t);
  });

  const estado = fase === 'trepando' ? 'trepando'
    : fase === 'saltando' || salto ? 'saltando'
    : escribiendo ? `hablando${i === 0 ? ' saludando' : ''}` : 'quieto';

  return (
    <div className={`escena-buho ${className}`}>
      <Libros />
      <button type="button" className={`buho-trepador fase-${fase}`} onClick={siguiente}
              aria-label="Koda: siguiente consejo">
        <Buhito estado={estado} gorro mirar />
      </button>
      <p className={`globo ${fase === 'listo' ? 'visible' : ''}`} aria-live="polite">
        {escrito}{escribiendo && <span className="cursor" aria-hidden="true" />}
      </p>
    </div>
  );
}
