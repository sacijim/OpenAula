USE biblioteca;
SELECT id, titulo, precio FROM libros WHERE id IN (6, 7);

-- Todo o nada: dos cambios que deben ocurrir juntos
START TRANSACTION;
UPDATE libros SET precio = precio - 5 WHERE id = 6;
UPDATE libros SET precio = precio + 5 WHERE id = 7;
SELECT id, titulo, precio FROM libros WHERE id IN (6, 7);
-- Algo salió mal: se deshace todo lo hecho desde START TRANSACTION
ROLLBACK;

SELECT id, titulo, precio FROM libros WHERE id IN (6, 7);
