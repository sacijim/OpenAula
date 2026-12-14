import { useState } from 'react';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import { fechaHora, precioTexto } from '../utilidades';

const ESTADOS = { PENDIENTE: 'Pendiente', APROBADO: 'Aprobado', RECHAZADO: 'Rechazado' };

/** Compras de cursos con Mercado Pago, para el administrador. */
export default function Pagos() {
  const { datos, cargando, error } = useConsulta('/pagos');
  const [estado, setEstado] = useState('');
  if (cargando) return <Cargando />;
  if (error) return <Vacio texto={error} />;
  const visibles = datos.filter((p) => !estado || p.estado === estado);
  const total = datos.filter((p) => p.estado === 'APROBADO').reduce((t, p) => t + Number(p.monto), 0);

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Pagos</h1>
          <p>Compras de cursos con Mercado Pago. Cada pago se confirma consultándolo directamente a Mercado Pago.</p>
        </div>
        <div className="cifra-pagos"><span className="rotulo">Cobrado</span><strong>{precioTexto(total).replace('Gratis', 'S/ 0.00')}</strong></div>
      </div>
      <div className="filtros">
        <select value={estado} onChange={(e) => setEstado(e.target.value)} aria-label="Estado">
          <option value="">Todos los estados</option>
          {Object.entries(ESTADOS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
        </select>
      </div>
      {visibles.length === 0 ? <div className="tarjeta"><Vacio texto="Todavía no hay pagos." /></div> : (
        <div className="tarjeta">
          <table className="datos">
            <thead><tr><th>Fecha</th><th>Estudiante</th><th>Curso</th><th>Monto</th><th>Estado</th><th>N.º Mercado Pago</th></tr></thead>
            <tbody>
              {visibles.map((p) => (
                <tr key={p.id}>
                  <td>{fechaHora(p.creadoEn)}</td>
                  <td className="celda-principal"><strong>{p.estudiante}</strong><span>{p.email}</span></td>
                  <td>{p.curso}</td>
                  <td>{precioTexto(p.monto)}</td>
                  <td><Insignia valor={p.estado.toLowerCase() === 'aprobado' ? 'aprobado' : p.estado === 'RECHAZADO' ? 'desaprobado' : 'en_revision'} texto={ESTADOS[p.estado]} /></td>
                  <td>{p.pagoExternoId ?? '—'}{p.detalle && <span className="tenue pequeno"> · {p.detalle}</span>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
