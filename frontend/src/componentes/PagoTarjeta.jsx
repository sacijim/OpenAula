import { useState } from 'react';
import { api, mensajeError } from '../api/cliente';
import { Campo, Modal } from './Comunes';
import { precioTexto } from '../utilidades';

/*
 * Pasarela de tarjeta SIMULADA (modo de prueba). Solo acepta las tarjetas de prueba de abajo: cualquier otro
 * número se rechaza aquí mismo y ni siquiera se envía. El servidor vuelve a comprobarlo, nunca guarda el número
 * completo ni el código de seguridad, y no se cobra dinero.
 */
export const TARJETAS_PRUEBA = [
  { numero: '4111 1111 1111 1111', marca: 'Visa', resultado: 'Pago aprobado' },
  { numero: '5555 5555 5555 4444', marca: 'Mastercard', resultado: 'Pago aprobado' },
  { numero: '4000 0000 0000 0002', marca: 'Visa', resultado: 'Tarjeta rechazada' },
  { numero: '4000 0000 0000 9995', marca: 'Visa', resultado: 'Fondos insuficientes' },
];
const PERMITIDOS = new Set(TARJETAS_PRUEBA.map((t) => t.numero.replace(/ /g, '')));
const MOTIVOS = { tarjeta_rechazada: 'El banco rechazó la tarjeta.', fondos_insuficientes: 'La tarjeta no tiene fondos suficientes.' };

const agrupar = (v) => v.replace(/\D/g, '').slice(0, 16).replace(/(\d{4})(?=\d)/g, '$1 ');
const vencimiento = (v) => { const d = v.replace(/\D/g, '').slice(0, 4); return d.length > 2 ? `${d.slice(0, 2)}/${d.slice(2)}` : d; };

export function PagoTarjeta({ curso, onCerrar, onAprobado }) {
  const [datos, setDatos] = useState({ numero: '', titular: '', vencimiento: '', cvv: '' });
  const [errores, setErrores] = useState({});
  const [enviando, setEnviando] = useState(false);
  const [rechazo, setRechazo] = useState(null);
  const cambiar = (campo, valor) => { setDatos((d) => ({ ...d, [campo]: valor })); setErrores((e) => ({ ...e, [campo]: null })); };

  const pagar = async (e) => {
    e.preventDefault();
    const e2 = {};
    if (!PERMITIDOS.has(datos.numero.replace(/ /g, ''))) e2.numero = 'Modo de prueba: usa una de las tarjetas de prueba de la lista.';
    if (!datos.titular.trim()) e2.titular = 'Escribe el nombre del titular.';
    if (!/^(0[1-9]|1[0-2])\/\d{2}$/.test(datos.vencimiento)) e2.vencimiento = 'Usa el formato MM/AA.';
    if (!/^\d{3,4}$/.test(datos.cvv)) e2.cvv = '3 o 4 dígitos.';
    setErrores(e2);
    if (Object.keys(e2).length) return;
    setEnviando(true);
    setRechazo(null);
    try {
      const { data } = await api.post(`/cursos/${curso.id}/pago/simulado`, { ...datos, titular: datos.titular.trim() });
      if (data.estado === 'APROBADO') onAprobado(data);
      else setRechazo(MOTIVOS[data.detalle?.split(' ')[1]] ?? 'El pago no se aprobó.');
    } catch (err) {
      setRechazo(mensajeError(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <Modal titulo={`Pagar ${precioTexto(curso.precio)} con tarjeta`} onCerrar={onCerrar}
           pie={<>
             <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
             <button type="submit" form="pago-tarjeta" className="boton" disabled={enviando}>{enviando ? 'Procesando…' : `Pagar ${precioTexto(curso.precio)}`}</button>
           </>}>
      <p className="aviso-prueba"><strong>Modo de prueba:</strong> es una simulación, no se cobra dinero. Solo se aceptan estas tarjetas de prueba (cualquier titular, una fecha futura y cualquier código de 3 dígitos):</p>
      <ul className="tarjetas-prueba">
        {TARJETAS_PRUEBA.map((t) => (
          <li key={t.numero}>
            <button type="button" className="boton-texto" onClick={() => cambiar('numero', t.numero)} title="Usar esta tarjeta">
              <code>{t.numero}</code>
            </button>
            <span>{t.marca} · {t.resultado}</span>
          </li>
        ))}
      </ul>
      {/* autoComplete="off": el navegador no debe ofrecer tarjetas reales guardadas en este formulario de prueba. */}
      <form id="pago-tarjeta" onSubmit={pagar} autoComplete="off" noValidate>
        <Campo etiqueta="Número de tarjeta de prueba" error={errores.numero}>
          <input type="text" inputMode="numeric" autoComplete="off" value={datos.numero} placeholder="4111 1111 1111 1111"
                 onChange={(e) => cambiar('numero', agrupar(e.target.value))} />
        </Campo>
        <Campo etiqueta="Titular" error={errores.titular}>
          <input type="text" autoComplete="off" maxLength={100} value={datos.titular} onChange={(e) => cambiar('titular', e.target.value)} />
        </Campo>
        <div className="rejilla rejilla-2">
          <Campo etiqueta="Vencimiento (MM/AA)" error={errores.vencimiento}>
            <input type="text" inputMode="numeric" autoComplete="off" value={datos.vencimiento} placeholder="12/28"
                   onChange={(e) => cambiar('vencimiento', vencimiento(e.target.value))} />
          </Campo>
          <Campo etiqueta="Código de seguridad" error={errores.cvv}>
            <input type="text" inputMode="numeric" autoComplete="off" maxLength={4} value={datos.cvv}
                   onChange={(e) => cambiar('cvv', e.target.value.replace(/\D/g, ''))} />
          </Campo>
        </div>
      </form>
      {rechazo && <p className="texto-peligro" role="alert">{rechazo} No se realizó ningún cobro.</p>}
    </Modal>
  );
}
