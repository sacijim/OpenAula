/*
 * Ilustraciones propias de OpenAula (SVG dibujado a mano, sin imágenes de terceros).
 * Un curso sin portada recibe una escena según el tema de su categoría.
 */

/* Los colores salen del diseño elegido (estilos.css), así el dibujo cambia con él. */
const TINTA = 'var(--d-tinta)';
const CREMA = 'var(--d-crema)';
const CORAL = 'var(--d-coral)';
const SOL = 'var(--d-sol)';
const MAR = 'var(--d-mar)';
const BAYA = 'var(--d-baya)';
const HOJA = 'var(--d-hoja)';

/** Fondo y forma de apoyo: cada categoría recibe siempre la misma de las seis parejas. */
function colorDe(categoriaId) {
  const n = (((Number(categoriaId) || 1) - 1) % 6) + 1;
  return { fondo: `var(--p${n})`, forma: `var(--p${n}-forma)` };
}

function Programacion() {
  return (
    <>
      <rect x="78" y="36" width="164" height="112" rx="11" fill={TINTA} />
      <circle cx="93" cy="50" r="4" fill={CORAL} /><circle cx="106" cy="50" r="4" fill={SOL} /><circle cx="119" cy="50" r="4" fill={HOJA} />
      <g strokeWidth="7" strokeLinecap="round">
        <path d="M96 73h34" stroke={SOL} /><path d="M142 73h52" stroke={CREMA} />
        <path d="M112 91h26" stroke="var(--d-coral-claro)" /><path d="M150 91h62" stroke={CREMA} />
        <path d="M112 109h54" stroke="var(--d-mar-claro)" /><path d="M96 127h22" stroke={SOL} />
      </g>
      <circle cx="238" cy="136" r="27" fill={CREMA} />
      <path d="m231 126-10 10 10 10m14-20 10 10-10 10" fill="none" stroke={TINTA} strokeWidth="5" strokeLinecap="round" strokeLinejoin="round" />
    </>
  );
}

function Datos() {
  const disco = (y, color) => (
    <g key={y}>
      <path d={`M92 ${y}v24c0 10 24 17 54 17s54-7 54-17v-24z`} fill={color} />
      <ellipse cx="146" cy={y} rx="54" ry="16" fill={CREMA} />
      <ellipse cx="146" cy={y} rx="40" ry="10" fill={color} opacity="0.35" />
      <circle cx="184" cy={y + 22} r="4" fill={CREMA} />
    </g>
  );
  return (
    <>
      {disco(117, TINTA)}{disco(83, MAR)}{disco(49, BAYA)}
      <rect x="182" y="88" width="72" height="62" rx="8" fill={CREMA} />
      <path d="M182 96a8 8 0 0 1 8-8h56a8 8 0 0 1 8 8v9h-72z" fill={CORAL} />
      <path d="M182 120h72M182 135h72M206 105v45M230 105v45" stroke={TINTA} strokeWidth="2.5" opacity="0.55" />
    </>
  );
}

function Redes() {
  return (
    <>
      <path d="M160 92 84 52M160 92l78-42M160 92l-72 46M160 92l76 46" stroke={CREMA} strokeWidth="5" strokeDasharray="1 11" strokeLinecap="round" />
      <circle cx="160" cy="92" r="37" fill={SOL} />
      <g fill="none" stroke={TINTA} strokeWidth="4"><circle cx="160" cy="92" r="26" /><ellipse cx="160" cy="92" rx="11" ry="26" /><path d="M134 92h52M139 78h42M139 106h42" /></g>
      <rect x="54" y="32" width="52" height="34" rx="5" fill={TINTA} /><rect x="60" y="38" width="40" height="22" rx="2" fill="var(--d-coral-claro)" /><path d="M70 72h20" stroke={TINTA} strokeWidth="6" strokeLinecap="round" />
      <rect x="226" y="24" width="30" height="50" rx="6" fill={CREMA} /><rect x="231" y="31" width="20" height="32" rx="2" fill={CORAL} />
      <rect x="58" y="126" width="62" height="24" rx="6" fill={CREMA} /><circle cx="70" cy="138" r="4" fill={HOJA} /><circle cx="83" cy="138" r="4" fill={CORAL} /><path d="M96 138h14" stroke={TINTA} strokeWidth="4" strokeLinecap="round" />
      <rect x="216" y="118" width="46" height="38" rx="5" fill={TINTA} /><path d="M225 130h28M225 140h18" stroke={SOL} strokeWidth="4" strokeLinecap="round" />
    </>
  );
}

