import { useState } from 'react';
import { api, mensajeError } from '../../api/cliente';
import { useAvisos } from '../../contexto/AvisosContext';
import { Campo, Cargando, Confirmar, Modal, Vacio, useConsulta } from '../../componentes/Comunes';
import {
  IconoAbajo, IconoArriba, IconoDocumento, IconoLapiz, IconoMas, IconoPapelera, iconoPorTipo,
} from '../../componentes/Iconos';
import { TIPOS_LECCION, duracion } from '../../utilidades';
import Materiales from './Materiales';
import { EditorFormato } from '../../componentes/Formato';

function FormSeccion({ seccion, cursoId, onCerrar, onGuardado }) {
  const avisar = useAvisos();
  const [titulo, setTitulo] = useState(seccion?.titulo ?? '');
  const guardar = async (e) => {
    e.preventDefault();
    try {
      if (seccion) await api.put(`/secciones/${seccion.id}`, { titulo });
      else await api.post(`/cursos/${cursoId}/secciones`, { titulo });
      avisar(seccion ? 'Sección actualizada' : 'Sección creada');
      onGuardado();
      onCerrar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };
  return (
    <Modal titulo={seccion ? 'Editar sección' : 'Nueva sección'} onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="submit" form="form-seccion" className="boton">Guardar</button>
    </>}>
      <form id="form-seccion" onSubmit={guardar}>
        <Campo etiqueta="Título de la sección *">
          <input type="text" required maxLength={150} value={titulo} onChange={(e) => setTitulo(e.target.value)} autoFocus />
        </Campo>
      </form>
    </Modal>
  );
}

function FormLeccion({ leccion, seccionId, onCerrar, onGuardado }) {
  const avisar = useAvisos();
  const [datos, setDatos] = useState({
    titulo: leccion?.titulo ?? '', tipo: leccion?.tipo ?? 'LECTURA', duracionMin: leccion?.duracionMin ?? 10,
    descripcion: leccion?.descripcion ?? '', contenido: leccion?.contenido ?? '', urlRecurso: leccion?.urlRecurso ?? '',
  });
  const [errores, setErrores] = useState({});
  const cambiar = (c) => (e) => setDatos({ ...datos, [c]: e.target.value });
  const guardar = async (e) => {
    e.preventDefault();
    const cuerpo = { ...datos, duracionMin: Number(datos.duracionMin) || 0 };
    try {
      if (leccion) await api.put(`/lecciones/${leccion.id}`, cuerpo);
      else await api.post(`/secciones/${seccionId}/lecciones`, cuerpo);
      avisar(leccion ? 'Lección actualizada' : 'Lección creada');
      onGuardado();
      onCerrar();
    } catch (err) {
      setErrores(err.response?.data?.errores ?? {});
      avisar(mensajeError(err), 'error');
    }
  };
  return (
    <Modal ancho titulo={leccion ? 'Editar lección' : 'Nueva lección'} onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="submit" form="form-leccion" className="boton">Guardar</button>
    </>}>
      <form id="form-leccion" onSubmit={guardar}>
        <Campo etiqueta="Título *" error={errores.titulo}>
          <input type="text" required maxLength={150} value={datos.titulo} onChange={cambiar('titulo')} autoFocus />
        </Campo>
        <div className="fila-campos">
          <Campo etiqueta="Tipo">
            <select value={datos.tipo} onChange={cambiar('tipo')}>
              {Object.entries(TIPOS_LECCION).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
            </select>
          </Campo>
          <Campo etiqueta="Duración (minutos)" error={errores.duracionMin}>
            <input type="number" min={0} max={10000} value={datos.duracionMin} onChange={cambiar('duracionMin')} />
          </Campo>
        </div>
        <Campo etiqueta="Descripción breve" error={errores.descripcion}>
          <textarea rows={2} maxLength={500} value={datos.descripcion} onChange={cambiar('descripcion')} />
        </Campo>
        <Campo etiqueta="Contenido" error={errores.contenido}>
          <EditorFormato valor={datos.contenido} onCambio={(v) => setDatos((d) => ({ ...d, contenido: v }))} />
        </Campo>
        <Campo etiqueta="Enlace del recurso (opcional)" ayuda="Video de YouTube o Vimeo, documento o página externa." error={errores.urlRecurso}>
          <input type="url" maxLength={500} value={datos.urlRecurso} onChange={cambiar('urlRecurso')} placeholder="https://…" />
        </Campo>
      </form>
    </Modal>
  );
}

