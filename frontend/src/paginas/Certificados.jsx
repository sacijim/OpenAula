import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { Campo, Cargando, Insignia, Modal, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoMas } from '../componentes/Iconos';
import { fecha } from '../utilidades';

/** Gestión de certificados (permiso CERTIFICADOS_GESTIONAR): consultar, emitir, revocar y restaurar. */
export default function Certificados() {
  const avisar = useAvisos();
  const [filtro, setFiltro] = useState({ cursoId: '', texto: '' });
  const cursos = useConsulta('/cursos');
  const { datos, cargando, error, recargar } = useConsulta('/certificados', {
    cursoId: filtro.cursoId || undefined, texto: filtro.texto.trim() || undefined,
  });
  const [nuevo, setNuevo] = useState(null);
  const [revocar, setRevocar] = useState(null);

  const emitir = async (e) => {
    e.preventDefault();
    try {
      await api.post('/certificados', { cursoId: Number(nuevo.cursoId), email: nuevo.email });
      avisar('Certificado emitido');
      setNuevo(null);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const confirmarRevocacion = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/certificados/${revocar.id}/revocar`, { motivo: revocar.motivo });
      avisar('Certificado revocado');
      setRevocar(null);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const restaurar = async (c) => {
    try {
      await api.post(`/certificados/${c.id}/restaurar`);
      avisar('Certificado restaurado');
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Certificados</h1>
          <p>Se emiten solos al completar un curso; aquí puedes emitirlos manualmente o revocarlos.</p>
        </div>
        <button type="button" className="boton" onClick={() => setNuevo({ cursoId: '', email: '' })}><IconoMas />Emitir certificado</button>
      </div>
      <div className="filtros">
        <input type="search" placeholder="Buscar por estudiante, correo o código" value={filtro.texto}
               onChange={(e) => setFiltro({ ...filtro, texto: e.target.value })} aria-label="Buscar" />
        <select value={filtro.cursoId} onChange={(e) => setFiltro({ ...filtro, cursoId: e.target.value })} aria-label="Curso">
          <option value="">Todos los cursos</option>
          {cursos.datos?.map((c) => <option key={c.id} value={c.id}>{c.titulo}</option>)}
        </select>
      </div>
      <div className="tarjeta tabla-envoltura">
        {cargando && !datos ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="No hay certificados." /> : (
          <table className="datos">
            <thead><tr><th>Estudiante</th><th>Curso</th><th>Código</th><th>Emitido</th><th>Estado</th><th /></tr></thead>
            <tbody>
              {datos.map((c) => (
                <tr key={c.id}>
                  <td className="celda-principal"><strong>{c.estudiante}</strong><span>{c.email}</span></td>
                  <td>{c.curso}</td>
                  <td className="sin-salto"><Link to={`/verificar/${c.codigo}`} target="_blank" rel="noopener">{c.codigo}</Link></td>
                  <td>{fecha(c.emitidoEn)}<div className="pequeno tenue">{c.manual ? 'Manual' : 'Automático'}</div></td>
                  <td>
                    {c.revocado
                      ? <><Insignia valor="anulada" texto="Revocado" /><div className="pequeno tenue">{c.motivo}</div></>
                      : <Insignia valor="activa" texto="Vigente" />}
                  </td>
                  <td>
                    {c.revocado
                      ? <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => restaurar(c)}>Restaurar</button>
                      : <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRevocar({ ...c, motivo: '' })}>Revocar</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {nuevo && (
        <Modal titulo="Emitir certificado" onCerrar={() => setNuevo(null)} pie={<>
          <button type="button" className="boton boton-secundario" onClick={() => setNuevo(null)}>Cancelar</button>
          <button type="submit" form="form-certificado" className="boton">Emitir</button>
        </>}>
          <form id="form-certificado" onSubmit={emitir}>
            <p className="tenue pequeno" style={{ marginTop: 0 }}>
              Úsalo para casos especiales (por ejemplo, una convalidación). La persona debe estar matriculada en el curso.
            </p>
            <Campo etiqueta="Curso *">
              <select required value={nuevo.cursoId} onChange={(e) => setNuevo({ ...nuevo, cursoId: e.target.value })}>
                <option value="">Selecciona…</option>
                {cursos.datos?.map((c) => <option key={c.id} value={c.id}>{c.titulo}</option>)}
              </select>
            </Campo>
            <Campo etiqueta="Correo del estudiante *">
              <input type="email" required maxLength={150} value={nuevo.email} onChange={(e) => setNuevo({ ...nuevo, email: e.target.value })} />
            </Campo>
          </form>
        </Modal>
      )}
      {revocar && (
        <Modal titulo="Revocar certificado" onCerrar={() => setRevocar(null)} pie={<>
          <button type="button" className="boton boton-secundario" onClick={() => setRevocar(null)}>Cancelar</button>
          <button type="submit" form="form-revocar" className="boton boton-peligro">Revocar</button>
        </>}>
          <form id="form-revocar" onSubmit={confirmarRevocacion}>
            <p style={{ marginTop: 0 }}>
              El certificado <b>{revocar.codigo}</b> de {revocar.estudiante} dejará de ser válido al verificarlo.
            </p>
            <Campo etiqueta="Motivo *">
              <input type="text" required maxLength={255} value={revocar.motivo} onChange={(e) => setRevocar({ ...revocar, motivo: e.target.value })} />
            </Campo>
          </form>
        </Modal>
      )}
    </>
  );
}
