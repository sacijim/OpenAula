import { createContext, useCallback, useContext, useState } from 'react';

const AvisosContext = createContext(null);

/** Mensajes emergentes ("Curso guardado", "No tienes permiso", etc.). */
export function AvisosProvider({ children }) {
  const [avisos, setAvisos] = useState([]);

  const avisar = useCallback((texto, tipo = 'exito') => {
    const id = Date.now() + Math.random();
    setAvisos((lista) => [...lista, { id, texto, tipo }]);
    setTimeout(() => setAvisos((lista) => lista.filter((a) => a.id !== id)), 4000);
  }, []);

  return (
    <AvisosContext.Provider value={avisar}>
      {children}
      <div className="avisos" role="status">
        {avisos.map((a) => (
          <div key={a.id} className={`aviso ${a.tipo}`}>{a.texto}</div>
        ))}
      </div>
    </AvisosContext.Provider>
  );
}

export function useAvisos() {
  return useContext(AvisosContext);
}
