import { Link } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { Cargando, Insignia, Vacio, useConsulta } from '../componentes/Comunes';
import { IconoGorro, IconoLibro, IconoMatricula, IconoReloj, IconoTexto, IconoUsuarios } from '../componentes/Iconos';
import { ESTADOS_CURSO, fecha } from '../utilidades';

function Cifra({ valor, etiqueta, icono: Icono, tono }) {
  return (
    <div className="tarjeta cifra">
      <div className={`cifra-icono ${tono}`}><Icono /></div>
      <div><div className="cifra-valor">{valor}</div><div className="cifra-etiqueta">{etiqueta}</div></div>
    </div>
  );
}

export default function Resumen() {
  const { usuario, tiene } = useAuth();
  const { datos, cargando, error } = useConsulta('/resumen');
  const global = tiene('CURSOS_PUBLICAR');

  if (cargando) return <Cargando />;
  if (error) return <Vacio texto={error} />;

  return (
    <>
      <div className="encabezado">
        <div>
          <h1>Hola, {usuario.nombre.split(' ')[0]}</h1>
          <p>{global ? 'Este es el estado general de la plataforma.' : 'Este es el estado de tus cursos.'}</p>
        </div>
        {tiene('CURSOS_CREAR') && <Link className="boton" to="/cursos/nuevo">Crear curso</Link>}
      </div>

      <div className="rejilla rejilla-4">
        <Cifra valor={datos.cursosPublicados} etiqueta="Cursos publicados" icono={IconoLibro} tono="coral" />
        <Cifra valor={datos.cursosBorrador} etiqueta="Cursos en borrador" icono={IconoTexto} tono="sol" />
        <Cifra valor={datos.cursosEnRevision} etiqueta="En revisión" icono={IconoReloj} tono="ciruela" />
        <Cifra valor={datos.matriculas} etiqueta="Matrículas activas" icono={IconoMatricula} tono="mar" />
        {global && <>
          <Cifra valor={datos.estudiantes} etiqueta="Estudiantes" icono={IconoGorro} tono="hoja" />
          <Cifra valor={datos.instructores} etiqueta="Instructores" icono={IconoUsuarios} tono="coral" />
        </>}
      </div>

      <div className="tarjeta" style={{ marginTop: 22 }}>
        <div className="tarjeta-cuerpo"><h2>Cursos recientes</h2></div>
        {datos.cursosRecientes.length === 0 ? <Vacio texto="Aún no hay cursos." /> : (
          <div className="tabla-envoltura">
            <table className="datos">
              <thead><tr><th>Curso</th><th>Instructor</th><th>Estado</th><th className="centro">Matrículas</th><th>Creado</th></tr></thead>
              <tbody>
                {datos.cursosRecientes.map((c) => (
                  <tr key={c.id}>
                    <td className="celda-principal"><Link to={`/cursos/${c.id}`}><strong>{c.titulo}</strong></Link><span>{c.categoria}</span></td>
                    <td>{c.instructor}</td>
                    <td><Insignia valor={c.estado} texto={ESTADOS_CURSO[c.estado]} /></td>
                    <td className="centro">{c.matriculas}</td>
                    <td>{fecha(c.creadoEn)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
