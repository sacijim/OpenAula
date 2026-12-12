import { useEffect, useState } from 'react';
import { api, mensajeError } from '../api/cliente';
import { useAvisos } from '../contexto/AvisosContext';
import { Cargando, Vacio, useConsulta } from '../componentes/Comunes';
import { ROLES } from '../utilidades';

/** Matriz de permisos: cada columna es un rol y cada fila un permiso. */
export default function Roles() {
  const avisar = useAvisos();
  const roles = useConsulta('/roles');
  const permisos = useConsulta('/permisos');
  const [seleccion, setSeleccion] = useState({});
  const [guardando, setGuardando] = useState(null);

  useEffect(() => {
    if (roles.datos) {
      setSeleccion(Object.fromEntries(roles.datos.map((r) => [r.id, new Set(r.permisos)])));
    }
  }, [roles.datos]);

  if (roles.cargando || permisos.cargando) return <Cargando />;
  if (roles.error || permisos.error) return <Vacio texto={roles.error || permisos.error} />;

  const alternar = (rolId, codigo) => {
    setSeleccion((actual) => {
      const copia = new Set(actual[rolId]);
      if (copia.has(codigo)) copia.delete(codigo); else copia.add(codigo);
      return { ...actual, [rolId]: copia };
    });
  };

  const guardar = async (rol) => {
    setGuardando(rol.id);
    try {
      await api.put(`/roles/${rol.id}/permisos`, { permisos: [...seleccion[rol.id]] });
      avisar(`Permisos de ${ROLES[rol.nombre].toLowerCase()} guardados`);
      roles.recargar();
    } catch (err) {
      avisar(mensajeError(err), 'error');
    } finally {
      setGuardando(null);
    }
  };

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Roles y permisos</h1>
          <p>Define qué puede hacer cada rol. El backend valida estos permisos en cada operación.</p>
        </div>
      </div>
      <div className="aviso-banda">El rol ADMINISTRADOR siempre conserva USUARIOS_GESTIONAR y CONFIGURACION_GESTIONAR para evitar bloqueos.</div>
      <div className="tarjeta">
        <div className="tabla-envoltura">
          <table className="datos matriz">
            <thead>
              <tr><th>Permiso</th>{roles.datos.map((r) => <th key={r.id}>{ROLES[r.nombre]}</th>)}</tr>
            </thead>
            <tbody>
              {permisos.datos.map((p) => (
                <tr key={p.id}>
                  <td className="celda-principal"><strong>{p.codigo}</strong><span>{p.descripcion}</span></td>
                  {roles.datos.map((r) => (
                    <td key={r.id}>
                      <input type="checkbox" aria-label={`${p.codigo} para ${r.nombre}`}
                             checked={seleccion[r.id]?.has(p.codigo) ?? false}
                             onChange={() => alternar(r.id, p.codigo)} />
                    </td>
                  ))}
                </tr>
              ))}
              <tr>
                <td />
                {roles.datos.map((r) => (
                  <td key={r.id}>
                    <button type="button" className="boton boton-pequeno" disabled={guardando === r.id} onClick={() => guardar(r)}>Guardar</button>
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
