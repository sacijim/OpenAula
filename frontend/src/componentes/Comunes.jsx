import { Children, cloneElement, isValidElement, useCallback, useEffect, useId, useRef, useState } from 'react';
import { api, mensajeError } from '../api/cliente';
import { IconoCerrar } from './Iconos';
import Buhito from './Mascota';

/** Ventana emergente reutilizable. */
export function Modal({ titulo, onCerrar, children, pie, ancho = false }) {
  const dialogo = useRef(null);
  // El foco entra a la ventana al abrirla y vuelve a donde estaba al cerrarla.
  useEffect(() => {
    const anterior = document.activeElement;
    if (!dialogo.current.contains(document.activeElement)) dialogo.current.focus();
    return () => { if (anterior?.isConnected) anterior.focus(); };
  }, []);

  useEffect(() => {
    const tecla = (e) => e.key === 'Escape' && onCerrar();
    window.addEventListener('keydown', tecla);
    return () => window.removeEventListener('keydown', tecla);
  }, [onCerrar]);

  return (
    <div className="fondo-modal" onMouseDown={(e) => e.target === e.currentTarget && onCerrar()}>
      <div className={`modal ${ancho ? 'ancho' : ''}`} role="dialog" aria-modal="true" aria-label={titulo} ref={dialogo} tabIndex={-1}>
        <div className="modal-cabecera">
          <h2>{titulo}</h2>
          <button type="button" className="icono-boton" onClick={onCerrar} aria-label="Cerrar"><IconoCerrar /></button>
        </div>
        <div className="modal-cuerpo">{children}</div>
        {pie && <div className="modal-pie">{pie}</div>}
      </div>
    </div>
  );
}

/** Pide confirmación antes de una acción irreversible (eliminar, anular...). */
export function Confirmar({ titulo, mensaje, textoBoton = 'Eliminar', onConfirmar, onCerrar }) {
  const [enviando, setEnviando] = useState(false);
  const confirmar = async () => {
    setEnviando(true);
    try { await onConfirmar(); onCerrar(); } finally { setEnviando(false); }
  };
  return (
    <Modal titulo={titulo} onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="button" className="boton boton-peligro" onClick={confirmar} disabled={enviando}>{textoBoton}</button>
    </>}>
      <p>{mensaje}</p>
    </Modal>
  );
}

export function Insignia({ valor, texto }) {
  return <span className={`insignia ${String(valor || '').toLowerCase()}`}>{texto ?? valor}</span>;
}

export function Cargando({ texto = 'Cargando…' }) {
  return <div className="cargando">{texto}</div>;
}

export function Vacio({ texto, children }) {
  return (
    <div className="vacio">
      <Buhito estado="pensando" className="vacio-buho" />
      <div>{texto}</div>
      {children}
    </div>
  );
}

export function BarraProgreso({ valor }) {
  return (
    <div className="barra-progreso" role="progressbar" aria-valuenow={valor} aria-valuemin={0} aria-valuemax={100}>
      <div style={{ width: `${Math.min(100, Math.max(0, valor))}%` }} />
    </div>
  );
}

export function Campo({ etiqueta, ayuda, error, children }) {
  // La etiqueta se asocia al control (htmlFor/id) para lectores de pantalla y para hacer clic en ella.
  const idGenerado = useId();
  const unico = Children.count(children) === 1 && isValidElement(children)
    && ['input', 'select', 'textarea'].includes(children.type);
  const id = unico ? (children.props.id ?? idGenerado) : undefined;
  return (
    <div className="campo">
      {etiqueta && <label htmlFor={id}>{etiqueta}</label>}
      {unico ? cloneElement(children, { id }) : children}
      {ayuda && <span className="ayuda">{ayuda}</span>}
      {error && <span className="error">{error}</span>}
    </div>
  );
}

/**
 * Hook que consulta la API y devuelve { datos, cargando, error, recargar }.
 * Evita repetir el mismo código de carga en cada pantalla.
 */
export function useConsulta(ruta, params) {
  const [estado, setEstado] = useState({ datos: null, cargando: true, error: null });
  const clave = JSON.stringify(params ?? {});
  // Si se busca rápido, una respuesta atrasada no debe reemplazar a la más reciente.
  const ultima = useRef(0);

  const recargar = useCallback(async () => {
    if (!ruta) return;
    const turno = ++ultima.current;
    setEstado((e) => ({ ...e, cargando: true }));
    try {
      const { data } = await api.get(ruta, { params: JSON.parse(clave) });
      if (turno === ultima.current) setEstado({ datos: data, cargando: false, error: null });
    } catch (err) {
      if (turno === ultima.current) setEstado({ datos: null, cargando: false, error: mensajeError(err) });
    }
  }, [ruta, clave]);

  useEffect(() => { recargar(); }, [recargar]);
  return { ...estado, recargar };
}
