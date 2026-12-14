USE biblioteca;
-- LEFT JOIN conserva todos los autores, aunque no tengan libros
SELECT a.nombre, COUNT(l.id) AS libros
FROM autores a
LEFT JOIN libros l ON l.autor_id = a.id
GROUP BY a.id, a.nombre
ORDER BY libros DESC, a.nombre;

-- Libros que nunca se prestaron: el lado derecho queda en NULL
SELECT l.titulo
FROM libros l
LEFT JOIN prestamos p ON p.libro_id = l.id
WHERE p.id IS NULL;

-- Préstamos pendientes de devolución, con días transcurridos al 1 de mayo
SELECT s.nombre, l.titulo, DATEDIFF('2026-05-01', p.salida) AS dias
FROM prestamos p
JOIN socios s ON s.id = p.socio_id
JOIN libros l ON l.id = p.libro_id
WHERE p.devolucion IS NULL;
