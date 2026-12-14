USE biblioteca;
-- Subir 10 % el precio de los libros de García Márquez (autor 1)
UPDATE libros SET precio = ROUND(precio * 1.10, 2) WHERE autor_id = 1;
SELECT ROW_COUNT() AS filas_modificadas;
SELECT titulo, precio FROM libros WHERE autor_id = 1;

-- Registrar la devolución de Rayuela (préstamo 2)
UPDATE prestamos SET devolucion = '2026-04-10' WHERE id = 2;

-- Borrar un socio que nunca pidió libros
DELETE FROM socios WHERE id = 4;
SELECT ROW_COUNT() AS filas_borradas;
SELECT id, nombre FROM socios;
