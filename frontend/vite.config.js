import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

/**
 * Agrega la Política de Seguridad de Contenido (CSP) solo a la versión de producción.
 * La CSP indica al navegador que ejecute únicamente scripts de este mismo sitio y que
 * solo se conecte con la API de OpenAula: así se bloquean scripts inyectados (XSS).
 * En desarrollo no se agrega porque Vite inserta scripts propios para recargar la página.
 */
function politicaSeguridad(apiUrl) {
  const csp = [
    "default-src 'self'",
    "script-src 'self'",
    "style-src 'self'",
    `connect-src 'self' ${apiUrl}`,
    "img-src 'self' https: data:",
    // Los videos MP4 subidos se reproducen desde la memoria del navegador (blob:).
    "media-src 'self' blob:",
    'frame-src https://www.youtube-nocookie.com https://player.vimeo.com',
    "object-src 'none'",
    "base-uri 'self'",
  ].join('; ');
  return {
    name: 'politica-seguridad',
    apply: 'build',
    transformIndexHtml: () => [
      { tag: 'meta', attrs: { 'http-equiv': 'Content-Security-Policy', content: csp }, injectTo: 'head-prepend' },
    ],
  };
}

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'VITE_');
  return {
    plugins: [react(), politicaSeguridad(env.VITE_API_URL || 'http://localhost:8080')],
    server: { port: 5173 },
    build: { outDir: 'dist', sourcemap: false },
  };
});
