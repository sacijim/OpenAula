import { useState } from 'react';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { BarraProgreso, Campo, Cargando, Confirmar, Insignia, Modal, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoMas } from '../componentes/Iconos';
import { fecha } from '../utilidades';

const ESTADOS = { ACTIVA: 'Activa', COMPLETADA: 'Completada', ANULADA: 'Anulada' };

export default function Matriculas() {
  const avisar = useAvisos();
  const [cursoId, setCursoId] = useState('');
  const cursos = useConsulta('/cursos');
  const { datos, cargando, error, recargar } = useConsulta('/matriculas', { cursoId: cursoId || undefined });
  const [nueva, setNueva] = useState(null);
  const [anular, setAnular] = useState(null);

  const matricular = async (e) => {
    e.preventDefault();
    try {
      await api.post('/matriculas', { cursoId: Number(nueva.cursoId), email: nueva.email });
      avisar('Matrícula registrada');
      setNueva(null);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <div className="encabezado">
        <div><h1>Matrículas</h1><p>Inscripciones de estudiantes en los cursos.</p></div>
        <button type="button" className="boton" onClick={() => setNueva({ cursoId: '', email: '' })}><IconoMas />Matricular estudiante</button>
      </div>
      <div className="filtros">
        <select value={cursoId} onChange={(e) => setCursoId(e.target.value)} aria-label="Curso">
          <option value="">Todos los cursos</option>
          {cursos.datos?.map((c) => <option key={c.id} value={c.id}>{c.titulo}</option>)}
        </select>
      </div>
      <div className="tarjeta">
        {cargando && !datos ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="No hay matrículas." /> : (
          <table className="datos">
            <thead><tr><th>Estudiante</th><th>Curso</th><th>Fecha</th><th>Estado</th><th style={{ width: 170 }}>Avance</th><th /></tr></thead>
            <tbody>
              {datos.map((m) => (
                <tr key={m.id}>
                  <td className="celda-principal"><strong>{m.estudiante}</strong><span>{m.email}</span></td>
                  <td>{m.curso}</td>
                  <td>{fecha(m.fecha)}</td>
                  <td><Insignia valor={m.estado} texto={ESTADOS[m.estado]} /></td>
                  <td><BarraProgreso valor={m.progreso} /><span className="pequeno tenue">{m.progreso} %</span></td>
                  <td>{m.estado !== 'ANULADA' && <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAnular(m)}>Anular</button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {nueva && (
        <Modal titulo="Matricular estudiante" onCerrar={() => setNueva(null)} pie={<>
          <button type="button" className="boton boton-secundario" onClick={() => setNueva(null)}>Cancelar</button>
          <button type="submit" form="form-matricula" className="boton">Matricular</button>
        </>}>
          <form id="form-matricula" onSubmit={matricular}>
            <Campo etiqueta="Curso *">
              <select required value={nueva.cursoId} onChange={(e) => setNueva({ ...nueva, cursoId: e.target.value })}>
                <option value="">Selecciona…</option>
                {cursos.datos?.map((c) => <option key={c.id} value={c.id}>{c.titulo}</option>)}
              </select>
            </Campo>
            <Campo etiqueta="Correo del estudiante *" ayuda="La persona debe haber ingresado antes o estar registrada como estudiante.">
              <input type="email" required value={nueva.email} onChange={(e) => setNueva({ ...nueva, email: e.target.value })} />
            </Campo>
          </form>
        </Modal>
      )}
      {anular && (
        <Confirmar titulo="Anular matrícula" textoBoton="Anular" onCerrar={() => setAnular(null)}
                   mensaje={`${anular.estudiante} perderá el acceso a "${anular.curso}".`}
                   onConfirmar={async () => {
                     try { await api.post(`/matriculas/${anular.id}/anular`); avisar('Matrícula anulada'); recargar(); } catch (err) { avisar(mensajeError(err), 'error'); }
                   }} />
      )}
    </>
  );
}
