USE biblioteca;
-- Un libro cuyo autor (id 99) no existe: la clave foránea lo impide
INSERT INTO libros (titulo, paginas, autor_id) VALUES ('Libro sin autor', 120, 99);
-- Un libro con 0 páginas: la restricción CHECK lo impide
INSERT INTO autores (nombre) VALUES ('Autor de prueba');
INSERT INTO libros (titulo, paginas, autor_id) VALUES ('Libro vacío', 0, LAST_INSERT_ID());
