USE biblioteca;
-- Cada libro con el nombre de su autor
SELECT l.titulo, a.nombre AS autor
FROM libros l
INNER JOIN autores a ON a.id = l.autor_id
ORDER BY a.nombre, l.titulo;

-- Tres tablas: quién se llevó qué libro y cuándo
SELECT s.nombre AS socio, l.titulo, p.salida, p.devolucion
FROM prestamos p
JOIN socios s ON s.id = p.socio_id
JOIN libros l ON l.id = p.libro_id
ORDER BY p.salida;
