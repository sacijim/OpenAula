import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';
import { Cargando, Confirmar, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoEstrella, IconoLapiz, IconoMas, IconoOjo, IconoPapelera } from '../componentes/Iconos';
import { ESTADOS_CURSO, fecha } from '../utilidades';

export default function Cursos() {
  const { tiene } = useAuth();
  const avisar = useAvisos();
  const [estado, setEstado] = useState('');
  const [texto, setTexto] = useState('');
  const [aEliminar, setAEliminar] = useState(null);
  const { datos, cargando, error, recargar } = useConsulta('/cursos', { estado: estado || undefined, texto: texto || undefined });
  const publica = tiene('CURSOS_PUBLICAR');

  const destacar = async (c) => {
    try {
      await api.put(`/cursos/${c.id}/destacado`, { destacado: !c.destacado });
      avisar(c.destacado ? 'Ya no es destacado' : 'Curso destacado');
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const eliminar = async () => {
    try {
      await api.delete(`/cursos/${aEliminar.id}`);
      avisar('Curso eliminado');
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Cursos</h1>
          <p>{publica ? 'Todos los cursos de la plataforma, en cualquier estado.' : 'Los cursos que diriges o en los que colaboras.'}</p>
        </div>
        {tiene('CURSOS_CREAR') && <Link className="boton" to="/cursos/nuevo"><IconoMas />Crear curso</Link>}
      </div>

      <div className="filtros">
        <input type="search" placeholder="Buscar por título" value={texto} onChange={(e) => setTexto(e.target.value)} />
        <select value={estado} onChange={(e) => setEstado(e.target.value)} aria-label="Estado">
          <option value="">Todos los estados</option>
          {Object.entries(ESTADOS_CURSO).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
        </select>
      </div>

      <div className="tarjeta">
        {cargando && !datos ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="No hay cursos con estos filtros." /> : (
          <div className="tabla-envoltura">
            <table className="datos">
              <thead>
                <tr><th>Curso</th><th>Instructor</th><th>Estado</th><th className="centro">Lecciones</th><th className="centro">Matrículas</th><th>Publicado</th><th className="centro">Acciones</th></tr>
              </thead>
              <tbody>
                {datos.map((c) => (
                  <tr key={c.id}>
                    <td className="celda-principal"><strong>{c.titulo}</strong><span>{c.categoria}</span></td>
                    <td className="celda-principal">{c.instructor}{c.colaboradores.length > 0 && <span>con {c.colaboradores.map((x) => x.nombre).join(', ')}</span>}</td>
                    <td><Insignia valor={c.estado} texto={ESTADOS_CURSO[c.estado]} /></td>
                    <td className="centro">{c.lecciones}</td>
                    <td className="centro">{c.matriculas}</td>
                    <td>{fecha(c.publicadoEn)}</td>
                    <td className="centro">
                      <div className="grupo-iconos" style={{ justifyContent: 'center' }}>
                        {publica && (
                          <button type="button" className="icono-boton" title={c.destacado ? 'Quitar destacado' : 'Destacar'}
                                  onClick={() => destacar(c)} style={c.destacado ? { color: 'var(--primario)' } : undefined}>
                            <IconoEstrella fill={c.destacado ? 'currentColor' : 'none'} />
                          </button>
                        )}
                        <Link className="icono-boton" to={`/aula/${c.id}`} title="Ver como estudiante"><IconoOjo /></Link>
                        <Link className="icono-boton" to={`/cursos/${c.id}`} title="Editar"><IconoLapiz /></Link>
                        <button type="button" className="icono-boton peligro" title="Eliminar" onClick={() => setAEliminar(c)}><IconoPapelera /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {aEliminar && (
        <Confirmar titulo="Eliminar curso" onCerrar={() => setAEliminar(null)} onConfirmar={eliminar}
                   mensaje={`Se eliminará "${aEliminar.titulo}" con todo su contenido. Esta acción no se puede deshacer.`} />
      )}
    </>
  );
}
