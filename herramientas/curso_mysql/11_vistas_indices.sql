USE biblioteca;
-- Una vista guarda una consulta con nombre
CREATE VIEW v_catalogo AS
SELECT l.id, l.titulo, a.nombre AS autor, l.anio, l.precio
FROM libros l JOIN autores a ON a.id = l.autor_id;

SELECT titulo, autor FROM v_catalogo WHERE anio > 1990;

-- Sin índice, buscar por título recorre toda la tabla (type = ALL)
EXPLAIN SELECT * FROM libros WHERE titulo = 'Rayuela';

CREATE INDEX ix_libros_titulo ON libros (titulo);

-- Con el índice, MySQL va directo a la fila (type = ref)
EXPLAIN SELECT * FROM libros WHERE titulo = 'Rayuela';
