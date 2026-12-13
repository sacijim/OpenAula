import { Link } from 'react-router-dom';
import { API_URL } from '../api/cliente';
import { Cargando, Vacio, useConsulta } from '../componentes/Comunes';
import Constancia from '../componentes/Constancia';
import { PortadaCurso } from '../componentes/Portada';
import { Trayecto, colorLinea } from '../componentes/Trayecto';
import { plural, portadaDe } from '../utilidades';
import { TarjetaCurso } from './Catalogo';

/** Curso a medio hacer, en grande: es lo que el estudiante viene a buscar. */
function Continuar({ matricula: { curso, progreso } }) {
  const imagen = portadaDe(curso, API_URL);
  return (
    <section className="tarjeta continuar">
      <div className="curso-portada">{imagen ? <img src={imagen} alt="" /> : <PortadaCurso curso={curso} />}</div>
      <div className="continuar-cuerpo">
        <span className="curso-categoria">{curso.categoria}</span>
        <h2><Link to={`/aula/${curso.id}`}>{curso.titulo}</Link></h2>
        <p className="tenue">Por {curso.instructor} · {plural(curso.lecciones, 'lección', 'lecciones')}</p>
        <Trayecto progreso={progreso} lecciones={curso.lecciones} color={colorLinea(curso.categoriaId)} />
        <span className="pequeno">{progreso} % completado</span>
        <div><Link className="boton" to={`/aula/${curso.id}`}>Continuar</Link></div>
      </div>
    </section>
  );
}

export default function MisCursos() {
  const { datos, cargando, error } = useConsulta('/matriculas/mias');
  const enMarcha = datos?.find((m) => m.progreso > 0 && m.progreso < 100);
  const resto = datos?.filter((m) => m !== enMarcha) ?? [];
  return (
    <>
      <div className="encabezado">
        <div><h1>Mis cursos</h1><p>Continúa donde te quedaste.</p></div>
        <Link className="boton boton-secundario" to="/catalogo">Explorar catálogo</Link>
      </div>
      <Constancia />
      {cargando ? <Cargando /> : error ? <Vacio texto={error} /> : datos.length === 0 ? (
        <div className="tarjeta"><Vacio texto="Aún no estás matriculado en ningún curso."><p><Link to="/catalogo">Ver el catálogo</Link></p></Vacio></div>
      ) : (
        <>
          {enMarcha && <Continuar matricula={enMarcha} />}
          <div className="rejilla rejilla-3">
            {resto.map((m) => (
              <TarjetaCurso key={m.matriculaId} curso={m.curso} destino={`/aula/${m.curso.id}`} conLinea={false} pie={<>
                <Trayecto progreso={m.progreso} lecciones={m.curso.lecciones} color={colorLinea(m.curso.categoriaId)} />
                <div className="acciones" style={{ justifyContent: 'space-between', marginTop: 10 }}>
                  <span className="pequeno tenue">{m.progreso} % completado</span>
                  <Link className="boton boton-pequeno" to={`/aula/${m.curso.id}`}>{m.progreso >= 100 ? 'Repasar' : m.progreso ? 'Continuar' : 'Empezar'}</Link>
                </div>
              </>} />
            ))}
          </div>
        </>
      )}
    </>
  );
}
