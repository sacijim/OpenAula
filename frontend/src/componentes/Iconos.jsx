// Iconos de línea dibujados con SVG. Cada icono es un componente pequeño y reutilizable.
const base = {
  viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2,
  strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true,
};

const crear = (trazos) => (props) => <svg {...base} {...props}>{trazos}</svg>;

export const IconoInicio = crear(<><path d="M3 11l9-7 9 7" /><path d="M5 10v10h14V10" /></>);
export const IconoUsuarios = crear(<><circle cx="9" cy="8" r="3.5" /><path d="M2.5 20a6.5 6.5 0 0 1 13 0" /><path d="M16 4.5a3.5 3.5 0 0 1 0 7" /><path d="M18 14a6 6 0 0 1 3.5 6" /></>);
export const IconoEscudo = crear(<><path d="M12 3l8 3v6c0 4.5-3.4 8.2-8 9-4.6-.8-8-4.5-8-9V6z" /><path d="M9 12l2 2 4-4" /></>);
export const IconoLibro = crear(<><path d="M4 5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2z" /><path d="M4 19V5" /><path d="M9 7h6" /></>);
export const IconoEtiqueta = crear(<><path d="M3 12V4h8l10 10-8 8z" /><circle cx="7.5" cy="8.5" r="1.3" /></>);
export const IconoMatricula = crear(<><rect x="4" y="3" width="16" height="18" rx="2" /><path d="M8 8h8M8 12h8M8 16h5" /></>);
export const IconoCatalogo = crear(<><rect x="3" y="3" width="7" height="7" rx="1.5" /><rect x="14" y="3" width="7" height="7" rx="1.5" /><rect x="3" y="14" width="7" height="7" rx="1.5" /><rect x="14" y="14" width="7" height="7" rx="1.5" /></>);
export const IconoGorro = crear(<><path d="M2 9l10-5 10 5-10 5z" /><path d="M6 11v5c3 2.5 9 2.5 12 0v-5" /></>);
export const IconoSalir = crear(<><path d="M15 4h4v16h-4" /><path d="M10 8l-4 4 4 4" /><path d="M6 12h11" /></>);
export const IconoMas = crear(<><path d="M12 5v14M5 12h14" /></>);
export const IconoLapiz = crear(<><path d="M4 20h4L19 9l-4-4L4 16z" /><path d="M13.5 6.5l4 4" /></>);
export const IconoPapelera = crear(<><path d="M4 7h16" /><path d="M9 7V4h6v3" /><path d="M6 7l1 13h10l1-13" /></>);
export const IconoArriba = crear(<path d="M12 19V5M5 12l7-7 7 7" />);
export const IconoAbajo = crear(<path d="M12 5v14M5 12l7 7 7-7" />);
export const IconoCerrar = crear(<path d="M6 6l12 12M18 6L6 18" />);
export const IconoOjo = crear(<><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z" /><circle cx="12" cy="12" r="3" /></>);
export const IconoEstrella = crear(<path d="M12 3l2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.5 6.5 20.4l1-6.3L3 9.7l6.2-.9z" />);
export const IconoVideo = crear(<><rect x="3" y="5" width="13" height="14" rx="2" /><path d="M16 10l5-3v10l-5-3" /></>);
export const IconoTexto = crear(<><path d="M5 4h14M5 9h14M5 14h10M5 19h7" /></>);
export const IconoDocumento = crear(<><path d="M6 2h8l5 5v15H6z" /><path d="M14 2v5h5" /></>);
export const IconoEnlace = crear(<><path d="M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1" /><path d="M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1" /></>);
export const IconoPractica = crear(<><path d="M8 9l-4 3 4 3" /><path d="M16 9l4 3-4 3" /><path d="M13.5 5l-3 14" /></>);
export const IconoCheck = crear(<path d="M5 12l5 5 9-10" />);
export const IconoExamen = crear(<><rect x="4" y="3" width="16" height="18" rx="2" /><path d="M8 8l1.5 1.5L12 7M8 14l1.5 1.5L12 13M14 8h3M14 14h3" /></>);
export const IconoMegafono = crear(<><path d="M3 10v4h4l8 5V5L7 10z" /><path d="M18 9a4 4 0 0 1 0 6" /></>);
export const IconoGrafico = crear(<><path d="M4 20V10M10 20V4M16 20v-7M22 20H2" /></>);
export const IconoAjustes = crear(<><circle cx="12" cy="12" r="3" /><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M4.9 19.1L7 17M17 7l2.1-2.1" /></>);
export const IconoDescarga = crear(<><path d="M12 4v11M7 10l5 5 5-5" /><path d="M4 20h16" /></>);
export const IconoSubir = crear(<><path d="M12 20V9M7 14l5-5 5 5" /><path d="M4 4h16" /></>);
export const IconoReloj = crear(<><circle cx="12" cy="12" r="9" /><path d="M12 7v5l3 2" /></>);
export const IconoBuscar = crear(<><circle cx="11" cy="11" r="7" /><path d="M20 20l-4-4" /></>);
export const IconoVacio = crear(<><rect x="3" y="7" width="18" height="13" rx="2" /><path d="M3 12h5l2 3h4l2-3h5" /><path d="M8 7V4h8v3" /></>);
export const IconoAtras = crear(<path d="M15 5l-7 7 7 7" />);

export function IconoGoogle(props) {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true" {...props}>
      <path fill="#4285F4" d="M23.5 12.3c0-.8-.1-1.6-.2-2.3H12v4.4h6.5a5.6 5.6 0 0 1-2.4 3.6v3h3.9c2.2-2.1 3.5-5.1 3.5-8.7z" />
      <path fill="#34A853" d="M12 24c3.2 0 6-1.1 8-2.9l-3.9-3c-1.1.7-2.5 1.2-4.1 1.2-3.1 0-5.8-2.1-6.7-5H1.3v3.1A12 12 0 0 0 12 24z" />
      <path fill="#FBBC05" d="M5.3 14.3a7.2 7.2 0 0 1 0-4.6V6.6H1.3a12 12 0 0 0 0 10.8z" />
      <path fill="#EA4335" d="M12 4.8c1.8 0 3.3.6 4.6 1.8l3.4-3.4A12 12 0 0 0 1.3 6.6l4 3.1c.9-2.9 3.6-4.9 6.7-4.9z" />
    </svg>
  );
}

export function IconoMicrosoft(props) {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true" {...props}>
      <path fill="#F25022" d="M1 1h10.5v10.5H1z" />
      <path fill="#7FBA00" d="M12.5 1H23v10.5H12.5z" />
      <path fill="#00A4EF" d="M1 12.5h10.5V23H1z" />
      <path fill="#FFB900" d="M12.5 12.5H23V23H12.5z" />
    </svg>
  );
}

