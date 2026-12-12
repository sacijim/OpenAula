import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
// Fuentes de licencia abierta (OFL) incluidas en el propio sitio: no se pide nada a terceros.
import '@fontsource-variable/bricolage-grotesque';
import '@fontsource-variable/figtree';
import './estilos.css';
import { aplicarTema, leerTema } from './tema';

// Antes de dibujar, para que no se vea un cambio de color al abrir.
aplicarTema(leerTema());

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
