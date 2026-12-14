import { useRef, useState } from 'react';
import { API_URL, api, mensajeError } from '../../api/cliente';
import { useAuth } from '../../contexto/AuthContext';
import { useAvisos } from '../../contexto/AvisosContext';
import { Campo, Modal, useConsulta } from '../../componentes/Comunes';
import { IconoInstructores, IconoPapelera, IconoSubir } from '../../componentes/Iconos';
import { PortadaCurso } from '../../componentes/Portada';
import { NIVELES, portadaDe } from '../../utilidades';

const VACIO = {
  titulo: '', descripcion: '', objetivos: '', requisitos: '', publicoObjetivo: '', nivel: 'PRINCIPIANTE',
  duracionMin: 0, imagenUrl: '', videoUrl: '', idioma: 'es', categoriaId: '', instructorId: '',
  etiquetas: '', disponibleHasta: '', precio: 0,
};

/** Portada subida desde el equipo: vista previa, cambiar y quitar. */
function Portada({ curso, onCambio }) {
  const avisar = useAvisos();
  const entrada = useRef(null);
  const [version, setVersion] = useState(Date.now());
  const [subiendo, setSubiendo] = useState(false);
  const imagen = portadaDe(curso, API_URL, version);

  const subir = async (e) => {
    const archivo = e.target.files?.[0];
    e.target.value = '';
    if (!archivo) return;
    const datos = new FormData();
    datos.append('archivo', archivo);
    setSubiendo(true);
    try {
      const { data } = await api.post(`/cursos/${curso.id}/portada`, datos);
      setVersion(Date.now());
      avisar('Portada actualizada');
      onCambio(data);
    } catch (err) { avisar(mensajeError(err), 'error'); } finally { setSubiendo(false); }
  };

  const quitar = async () => {
    try {
      const { data } = await api.delete(`/cursos/${curso.id}/portada`);
      avisar('Portada eliminada');
      onCambio(data);
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <Campo etiqueta="Imagen de portada" ayuda="PNG, JPG o WEBP, máximo 5 MB. Si no subes una, se usa el enlace de abajo.">
      <div className="portada-editor">
        <div className="portada-vista">
          {imagen ? <img src={imagen} alt="Portada del curso" referrerPolicy="no-referrer" /> : <PortadaCurso curso={curso} />}
        </div>
        <div className="acciones">
          <input ref={entrada} type="file" accept="image/png,image/jpeg,image/webp" hidden onChange={subir} />
          <button type="button" className="boton boton-secundario boton-pequeno" disabled={subiendo} onClick={() => entrada.current.click()}>
            <IconoSubir />{subiendo ? 'Subiendo…' : 'Subir desde mi equipo'}
          </button>
          {curso.portadaSubida && (
            <button type="button" className="boton boton-texto boton-pequeno" onClick={quitar}><IconoPapelera />Quitar</button>
          )}
        </div>
      </div>
    </Campo>
  );
}

/** El administrador asigna instructores que colaboran en el curso. */
function Colaboradores({ curso, onCambio }) {
  const avisar = useAvisos();
  const { tiene } = useAuth();
  const [abierto, setAbierto] = useState(false);
  const [elegidos, setElegidos] = useState([]);
  const puedeAsignar = tiene('CURSOS_PUBLICAR') && tiene('USUARIOS_VER');
  const instructores = useConsulta(abierto ? '/usuarios' : null, { rol: 'INSTRUCTOR' });

  const abrir = () => { setElegidos(curso.colaboradores.map((c) => c.id)); setAbierto(true); };
  const alternar = (id) => setElegidos((l) => (l.includes(id) ? l.filter((x) => x !== id) : [...l, id]));
  const guardar = async () => {
    try {
      const { data } = await api.put(`/cursos/${curso.id}/colaboradores`, { ids: elegidos });
      avisar('Instructores actualizados');
      setAbierto(false);
      onCambio(data);
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <Campo etiqueta="Instructores" ayuda="El responsable y quienes colaboran pueden editar el contenido y calificar.">
      <div className="acciones">
        <span className="chip chip-fuerte">{curso.instructor} (responsable)</span>
        {curso.colaboradores.map((c) => <span key={c.id} className="chip">{c.nombre}</span>)}
        {puedeAsignar && (
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={abrir}><IconoInstructores />Asignar instructores</button>
        )}
      </div>
      {abierto && (
        <Modal titulo="Asignar instructores" onCerrar={() => setAbierto(false)} pie={<>
          <button type="button" className="boton boton-secundario" onClick={() => setAbierto(false)}>Cancelar</button>
          <button type="button" className="boton" onClick={guardar}>Guardar</button>
        </>}>
          <p className="tenue pequeno" style={{ marginTop: 0 }}>Marca a quienes colaborarán en «{curso.titulo}».</p>
          {instructores.datos?.filter((u) => u.id !== curso.instructorId).map((u) => (
            <label key={u.id} className="casilla" style={{ padding: '6px 0' }}>
              <input type="checkbox" checked={elegidos.includes(u.id)} onChange={() => alternar(u.id)} />
              {u.nombre} <span className="tenue pequeno">{u.email}</span>
            </label>
          ))}
          {instructores.datos?.length <= 1 && <p className="tenue">No hay otros instructores registrados.</p>}
        </Modal>
      )}
    </Campo>
  );
}

/** Formulario de datos generales del curso (crear y editar). */
export default function DatosGenerales({ curso, onGuardado }) {
  const avisar = useAvisos();
  const { tiene } = useAuth();
  const categorias = useConsulta('/categorias');
  const instructores = useConsulta(tiene('CURSOS_PUBLICAR') && tiene('USUARIOS_VER') ? '/usuarios' : null, { rol: 'INSTRUCTOR' });
  const [datos, setDatos] = useState(() => (curso ? {
    ...VACIO,
    ...Object.fromEntries(Object.keys(VACIO).map((k) => [k, curso[k] ?? VACIO[k]])),
    etiquetas: (curso.etiquetas ?? []).join(', '),
  } : VACIO));
  const [errores, setErrores] = useState({});
  const [enviando, setEnviando] = useState(false);

  const cambiar = (campo) => (e) => setDatos({ ...datos, [campo]: e.target.value });

  const guardar = async (e) => {
    e.preventDefault();
    setEnviando(true);
    setErrores({});
    const cuerpo = {
      ...datos,
      duracionMin: Number(datos.duracionMin) || 0,
      categoriaId: datos.categoriaId ? Number(datos.categoriaId) : null,
      instructorId: datos.instructorId ? Number(datos.instructorId) : null,
      disponibleHasta: datos.disponibleHasta || null,
      precio: Number(datos.precio) || 0,
    };
    try {
      const { data } = curso ? await api.put(`/cursos/${curso.id}`, cuerpo) : await api.post('/cursos', cuerpo);
      avisar(curso ? 'Cambios guardados' : 'Curso creado');
      onGuardado(data);
    } catch (err) {
      setErrores(err.response?.data?.errores ?? {});
      avisar(mensajeError(err), 'error');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <form className="tarjeta tarjeta-cuerpo" onSubmit={guardar}>
      <Campo etiqueta="Título del curso *" error={errores.titulo}>
        <input type="text" required maxLength={150} value={datos.titulo} onChange={cambiar('titulo')} />
      </Campo>
      <div className="fila-campos">
        <Campo etiqueta="Categoría *" error={errores.categoriaId}>
          <select required value={datos.categoriaId} onChange={cambiar('categoriaId')}>
            <option value="">Selecciona…</option>
            {categorias.datos?.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        </Campo>
        <Campo etiqueta="Nivel">
          <select value={datos.nivel} onChange={cambiar('nivel')}>
            {Object.entries(NIVELES).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select>
        </Campo>
        <Campo etiqueta="Duración estimada (min)" error={errores.duracionMin}>
          <input type="number" min={0} max={100000} value={datos.duracionMin} onChange={cambiar('duracionMin')} />
        </Campo>
        {instructores.datos && (
          <Campo etiqueta="Instructor responsable">
            <select value={datos.instructorId ?? ''} onChange={cambiar('instructorId')}>
              <option value="">{curso ? 'Sin cambios' : 'Yo mismo'}</option>
              {instructores.datos.map((u) => <option key={u.id} value={u.id}>{u.nombre}</option>)}
            </select>
          </Campo>
        )}
      </div>
      <Campo etiqueta="Descripción" error={errores.descripcion}>
        <textarea rows={4} maxLength={5000} value={datos.descripcion} onChange={cambiar('descripcion')} />
      </Campo>
      <Campo etiqueta="Objetivos (uno por línea)" error={errores.objetivos}>
        <textarea rows={3} maxLength={5000} value={datos.objetivos} onChange={cambiar('objetivos')} />
      </Campo>
      <div className="rejilla rejilla-2">
        <Campo etiqueta="Requisitos" error={errores.requisitos}>
          <textarea rows={3} maxLength={3000} value={datos.requisitos} onChange={cambiar('requisitos')} />
        </Campo>
        <Campo etiqueta="Público objetivo" error={errores.publicoObjetivo}>
          <textarea rows={3} maxLength={3000} value={datos.publicoObjetivo} onChange={cambiar('publicoObjetivo')} />
        </Campo>
      </div>
      <div className="fila-campos">
        <Campo etiqueta="Etiquetas (opcional)" ayuda="Hasta 3, separadas por comas o con #, por ejemplo: java, poo, netbeans o #java #poo." error={errores.etiquetas}>
          <input type="text" maxLength={255} value={datos.etiquetas} onChange={cambiar('etiquetas')} placeholder="java, poo" />
        </Campo>
        <Campo etiqueta="Disponible hasta" ayuda="Opcional. Después de esa fecha el curso sale del catálogo y los matriculados ya no pueden avanzar." error={errores.disponibleHasta}>
          <input type="date" value={datos.disponibleHasta ?? ''} onChange={cambiar('disponibleHasta')} />
        </Campo>
        {tiene('CURSOS_PUBLICAR') && (
          <Campo etiqueta="Precio (S/)" ayuda="0 = curso gratuito. Si es mayor, el estudiante paga con Mercado Pago antes de matricularse." error={errores.precio}>
            <input type="number" min={0} max={9999} step="0.01" value={datos.precio} onChange={cambiar('precio')} />
          </Campo>
        )}
      </div>
      {curso && <Colaboradores curso={curso} onCambio={onGuardado} />}
      {curso && <Portada curso={curso} onCambio={onGuardado} />}
      <div className="rejilla rejilla-2">
        <Campo etiqueta="Imagen de portada (URL)" ayuda="Alternativa: dirección https de una imagen." error={errores.imagenUrl}>
          <input type="url" maxLength={500} value={datos.imagenUrl} onChange={cambiar('imagenUrl')} placeholder="https://…" />
        </Campo>
        <Campo etiqueta="Video de presentación (URL)" ayuda="Enlace de YouTube o Vimeo." error={errores.videoUrl}>
          <input type="url" maxLength={500} value={datos.videoUrl} onChange={cambiar('videoUrl')} placeholder="https://…" />
        </Campo>
      </div>
      <Campo etiqueta="Idioma" error={errores.idioma}>
        <select value={datos.idioma} onChange={cambiar('idioma')} style={{ maxWidth: 220 }}>
          <option value="es">Español</option>
          <option value="en">Inglés</option>
          <option value="pt">Portugués</option>
        </select>
      </Campo>
      <div className="acciones" style={{ justifyContent: 'flex-end' }}>
        <button type="submit" className="boton" disabled={enviando}>{curso ? 'Guardar cambios' : 'Crear curso'}</button>
      </div>
    </form>
  );
}
