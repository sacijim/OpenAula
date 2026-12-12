package com.openaula.dto;

import java.util.List;

/** Cifras del panel principal. Para un instructor, solo cuentan sus propios cursos. */
public record ResumenDto(long usuarios, long estudiantes, long instructores, long cursosPublicados,
                         long cursosBorrador, long cursosEnRevision, long matriculas,
                         List<CursoDto.Respuesta> cursosRecientes) {
}