export function Logo(props) {
  return (
    <svg viewBox="0 0 64 64" aria-hidden="true" {...props}>
      <rect width="64" height="64" rx="16" fill="var(--primario)" />
      <path d="M20 30a12 12 0 0 1 24 0z" fill="var(--sol)" />
      <path d="M32 35c-6-5-13-6-21-5v20c8-1 15 0 21 5 6-5 13-6 21-5V30c-8-1-15 0-21 5z" fill="var(--d-crema)" />
      <path d="M32 35v20" stroke="var(--primario)" strokeWidth="3" />
    </svg>
  );
}

export const iconoPorTipo = {
  VIDEO: IconoVideo, LECTURA: IconoTexto, DOCUMENTO: IconoDocumento, ENLACE: IconoEnlace, PRACTICA: IconoPractica,
};

export const IconoCampana = crear(<><path d="M6 16V11a6 6 0 0 1 12 0v5l2 2H4z" /><path d="M10 20a2 2 0 0 0 4 0" /></>);
export const IconoCertificado = crear(<><rect x="3" y="4" width="18" height="12" rx="2" /><path d="M7 8h10M7 12h6" /><circle cx="16" cy="16" r="3" /><path d="M14.5 18.5 14 22l2-1 2 1-.5-3.5" /></>);
export const IconoImagen = crear(<><rect x="3" y="4" width="18" height="16" rx="2" /><circle cx="9" cy="10" r="2" /><path d="M21 17l-5-5-9 8" /></>);
export const IconoMenu = crear(<path d="M4 6h16M4 12h16M4 18h16" />);
export const IconoInstructores = crear(<><circle cx="8" cy="8" r="3" /><circle cx="16.5" cy="9" r="2.5" /><path d="M2.5 19a5.5 5.5 0 0 1 11 0" /><path d="M14 15.5a4.5 4.5 0 0 1 7.5 3.5" /></>);
export const IconoImprimir = crear(<><path d="M7 8V3h10v5" /><rect x="3" y="8" width="18" height="9" rx="2" /><path d="M7 14h10v7H7z" /></>);
