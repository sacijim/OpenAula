import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { Cargando } from '../componentes/Comunes';
import Buhito from '../componentes/Mascota';
import { precioTexto } from '../utilidades';

const TEXTOS = {
  APROBADO: { titulo: '¡Compra confirmada!', texto: 'Ya tienes acceso al curso. Koda te espera en el aula.', estado: 'saludando' },
  PENDIENTE: { titulo: 'Tu pago está en proceso', texto: 'Mercado Pago todavía lo está revisando. Te avisaremos en la campana cuando se confirme.', estado: 'pensando' },
  RECHAZADO: { titulo: 'El pago no se completó', texto: 'No se realizó ningún cobro por este intento. Puedes volver a intentarlo desde la ficha del curso.', estado: 'pensando' },
};

/**
 * Página a la que vuelve el estudiante desde Mercado Pago. No se confía en lo que trae la dirección:
 * se envía solo el número del pago y el servidor lo consulta directamente a Mercado Pago.
 */
export default function PagoResultado() {
  const [parametros] = useSearchParams();
  const numero = parametros.get('payment_id') || parametros.get('collection_id');
  const [pago, setPago] = useState(null);
  const [error, setError] = useState(null);
  const pedido = useRef(false);

  useEffect(() => {
    if (pedido.current) return;
    pedido.current = true;
    if (!numero || !/^\d+$/.test(numero)) {
      setPago({ estado: 'RECHAZADO' });
      return;
    }
    api.post('/pagos/confirmar', { pagoExternoId: numero })
      .then(({ data }) => setPago(data))
      .catch((err) => setError(mensajeError(err)));
  }, [numero]);

  if (!pago && !error) return <Cargando texto="Confirmando tu pago con Mercado Pago…" />;
  const t = error ? { titulo: 'No pudimos confirmar el pago', texto: error, estado: 'pensando' } : TEXTOS[pago.estado];

  return (
    <div className="tarjeta tarjeta-cuerpo pago-resultado">
      <Buhito estado={t.estado} gorro className="pago-buho" />
      <h1>{t.titulo}</h1>
      <p>{t.texto}</p>
      {pago?.curso && <p className="tenue">{pago.curso} · {precioTexto(pago.monto)}{pago.pagoExternoId ? ` · pago n.º ${pago.pagoExternoId}` : ''}</p>}
      <div className="acciones" style={{ justifyContent: 'center' }}>
        {pago?.estado === 'APROBADO'
          ? <Link className="boton" to={`/aula/${pago.cursoId}`}>Ir al curso</Link>
          : pago?.cursoId && <Link className="boton" to={`/catalogo/${pago.cursoId}`}>Volver al curso</Link>}
        <Link className="boton boton-secundario" to="/mis-cursos">Mis cursos</Link>
      </div>
    </div>
  );
}
