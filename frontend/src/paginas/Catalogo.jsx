import { useState } from 'react';
import { Link } from 'react-router-dom';
import { API_URL } from '../api/cliente';
import { Cargando, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoCerrar, IconoEstrella, IconoReloj, IconoUsuarios } from '../componentes/Iconos';
import { PortadaCurso } from '../componentes/Portada';
import { EscenaBuho } from '../componentes/Mascota';
import { Trayecto, colorLinea } from '../componentes/Trayecto';
import { NIVELES, duracion, esDePago, fechaCorta, portadaDe, precioTexto } from '../utilidades';

/** Etiquetas del curso; si se pasa `onElegir`, cada una sirve como filtro. */
export function Etiquetas({ lista, onElegir }) {
  if (!lista?.length) return null;
  return (
    <div className="etiquetas">
      {lista.map((e) => (onElegir
        ? <button key={e} type="button" className="chip chip-boton" onClick={() => onElegir(e)}>#{e}</button>
        : <span key={e} className="chip">#{e}</span>))}
    </div>
  );
}

/** `conLinea` se apaga cuando el pie ya dibuja la línea con el avance. */
export function TarjetaCurso({ curso, pie, destino, onEtiqueta, conLinea = true }) {
  const imagen = portadaDe(curso, API_URL);
  return (
    <div className="tarjeta curso-tarjeta">
      <div className="curso-portada">
        {imagen ? <img src={imagen} alt="" /> : <PortadaCurso curso={curso} />}
        {curso.destacado && <span className="insignia destacado"><IconoEstrella width={12} fill="currentColor" />Destacado</span>}
        <span className={`insignia precio ${esDePago(curso) ? 'de-pago' : ''}`}>{precioTexto(curso.precio)}</span>
      </div>
      <div className="curso-cuerpo">
        <span className="curso-categoria" style={{ color: colorLinea(curso.categoriaId) }}>{curso.categoria}</span>
        {conLinea && <Trayecto lecciones={curso.lecciones} color={colorLinea(curso.categoriaId)} />}
        <h3><Link to={destino}>{curso.titulo}</Link></h3>
        <div className="curso-meta">
          <span>{NIVELES[curso.nivel]}</span>
          <span><IconoReloj width={13} /> {duracion(curso.duracionMin)}</span>
          <span><IconoUsuarios width={13} /> {curso.matriculas}</span>
        </div>
        <span className="pequeno">Por {[curso.instructor, ...(curso.colaboradores ?? []).map((c) => c.nombre)].join(', ')}</span>
        <Etiquetas lista={curso.etiquetas} onElegir={onEtiqueta} />
        {curso.disponibleHasta && (
          <span className={`pequeno ${curso.finalizado ? 'texto-peligro' : 'texto-aviso'}`}>
            {curso.finalizado ? 'Finalizó el' : 'Disponible hasta el'} {fechaCorta(curso.disponibleHasta)}
          </span>
        )}
        <div className="curso-pie">{pie}</div>
      </div>
    </div>
  );
}

const FRASES_CATALOGO = [
  'Filtra por categoría o toca una etiqueta para ver cursos parecidos.',
  'Antes de matricularte, revisa el temario en la ficha del curso.',
];

export default function Catalogo() {
  const [texto, setTexto] = useState('');
  const [categoriaId, setCategoriaId] = useState('');
  const [etiqueta, setEtiqueta] = useState('');
  const categorias = useConsulta('/categorias');
  const { datos, cargando, error } = useConsulta('/cursos/catalogo', {
    texto: texto || undefined, categoriaId: categoriaId || undefined, etiqueta: etiqueta || undefined,
  });

  return (
    <>
      <section className="portal">
        <div className="portal-texto">
          <h1>¿Qué quieres aprender hoy?</h1>
          <input type="search" placeholder="Buscar cursos" aria-label="Buscar cursos" value={texto} onChange={(e) => setTexto(e.target.value)} />
        </div>
        <EscenaBuho frases={FRASES_CATALOGO} trepar={false} className="portal-dibujo" />
      </section>
      <div className="temas" role="group" aria-label="Categoría">
        {[{ id: '', nombre: 'Todos' }, ...(categorias.datos ?? [])].map((c) => (
          <button key={c.id} type="button" className={`tema ${categoriaId === c.id ? 'activo' : ''}`} aria-pressed={categoriaId === c.id}
                  onClick={() => setCategoriaId(c.id)}>{c.nombre}</button>
        ))}
        {etiqueta && (
          <button type="button" className="chip chip-fuerte chip-boton" onClick={() => setEtiqueta('')} aria-label={`Quitar filtro ${etiqueta}`}>
            #{etiqueta} <IconoCerrar width={12} />
          </button>
        )}
      </div>
      {cargando && !datos ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="No se encontraron cursos." /> : (
        <div className="rejilla rejilla-3">
          {datos.map((c) => (
            <TarjetaCurso key={c.id} curso={c} destino={`/catalogo/${c.id}`} onEtiqueta={setEtiqueta}
                          pie={<Link className="boton boton-secundario" to={`/catalogo/${c.id}`}>Ver curso</Link>} />
          ))}
        </div>
      )}
    </>
  );
}