function Investigacion() {
  return (
    <>
      <rect x="104" y="30" width="96" height="124" rx="8" fill={SOL} transform="rotate(-7 152 92)" />
      <rect x="106" y="28" width="96" height="124" rx="8" fill={CREMA} />
      <g strokeWidth="6" strokeLinecap="round">
        <path d="M120 47h46" stroke={TINTA} /><path d="M120 64h66M120 78h66M120 92h40" stroke="var(--d-linea)" />
      </g>
      <path d="M122 138v-18M138 138v-30M154 138v-12" stroke={CORAL} strokeWidth="9" />
      <path d="m222 134 22 22" stroke={TINTA} strokeWidth="13" strokeLinecap="round" />
      <circle cx="203" cy="113" r="30" fill="var(--d-vidrio)" stroke={TINTA} strokeWidth="8" />
      <path d="M187 108a18 18 0 0 1 14-12" fill="none" stroke="#fff" strokeWidth="5" strokeLinecap="round" />
    </>
  );
}

function Diseno() {
  return (
    <>
      <rect x="82" y="34" width="136" height="112" rx="10" fill={CREMA} />
      <circle cx="122" cy="76" r="24" fill={CORAL} /><path d="m150 124 26-46 26 46z" fill={MAR} />
      <rect x="98" y="110" width="38" height="22" rx="4" fill={SOL} />
      <g transform="rotate(38 232 96)"><rect x="222" y="42" width="22" height="84" fill={BAYA} /><path d="M222 126h22l-11 24z" fill="var(--d-linea-claro)" /><path d="m229 141 4 9 4-9z" fill={TINTA} /><rect x="222" y="32" width="22" height="13" rx="4" fill={CORAL} /></g>
    </>
  );
}

function Libros() {
  return (
    <>
      <rect x="84" y="124" width="152" height="26" rx="5" fill={TINTA} /><path d="M98 137h60" stroke={SOL} strokeWidth="5" strokeLinecap="round" />
      <rect x="98" y="98" width="126" height="26" rx="5" fill={CREMA} /><path d="M112 111h44" stroke={CORAL} strokeWidth="5" strokeLinecap="round" />
      <rect x="90" y="72" width="132" height="26" rx="5" fill={MAR} /><path d="M188 85h20" stroke={CREMA} strokeWidth="5" strokeLinecap="round" />
      <path d="M160 64c-14-12-32-14-48-11V23c18-3 35 0 48 11 13-11 30-14 48-11v30c-16-3-34-1-48 11z" fill={CREMA} stroke={TINTA} strokeWidth="5" strokeLinejoin="round" /><path d="M160 34v30" stroke={TINTA} strokeWidth="5" />
    </>
  );
}

/** El tema se reconoce por el nombre, porque el administrador puede crear categorías nuevas. */
const ESCENAS = [
  [/program|software|codigo|java|desarrollo/, Programacion],
  [/dato|sql/, Datos],
  [/red(es)?\b|internet|nube|seguridad/, Redes],
  [/investig|cienc|metodo|estadist/, Investigacion],
  [/disen|arte|web|grafic/, Diseno],
];

