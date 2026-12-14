import { useState } from 'react';
import { api, mensajeError } from '../../api/cliente';
import { useAvisos } from '../../contexto/AvisosContext';
import { Campo, Modal } from '../../componentes/Comunes';
import { IconoDocumento, IconoEnlace, IconoPapelera, IconoSubir } from '../../componentes/Iconos';
import { urlSegura } from '../../utilidades';

/** Ventana para gestionar los materiales (archivos y enlaces) de una lección. */
export default function Materiales({ leccion, onCerrar, onCambio }) {
  const avisar = useAvisos();
  const [lista, setLista] = useState(leccion.materiales);
  const [modo, setModo] = useState('archivo');
  const [datos, setDatos] = useState({ nombre: '', descripcion: '', url: '', permitirDescarga: true });
  const [archivo, setArchivo] = useState(null);
  const [enviando, setEnviando] = useState(false);

  const agregar = async (e) => {
    e.preventDefault();
    setEnviando(true);
    try {
      let respuesta;
      if (modo === 'archivo') {
        const formulario = new FormData();
        formulario.append('nombre', datos.nombre);
        formulario.append('descripcion', datos.descripcion);
        formulario.append('permitirDescarga', String(datos.permitirDescarga));
        formulario.append('archivo', archivo);
        respuesta = await api.post(`/lecciones/${leccion.id}/materiales/archivo`, formulario);
      } else {
        respuesta = await api.post(`/lecciones/${leccion.id}/materiales/enlace`,
          { nombre: datos.nombre, descripcion: datos.descripcion, url: datos.url });
      }
      setLista([...lista, respuesta.data]);
      setDatos({ nombre: '', descripcion: '', url: '', permitirDescarga: true });
      setArchivo(null);
      avisar('Material agregado');
      onCambio();
    } catch (err) {
      avisar(mensajeError(err), 'error');
    } finally {
      setEnviando(false);
    }
  };

  const quitar = async (m) => {
    try {
      await api.delete(`/materiales/${m.id}`);
      setLista(lista.filter((x) => x.id !== m.id));
      onCambio();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <Modal ancho titulo={`Materiales · ${leccion.titulo}`} onCerrar={onCerrar}>
      {lista.length === 0 ? <p className="tenue">Esta lección aún no tiene materiales.</p> : lista.map((m) => (
        <div key={m.id} className="material">
          <div className="leccion-info">
            <div className="leccion-icono">{m.tipo === 'ARCHIVO' ? <IconoDocumento /> : <IconoEnlace />}</div>
            <div>
              <div className="leccion-titulo">{m.nombre}</div>
              <div className="leccion-meta">
                {m.tipo === 'ARCHIVO' ? m.archivoNombre : <a href={urlSegura(m.url) ?? undefined} target="_blank" rel="noopener noreferrer">{m.url}</a>}
              </div>
            </div>
          </div>
          <button type="button" className="icono-boton peligro" title="Quitar" onClick={() => quitar(m)}><IconoPapelera /></button>
        </div>
      ))}

      <form onSubmit={agregar} style={{ marginTop: 20 }}>
        <div className="acciones" style={{ marginBottom: 14 }}>
          <button type="button" className={`boton boton-pequeno ${modo === 'archivo' ? '' : 'boton-secundario'}`} onClick={() => setModo('archivo')}><IconoSubir />Subir archivo</button>
          <button type="button" className={`boton boton-pequeno ${modo === 'enlace' ? '' : 'boton-secundario'}`} onClick={() => setModo('enlace')}><IconoEnlace />Agregar enlace</button>
        </div>
        <Campo etiqueta="Nombre *">
          <input type="text" required maxLength={150} value={datos.nombre} onChange={(e) => setDatos({ ...datos, nombre: e.target.value })} />
        </Campo>
        <Campo etiqueta="Descripción (opcional)">
          <input type="text" maxLength={255} value={datos.descripcion} onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })} />
        </Campo>
        {modo === 'archivo' ? (
          <>
            <Campo etiqueta="Archivo *" ayuda="PDF, Office, imágenes, ZIP, TXT o MP4. Máximo 25 MB. Un MP4 se reproduce dentro de la lección; sin descarga permitida, solo se puede ver.">
              <input type="file" required accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.png,.jpg,.jpeg,.zip,.mp4"
                     onChange={(e) => setArchivo(e.target.files[0] ?? null)} />
            </Campo>
            <label className="casilla" style={{ marginBottom: 14 }}>
              <input type="checkbox" checked={datos.permitirDescarga} onChange={(e) => setDatos({ ...datos, permitirDescarga: e.target.checked })} />
              Permitir descarga a los estudiantes
            </label>
          </>
        ) : (
          <Campo etiqueta="Dirección (URL) *" ayuda="Un enlace de YouTube se ve dentro de la lección como video complementario.">
            <input type="url" required maxLength={490} value={datos.url} onChange={(e) => setDatos({ ...datos, url: e.target.value })} placeholder="https://…" />
          </Campo>
        )}
        <div className="acciones" style={{ justifyContent: 'flex-end' }}>
          <button type="submit" className="boton" disabled={enviando}>Agregar material</button>
        </div>
      </form>
    </Modal>
  );
}
