import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { api, mensajeError } from '../api/cliente';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';
import { Campo, Cargando, Insignia, Modal, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoMas } from '../componentes/Iconos';
import { ROLES, fecha, iniciales } from '../utilidades';

const VISTAS = {
  administradores: { rol: 'ADMINISTRADOR', titulo: 'Administradores', texto: 'Personas que gestionan toda la plataforma.' },
  instructores: { rol: 'INSTRUCTOR', titulo: 'Instructores', texto: 'Personas que crean y dictan cursos.' },
  estudiantes: { rol: 'ESTUDIANTE', titulo: 'Estudiantes', texto: 'Personas que se matriculan en los cursos.' },
};

function NuevoUsuario({ rol, onCerrar, onGuardado }) {
  const avisar = useAvisos();
  const [datos, setDatos] = useState({ email: '', nombre: '', rol });
  const [enviando, setEnviando] = useState(false);
  const guardar = async (e) => {
    e.preventDefault();
    setEnviando(true);
    try {
      await api.post('/usuarios', datos);
      avisar('Usuario registrado. Podrá ingresar con Google o Microsoft usando ese correo.');
      onGuardado();
      onCerrar();
    } catch (err) {
      avisar(mensajeError(err), 'error');
    } finally {
      setEnviando(false);
    }
  };
  return (
    <Modal titulo="Registrar usuario" onCerrar={onCerrar} pie={<>
      <button type="button" className="boton boton-secundario" onClick={onCerrar}>Cancelar</button>
      <button type="submit" form="form-usuario" className="boton" disabled={enviando}>Guardar</button>
    </>}>
      <form id="form-usuario" onSubmit={guardar}>
        <Campo etiqueta="Correo electrónico" ayuda="Debe ser el mismo correo de su cuenta Google o Microsoft.">
          <input type="email" required maxLength={150} value={datos.email} onChange={(e) => setDatos({ ...datos, email: e.target.value })} />
        </Campo>
        <Campo etiqueta="Nombre completo">
          <input type="text" required maxLength={120} value={datos.nombre} onChange={(e) => setDatos({ ...datos, nombre: e.target.value })} />
        </Campo>
        <Campo etiqueta="Rol">
          <select value={datos.rol} onChange={(e) => setDatos({ ...datos, rol: e.target.value })}>
            {Object.entries(ROLES).map(([valor, texto]) => <option key={valor} value={valor}>{texto}</option>)}
          </select>
        </Campo>
      </form>
    </Modal>
  );
}

export default function Usuarios() {
  const { tipo } = useParams();
  const vista = VISTAS[tipo] ?? VISTAS.estudiantes;
  const { usuario, tiene } = useAuth();
  const avisar = useAvisos();
  const [texto, setTexto] = useState('');
  const [nuevo, setNuevo] = useState(false);
  const { datos, cargando, error, recargar } = useConsulta('/usuarios', { rol: vista.rol, texto: texto || undefined });
  const gestiona = tiene('USUARIOS_GESTIONAR');

  const cambiarRol = async (u, rol) => {
    try {
      await api.put(`/usuarios/${u.id}/rol`, { rol });
      avisar(`${u.nombre} ahora es ${ROLES[rol].toLowerCase()}`);
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  const cambiarEstado = async (u) => {
    try {
      await api.put(`/usuarios/${u.id}/estado`, { activo: !u.activo });
      avisar(u.activo ? 'Usuario desactivado' : 'Usuario activado');
      recargar();
    } catch (err) { avisar(mensajeError(err), 'error'); }
  };

  return (
    <>
      <div className="encabezado">
        <div><h1>{vista.titulo}</h1><p>{vista.texto}</p></div>
        {gestiona && <button type="button" className="boton" onClick={() => setNuevo(true)}><IconoMas />Registrar usuario</button>}
      </div>
      <div className="filtros">
        <input type="search" placeholder="Buscar por nombre o correo" value={texto} onChange={(e) => setTexto(e.target.value)} />
      </div>
      <div className="tarjeta">
        {cargando && !datos ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? <Vacio texto="No hay usuarios con este rol." /> : (
          <div className="tabla-envoltura">
            <table className="datos">
              <thead><tr><th>Usuario</th><th>Acceso con</th><th>Último ingreso</th><th>Estado</th>{gestiona && <th>Rol</th>}{gestiona && <th />}</tr></thead>
              <tbody>
                {datos.map((u) => (
                  <tr key={u.id}>
                    <td>
                      <div className="leccion-info">
                        <div className="avatar">{u.avatarUrl ? <img src={u.avatarUrl} alt="" referrerPolicy="no-referrer" /> : iniciales(u.nombre)}</div>
                        <div className="celda-principal"><strong>{u.nombre}</strong><span>{u.email}</span></div>
                      </div>
                    </td>
                    <td>{u.proveedor ? (u.proveedor === 'GOOGLE' ? 'Google' : 'Microsoft') : <span className="tenue">Aún no ingresa</span>}</td>
                    <td>{fecha(u.ultimoAcceso)}</td>
                    <td><Insignia valor={u.activo ? 'activa' : 'inactivo'} texto={u.activo ? 'Activo' : 'Inactivo'} /></td>
                    {gestiona && (
                      <td>
                        <select value={u.rol} disabled={u.id === usuario.id} onChange={(e) => cambiarRol(u, e.target.value)} aria-label="Rol">
                          {Object.entries(ROLES).map(([valor, t]) => <option key={valor} value={valor}>{t}</option>)}
                        </select>
                      </td>
                    )}
                    {gestiona && (
                      <td>
                        <button type="button" className="boton boton-secundario boton-pequeno" disabled={u.id === usuario.id} onClick={() => cambiarEstado(u)}>
                          {u.activo ? 'Desactivar' : 'Activar'}
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
      {nuevo && <NuevoUsuario rol={vista.rol} onCerrar={() => setNuevo(false)} onGuardado={recargar} />}
    </>
  );
}
