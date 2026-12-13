import { useEffect } from 'react';

/**
 * En el teléfono cada fila de una tabla se muestra como una ficha (ver estilos.css).
 * Aquí se copia el título de cada columna a sus celdas para que la ficha lo pueda mostrar.
 */
export default function useTablasMoviles() {
  useEffect(() => {
    const rotular = () => {
      for (const tabla of document.querySelectorAll('table.datos')) {
        const titulos = [...tabla.querySelectorAll('thead th')].map((th) => th.textContent.trim());
        for (const fila of tabla.querySelectorAll('tbody tr')) {
          [...fila.children].forEach((celda, i) => {
            if (titulos[i] && celda.dataset.titulo !== titulos[i]) celda.dataset.titulo = titulos[i];
          });
        }
      }
    };
    rotular();
    const observador = new MutationObserver(rotular);
    observador.observe(document.body, { childList: true, subtree: true, characterData: true });
    return () => observador.disconnect();
  }, []);
}
