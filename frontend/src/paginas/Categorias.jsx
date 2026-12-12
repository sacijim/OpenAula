import { useState } from 'react';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { Campo, Cargando, Confirmar, Modal, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoLapiz, IconoMas, IconoPapelera } from '../componentes/Iconos';

export default function Categorias() {
  const avisar = useAvisos();
  const { datos, cargando, error, recargar } = useConsulta('/categorias');
  const [editando, setEditando] = useState(null);
  const [aEliminar, setAEliminar] = useState(null);

  const guardar = async (e) => {
    e.preventDefault();
    const cuerpo = { nombre: editando.nombre, descripcion: editando.descripcion };
    try {
      if (editando.id) await api.put(`/categorias/${editando.id}`, cuerpo);
      else await api.post('/categorias', cuerpo);
      avisar('Categoría guardada');
      setEditando(null);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <div className="encabezado">
        <div><h1>Categorías</h1><p>Áreas de conocimiento para agrupar los cursos.</p></div>
        <button type="button" className="boton" onClick={() => setEditando({ nombre: '', descripcion: '' })}><IconoMas />Nueva categoría</button>
      </div>
      <div className="tarjeta">
        {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : (
          <table className="datos">
            <thead><tr><th>Nombre</th><th>Descripción</th><th className="centro">Acciones</th></tr></thead>
            <tbody>
              {datos.map((c) => (
                <tr key={c.id}>
                  <td><strong>{c.nombre}</strong></td>
                  <td>{c.descripcion ?? <span className="tenue">—</span>}</td>
                  <td className="centro">
                    <button type="button" className="icono-boton" title="Editar" onClick={() => setEditando({ ...c, descripcion: c.descripcion ?? '' })}><IconoLapiz /></button>
                    <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => setAEliminar(c)}><IconoPapelera /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {editando && (
        <Modal titulo={editando.id ? 'Editar categoría' : 'Nueva categoría'} onCerrar={() => setEditando(null)} pie={<>
          <button type="button" className="boton boton-secundario" onClick={() => setEditando(null)}>Cancelar</button>
          <button type="submit" form="form-categoria" className="boton">Guardar</button>
        </>}>
          <form id="form-categoria" onSubmit={guardar}>
            <Campo etiqueta="Nombre *">
              <input type="text" required maxLength={80} value={editando.nombre} onChange={(e) => setEditando({ ...editando, nombre: e.target.value })} />
            </Campo>
            <Campo etiqueta="Descripción">
              <textarea rows={3} maxLength={255} value={editando.descripcion} onChange={(e) => setEditando({ ...editando, descripcion: e.target.value })} />
            </Campo>
          </form>
        </Modal>
      )}
      {aEliminar && (
        <Confirmar titulo="Eliminar categoría" mensaje={`Se eliminará la categoría "${aEliminar.nombre}".`} onCerrar={() => setAEliminar(null)}
                   onConfirmar={async () => {
                     try { await api.delete(`/categorias/${aEliminar.id}`); avisar('Categoría eliminada'); recargar(); } catch (err) { avisar(mensajeError(err), 'error'); }
                   }} />
      )}
    </>
  );
}
