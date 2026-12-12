import { useState } from 'react';
import { api, mensajeError } from '../../api/cliente';
import { useAvisos } from '../../contexto/AvisosContext';
import { Campo, Cargando, Vacio, useConsulta } from '../../componentes/Comunes';
import { IconoPapelera } from '../../componentes/Iconos';
import { fechaHora } from '../../utilidades';

/** Lista de anuncios; si puedeEditar es verdadero muestra el formulario para publicar. */
export default function Anuncios({ cursoId, puedeEditar = true }) {
  const avisar = useAvisos();
  const { datos, cargando, error, recargar } = useConsulta(`/cursos/${cursoId}/anuncios`);
  const [nuevo, setNuevo] = useState({ titulo: '', contenido: '' });

  const publicar = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/cursos/${cursoId}/anuncios`, nuevo);
      setNuevo({ titulo: '', contenido: '' });
      avisar('Anuncio publicado');
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const eliminar = async (id) => {
    try {
      await api.delete(`/anuncios/${id}`);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      {puedeEditar && (
        <form className="tarjeta tarjeta-cuerpo" onSubmit={publicar} style={{ marginBottom: 16 }}>
          <h2 style={{ marginBottom: 14 }}>Nuevo anuncio</h2>
          <Campo etiqueta="Título *">
            <input type="text" required maxLength={150} value={nuevo.titulo} onChange={(e) => setNuevo({ ...nuevo, titulo: e.target.value })} />
          </Campo>
          <Campo etiqueta="Mensaje *">
            <textarea rows={3} required maxLength={5000} value={nuevo.contenido} onChange={(e) => setNuevo({ ...nuevo, contenido: e.target.value })} />
          </Campo>
          <div className="acciones" style={{ justifyContent: 'flex-end' }}><button type="submit" className="boton">Publicar anuncio</button></div>
        </form>
      )}
      {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <div className="tarjeta"><Vacio texto="No hay anuncios." /></div> : datos.map((a) => (
        <div key={a.id} className="tarjeta tarjeta-cuerpo">
          <div className="pregunta-cabecera">
            <div><h3>{a.titulo}</h3><span className="pequeno tenue">{a.autor} · {fechaHora(a.fecha)}</span></div>
            {puedeEditar && <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => eliminar(a.id)}><IconoPapelera /></button>}
          </div>
          <p className="pre" style={{ margin: 0 }}>{a.contenido}</p>
        </div>
      ))}
    </>
  );
}
