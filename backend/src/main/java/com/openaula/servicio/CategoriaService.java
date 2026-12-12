package com.openaula.servicio;

import com.openaula.dto.CategoriaDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Categoria;
import com.openaula.repositorio.CategoriaRepository;
import com.openaula.repositorio.CursoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final CursoRepository cursos;

    public CategoriaService(CategoriaRepository categorias, CursoRepository cursos) {
        this.categorias = categorias;
        this.cursos = cursos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto.Respuesta> listar() {
        return categorias.findAllByOrderByNombreAsc().stream().map(CategoriaDto.Respuesta::de).toList();
    }

    public CategoriaDto.Respuesta crear(CategoriaDto.Solicitud s) {
        String nombre = s.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(Textos.limpio(s.descripcion()));
        return CategoriaDto.Respuesta.de(categorias.save(c));
    }

    public CategoriaDto.Respuesta actualizar(Long id, CategoriaDto.Solicitud s) {
        Categoria c = obtener(id);
        String nombre = s.nombre().trim();
        if (categorias.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        c.setNombre(nombre);
        c.setDescripcion(Textos.limpio(s.descripcion()));
        return CategoriaDto.Respuesta.de(c);
    }

    public void eliminar(Long id) {
        Categoria c = obtener(id);
        if (cursos.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: hay cursos en esta categoría");
        }
        categorias.delete(c);
    }

    Categoria obtener(Long id) {
        return categorias.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
    }
}