export default function Contenido({ cursoId, onCambio }) {
  const avisar = useAvisos();
  const { datos, cargando, error, recargar } = useConsulta(`/cursos/${cursoId}/contenido`);
  const [modal, setModal] = useState(null);

  const actualizar = () => { recargar(); onCambio?.(); };

  const mover = async (tipo, id, direccion) => {
    try {
      await api.post(`/${tipo}/${id}/mover`, { direccion });
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const eliminar = (tipo, item) => setModal({
    tipo: 'eliminar',
    titulo: tipo === 'secciones' ? 'Eliminar sección' : 'Eliminar lección',
    mensaje: tipo === 'secciones'
      ? `Se eliminará la sección "${item.titulo}" con todas sus lecciones.`
      : `Se eliminará la lección "${item.titulo}" y sus materiales.`,
    accion: async () => {
      try {
        await api.delete(`/${tipo}/${item.id}`);
        avisar('Eliminado correctamente');
        actualizar();
      } catch (err) { avisar(mensajeError(err), 'error'); }
    },
  });

  if (cargando && !datos) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  return (
    <>
      <div className="encabezado">
        <div><h2>Secciones y lecciones</h2><p>Organiza el curso en bloques temáticos.</p></div>
        <button type="button" className="boton" onClick={() => setModal({ tipo: 'seccion' })}><IconoMas />Nueva sección</button>
      </div>

      {datos.secciones.length === 0 && <div className="tarjeta"><Vacio texto="El curso aún no tiene secciones." /></div>}

      {datos.secciones.map((s, i) => (
        <div key={s.id} className="seccion-bloque">
          <div className="seccion-cabecera">
            <h3>{s.orden}. {s.titulo}</h3>
            <div className="grupo-iconos">
              <button type="button" className="icono-boton" title="Subir" disabled={i === 0} onClick={() => mover('secciones', s.id, 'ARRIBA')}><IconoArriba /></button>
              <button type="button" className="icono-boton" title="Bajar" disabled={i === datos.secciones.length - 1} onClick={() => mover('secciones', s.id, 'ABAJO')}><IconoAbajo /></button>
              <button type="button" className="icono-boton" title="Editar" onClick={() => setModal({ tipo: 'seccion', seccion: s })}><IconoLapiz /></button>
              <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => eliminar('secciones', s)}><IconoPapelera /></button>
              <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setModal({ tipo: 'leccion', seccionId: s.id })}><IconoMas />Lección</button>
            </div>
          </div>
          {s.lecciones.length === 0 && <div className="leccion-fila tenue pequeno">Sin lecciones todavía.</div>}
          {s.lecciones.map((l, j) => {
            const Icono = iconoPorTipo[l.tipo];
            return (
              <div key={l.id} className="leccion-fila">
                <div className="leccion-info">
                  <div className="leccion-icono"><Icono /></div>
                  <div>
                    <div className="leccion-titulo">{j + 1}. {l.titulo}</div>
                    <div className="leccion-meta">{TIPOS_LECCION[l.tipo]} · {duracion(l.duracionMin)} · {l.materiales.length} material(es)</div>
                  </div>
                </div>
                <div className="grupo-iconos">
                  <button type="button" className="icono-boton" title="Subir" disabled={j === 0} onClick={() => mover('lecciones', l.id, 'ARRIBA')}><IconoArriba /></button>
                  <button type="button" className="icono-boton" title="Bajar" disabled={j === s.lecciones.length - 1} onClick={() => mover('lecciones', l.id, 'ABAJO')}><IconoAbajo /></button>
                  <button type="button" className="boton boton-texto boton-pequeno" onClick={() => setModal({ tipo: 'materiales', leccion: l })}><IconoDocumento />Materiales</button>
                  <button type="button" className="icono-boton" title="Editar" onClick={() => setModal({ tipo: 'leccion', leccion: l })}><IconoLapiz /></button>
                  <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => eliminar('lecciones', l)}><IconoPapelera /></button>
                </div>
              </div>
            );
          })}
        </div>
      ))}

      {modal?.tipo === 'seccion' && <FormSeccion cursoId={cursoId} seccion={modal.seccion} onCerrar={() => setModal(null)} onGuardado={actualizar} />}
      {modal?.tipo === 'leccion' && <FormLeccion seccionId={modal.seccionId} leccion={modal.leccion} onCerrar={() => setModal(null)} onGuardado={actualizar} />}
      {modal?.tipo === 'materiales' && <Materiales leccion={modal.leccion} onCerrar={() => setModal(null)} onCambio={recargar} />}
      {modal?.tipo === 'eliminar' && <Confirmar titulo={modal.titulo} mensaje={modal.mensaje} onConfirmar={modal.accion} onCerrar={() => setModal(null)} />}
    </>
  );
}
