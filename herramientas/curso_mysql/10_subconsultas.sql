USE biblioteca;
-- Libros más caros que el promedio
SELECT titulo, precio
FROM libros
WHERE precio > (SELECT AVG(precio) FROM libros)
ORDER BY precio DESC;

-- Autores con algún libro prestado alguna vez (IN con subconsulta)
SELECT nombre FROM autores
WHERE id IN (SELECT l.autor_id FROM libros l JOIN prestamos p ON p.libro_id = l.id);

-- EXISTS: socios que tienen un préstamo sin devolver
SELECT s.nombre FROM socios s
WHERE EXISTS (SELECT 1 FROM prestamos p WHERE p.socio_id = s.id AND p.devolucion IS NULL);
