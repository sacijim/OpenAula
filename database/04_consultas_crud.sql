-- =============================================================
-- OpenAula - Script 04: ejemplos de consultas CRUD (Semana 02)
-- Ejecutar después de 03_datos_demo.sql
-- =============================================================
USE openaula;

SET NAMES utf8mb4;

-- CREATE: registrar una nueva categoría
INSERT INTO categorias (nombre, descripcion)
VALUES ('Diseño web', 'HTML, CSS y experiencia de usuario');

-- READ: cursos publicados con su categoría e instructor
SELECT c.id, c.titulo, cat.nombre AS categoria, u.nombre AS instructor, c.estado
FROM cursos c
JOIN categorias cat ON cat.id = c.categoria_id
JOIN usuarios u     ON u.id = c.instructor_id
WHERE c.estado = 'PUBLICADO'
ORDER BY c.titulo;

-- READ: cantidad de estudiantes por curso
SELECT c.titulo, COUNT(m.id) AS estudiantes
FROM cursos c
LEFT JOIN matriculas m ON m.curso_id = c.id AND m.estado <> 'ANULADA'
GROUP BY c.id, c.titulo
ORDER BY estudiantes DESC;

-- READ: permisos del rol INSTRUCTOR (relación muchos a muchos)
SELECT r.nombre AS rol, p.codigo AS permiso
FROM roles r
JOIN rol_permisos rp ON rp.rol_id = r.id
JOIN permisos p      ON p.id = rp.permiso_id
WHERE r.nombre = 'INSTRUCTOR'
ORDER BY p.codigo;

-- UPDATE: cambiar la duración de un curso (siempre con WHERE)
UPDATE cursos SET duracion_min = 320 WHERE id = 1;

-- DELETE: eliminar la categoría creada al inicio (siempre con WHERE)
DELETE FROM categorias WHERE nombre = 'Diseño web';

-- Comprobación: la restricción CHECK impide un estado inválido
-- (esta instrucción debe fallar con el error 3819)
-- UPDATE cursos SET estado = 'CERRADO' WHERE id = 1;
