import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { API_URL } from '../api/cliente';
import { Cargando } from '../componentes/Comunes';
import { IconoCheck, IconoCerrar, IconoImprimir, Logo } from '../componentes/Iconos';
import { duracion } from '../utilidades';

const FORMATO_CODIGO = /^OA-[A-Z0-9]{4}-[A-Z0-9]{4}$/;

function fechaLarga(valor) {
  return new Date(valor).toLocaleDateString('es-PE', { day: 'numeric', month: 'long', year: 'numeric' });
}

/**
 * Página pública (no requiere iniciar sesión). Con un código muestra el certificado
 * tal como se imprime y si es válido o fue revocado; sin código, ofrece un buscador.
 * La consulta se hace sin token para que funcione igual para cualquier persona.
 */
export default function Verificar() {
  const { codigo } = useParams();
  const navegar = useNavigate();
  const [entrada, setEntrada] = useState('');
  const [estado, setEstado] = useState({ cargando: Boolean(codigo), datos: null, error: null });

  useEffect(() => {
    if (!codigo) return undefined;
    let vigente = true;
    setEstado({ cargando: true, datos: null, error: null });
    fetch(`${API_URL}/api/certificados/verificar/${encodeURIComponent(codigo)}`)
      .then(async (r) => {
        if (!vigente) return;
        if (r.ok) setEstado({ cargando: false, datos: await r.json(), error: null });
        else setEstado({ cargando: false, datos: null, error: 'No existe un certificado con ese código.' });
      })
      .catch(() => vigente && setEstado({ cargando: false, datos: null, error: 'No se pudo conectar con el servidor.' }));
    return () => { vigente = false; };
  }, [codigo]);

  const buscar = (e) => {
    e.preventDefault();
    const limpio = entrada.trim().toUpperCase();
    if (FORMATO_CODIGO.test(limpio)) navegar(`/verificar/${limpio}`);
    else setEstado({ cargando: false, datos: null, error: 'El código tiene la forma OA-XXXX-XXXX.' });
  };

  const c = estado.datos;
  return (
    <div className="verificar">
      <header className="verificar-barra no-imprimir">
        <Link to="/" className="marca" style={{ padding: 0 }}>
          <Logo className="marca-logo" />
          <span className="marca-nombre">Open<span>Aula</span></span>
        </Link>
        <form className="acciones" onSubmit={buscar}>
          <input type="text" placeholder="Código, por ejemplo OA-7KQ2-M9XT" value={entrada} aria-label="Código del certificado"
                 onChange={(e) => setEntrada(e.target.value)} style={{ width: 280 }} maxLength={20} />
          <button type="submit" className="boton">Verificar</button>
        </form>
      </header>

      <main className="verificar-cuerpo">
        {!codigo && !estado.error && (
          <div className="tarjeta tarjeta-cuerpo verificar-ayuda">
            <h1>Verificar un certificado</h1>
            <p>Escribe el código impreso en el certificado para comprobar que es auténtico y sigue vigente.</p>
          </div>
        )}
        {estado.cargando && <Cargando texto="Buscando el certificado…" />}
        {estado.error && <div className="estado-verificacion invalido"><IconoCerrar />{estado.error}</div>}

        {c && (
          <>
            <div className={`estado-verificacion no-imprimir ${c.valido ? 'valido' : 'invalido'}`}>
              {c.valido ? <IconoCheck /> : <IconoCerrar />}
              {c.valido
                ? `Certificado válido, emitido por OpenAula el ${fechaLarga(c.emitidoEn)}.`
                : 'Este certificado fue revocado y ya no es válido.'}
              {c.valido && (
                <button type="button" className="boton boton-secundario boton-pequeno" style={{ marginLeft: 'auto' }}
                        onClick={() => window.print()}><IconoImprimir />Imprimir o guardar PDF</button>
              )}
            </div>

            {/* Documento oficial: mismos colores para todos, sin importar el diseño que use quien lo mira. */}
            <article data-tema="bosque" className={`certificado ${c.valido ? '' : 'revocado'}`} aria-label="Certificado">
              <div className="certificado-marco">
                <svg className="certificado-adorno" viewBox="0 0 220 460" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
                  <rect width="220" height="460" fill="var(--primario)" /><circle cx="110" cy="250" r="78" fill="var(--sol)" />
                  <path d="M0 0h220a220 220 0 0 1-220 170z" fill="var(--primario-claro)" />
                  <path d="M110 262c-28-22-60-28-98-24v112c38-4 70 2 98 24 28-22 60-28 98-24V238c-38-4-70 2-98 24z" fill="var(--d-crema)" />
                  <path d="M110 262v112" stroke="var(--primario)" strokeWidth="6" />
                  <g stroke="var(--d-linea)" strokeWidth="7" strokeLinecap="round"><path d="M32 266c20 0 38 4 56 14M32 292c20 0 38 4 56 14M32 318c20 0 38 4 56 14M188 266c-20 0-38 4-56 14M188 292c-20 0-38 4-56 14M188 318c-20 0-38 4-56 14" fill="none" /></g>
                </svg>
                <div className="certificado-cuerpo">
                  <div className="certificado-cabecera"><Logo className="certificado-logo" />OpenAula</div>
                  <p className="certificado-texto">Certificado de finalización otorgado a</p>
                  <div className="certificado-nombre">{c.estudiante}</div>
                  <p className="certificado-texto">por completar el curso</p>
                  <div className="certificado-curso">{c.curso}</div>
                </div>
                <div className="cajetin">
                  <div><span>Instructor</span><strong>{c.instructor}</strong></div>
                  <div><span>Duración</span><strong>{c.duracionMin ? duracion(c.duracionMin) : '—'}</strong></div>
                  <div><span>Emitido</span><strong>{fechaLarga(c.emitidoEn)}</strong></div>
                  <div><span>Código {c.codigo}</span><strong>{window.location.host}/verificar</strong></div>
                </div>
                {!c.valido && <div className="certificado-sello">Revocado</div>}
              </div>
            </article>
          </>
        )}
      </main>
    </div>
  );
}
