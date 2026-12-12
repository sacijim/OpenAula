import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/cliente';
import { fechaHora } from '../utilidades';
import { IconoCampana } from './Iconos';

/** Cada cuánto se revisan avisos nuevos mientras la pestaña está abierta. */
const INTERVALO_MS = 60_000;

/**
 * Campana de la barra superior: muestra cuántos avisos faltan leer y, al abrirla,
 * la lista de los más recientes. Al elegir uno se marca como leído y se navega a su enlace.
 */
export default function Campana() {
  const [bandeja, setBandeja] = useState({ sinLeer: 0, notificaciones: [] });
  const [abierta, setAbierta] = useState(false);
  const caja = useRef(null);
  const navegar = useNavigate();

  const cargar = useCallback(async () => {
    try {
      const { data } = await api.get('/notificaciones');
      setBandeja(data);
    } catch { /* sin conexión: se reintenta en el siguiente ciclo */ }
  }, []);

  useEffect(() => {
    cargar();
    const id = setInterval(() => { if (!document.hidden) cargar(); }, INTERVALO_MS);
    return () => clearInterval(id);
  }, [cargar]);

  // Cerrar al hacer clic fuera o con Escape.
  useEffect(() => {
    if (!abierta) return undefined;
    const fuera = (e) => { if (caja.current && !caja.current.contains(e.target)) setAbierta(false); };
    const tecla = (e) => e.key === 'Escape' && setAbierta(false);
    document.addEventListener('mousedown', fuera);
    document.addEventListener('keydown', tecla);
    return () => { document.removeEventListener('mousedown', fuera); document.removeEventListener('keydown', tecla); };
  }, [abierta]);

  const abrir = (n) => {
    setAbierta(false);
    if (!n.leida) api.put(`/notificaciones/${n.id}/leida`).then(cargar).catch(() => {});
    // Solo rutas internas de la aplicación (empiezan con una sola "/").
    if (n.enlace && /^\/(?!\/)/.test(n.enlace)) navegar(n.enlace);
  };

  const leerTodas = async () => {
    await api.put('/notificaciones/leidas').catch(() => {});
    cargar();
  };

  return (
    <div className="campana" ref={caja}>
      <button type="button" className="icono-boton campana-boton" aria-haspopup="true" aria-expanded={abierta}
              aria-label={`Notificaciones${bandeja.sinLeer ? `: ${bandeja.sinLeer} sin leer` : ''}`}
              onClick={() => { setAbierta(!abierta); if (!abierta) cargar(); }}>
        <IconoCampana />
        {bandeja.sinLeer > 0 && <span className="campana-contador">{bandeja.sinLeer > 99 ? '99+' : bandeja.sinLeer}</span>}
      </button>
      {abierta && (
        <div className="campana-panel" role="menu">
          <div className="campana-cabecera">
            <strong>Notificaciones</strong>
            {bandeja.sinLeer > 0 && <button type="button" className="boton-texto pequeno" onClick={leerTodas}>Marcar todas como leídas</button>}
          </div>
          {bandeja.notificaciones.length === 0
            ? <div className="campana-vacia">No tienes notificaciones.</div>
            : bandeja.notificaciones.map((n) => (
              <button key={n.id} type="button" role="menuitem" className={`campana-item ${n.leida ? '' : 'nueva'}`} onClick={() => abrir(n)}>
                <span className="campana-titulo">{n.titulo}</span>
                <span className="campana-mensaje">{n.mensaje}</span>
                <span className="campana-fecha">{fechaHora(n.fecha)}</span>
              </button>
            ))}
        </div>
      )}
    </div>
  );
}