function escenaDe(categoria) {
  const nombre = (categoria ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  return ESCENAS.find(([patron]) => patron.test(nombre))?.[1] ?? Libros;
}

/** Formas grandes del fondo: varían entre cursos para que dos de la misma categoría no sean iguales. */
const FORMAS = [
  <circle key="a" cx="262" cy="30" r="92" />,
  <path key="b" d="M0 180V70a110 110 0 0 1 110 110z M320 0v84a84 84 0 0 1-84-84z" />,
  <path key="c" d="M70 180v-80a90 90 0 0 1 180 0v80z" />,
];

export function PortadaCurso({ curso }) {
  const { fondo, forma } = colorDe(curso.categoriaId);
  const Escena = escenaDe(curso.categoria);
  return (
    <>
      {/* El fondo llena el espacio, sea cual sea su forma; el dibujo siempre se ve entero. */}
      <svg className="portada-dibujo" viewBox="0 0 320 180" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
        <rect width="320" height="180" fill={fondo} />
        <g fill={forma}>{FORMAS[(curso.id ?? 0) % FORMAS.length]}</g>
      </svg>
      <svg className="portada-dibujo" viewBox="0 10 320 160" aria-hidden="true"><Escena /></svg>
    </>
  );
}

/** Escena grande del inicio de sesión: un escritorio de estudio. */
export function EscenaEstudio(props) {
  return (
    <svg viewBox="0 0 640 400" aria-hidden="true" {...props}>
      <path d="M110 340V210a210 210 0 0 1 420 0v130z" fill={SOL} />
      <rect x="20" y="336" width="600" height="18" rx="9" fill={TINTA} />
      {/* Certificado en la pared */}
      <g transform="rotate(5 486 120)">
        <rect x="424" y="70" width="128" height="94" rx="7" fill={CREMA} stroke={TINTA} strokeWidth="6" />
        <path d="M444 94h62M444 111h88M444 128h42" stroke="var(--d-linea)" strokeWidth="7" strokeLinecap="round" />
        <path d="m514 138-8 34 14-8 14 8-8-34z" fill={BAYA} /><circle cx="520" cy="134" r="16" fill={CORAL} />
      </g>
      {/* Computadora con una lección */}
      <rect x="190" y="142" width="262" height="172" rx="14" fill={TINTA} />
      <rect x="203" y="155" width="236" height="146" rx="5" fill={CREMA} />
      <rect x="215" y="167" width="136" height="84" rx="6" fill={MAR} /><circle cx="283" cy="209" r="23" fill={CREMA} /><path d="m276 197 20 12-20 12z" fill={CORAL} />
      <g strokeWidth="7" strokeLinecap="round">
        <path d="M382 174h44M382 196h36M382 218h44M382 240h28" stroke="var(--d-linea)" /><path d="M218 283h206" stroke="var(--d-linea-claro)" /><path d="M218 283h124" stroke={CORAL} /><path d="M218 266h70" stroke={TINTA} />
      </g>
      <g fill={HOJA}><circle cx="367" cy="174" r="6" /><circle cx="367" cy="196" r="6" /><circle cx="367" cy="218" r="6" /></g><circle cx="367" cy="240" r="6" fill="var(--d-linea)" />
      <path d="M160 314h322l-14 24H174z" fill={BAYA} /><rect x="286" y="314" width="70" height="8" rx="4" fill={TINTA} />
      {/* Libros */}
      <rect x="40" y="310" width="122" height="26" rx="5" fill={CORAL} /><path d="M54 323h44" stroke={CREMA} strokeWidth="6" strokeLinecap="round" />
      <rect x="52" y="284" width="100" height="26" rx="5" fill={CREMA} /><path d="M66 297h34" stroke={MAR} strokeWidth="6" strokeLinecap="round" />
      <rect x="44" y="258" width="108" height="26" rx="5" fill={MAR} /><path d="M112 271h26" stroke={SOL} strokeWidth="6" strokeLinecap="round" />
      <path d="M98 250c-12-10-26-12-40-9v-27c15-3 29 0 40 9 11-9 25-12 40-9v27c-14-3-28-1-40 9z" fill={CREMA} stroke={TINTA} strokeWidth="5" strokeLinejoin="round" /><path d="M98 223v27" stroke={TINTA} strokeWidth="5" />
      {/* Planta */}
      <g fill={HOJA}><path d="M546 290c-34-8-48-34-44-62 28 4 46 26 44 62z" /><path d="M546 290c-6-40 10-66 40-76 8 32-6 62-40 76z" fill="var(--d-hoja-claro)" /><path d="M546 292c14-22 34-28 54-22-8 20-28 30-54 22z" /></g>
      <path d="M514 288h66l-9 48h-48z" fill={CORAL} /><rect x="508" y="282" width="78" height="14" rx="5" fill="var(--d-coral-oscuro)" />
    </svg>
  );
}
