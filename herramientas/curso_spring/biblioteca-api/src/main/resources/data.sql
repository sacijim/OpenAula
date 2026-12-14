-- INSERT IGNORE: si el dato ya existe (misma clave), no lo repite al reiniciar la aplicación.
INSERT IGNORE INTO autores (id, nombre, pais) VALUES
  (1, 'Gabriel García Márquez', 'Colombia'),
  (2, 'Isabel Allende', 'Chile'),
  (3, 'Jorge Luis Borges', 'Argentina');

INSERT IGNORE INTO libros (id, titulo, isbn, anio, ejemplares, autor_id) VALUES
  (1, 'Cien años de soledad', '9780307474728', 1967, 3, 1),
  (2, 'El amor en los tiempos del cólera', '9780307387264', 1985, 2, 1),
  (3, 'La casa de los espíritus', '9781501117015', 1982, 1, 2),
  (4, 'Ficciones', '9780802130303', 1944, 2, 3);
