USE biblioteca;
-- Se borra el autor de prueba de la lección anterior. Los INSERT que fallaron también gastaron números
-- de AUTO_INCREMENT; con las tablas vacías se reinician para que los id empiecen en 1.
DELETE FROM autores;
ALTER TABLE autores AUTO_INCREMENT = 1;
ALTER TABLE libros AUTO_INCREMENT = 1;

INSERT INTO autores (nombre, pais) VALUES
  ('Gabriel García Márquez', 'Colombia'),
  ('Isabel Allende', 'Chile'),
  ('Julio Cortázar', 'Argentina'),
  ('Rosa Montero', 'España'),
  ('Ana María Matute', 'España'),
  ('Autor anónimo', NULL);

INSERT INTO libros (titulo, anio, paginas, precio, autor_id) VALUES
  ('Cien años de soledad', 1967, 471, 59.90, 1),
  ('El amor en los tiempos del cólera', 1985, 368, 49.90, 1),
  ('Crónica de una muerte anunciada', 1981, 122, 29.90, 1),
  ('La casa de los espíritus', 1982, 448, 54.50, 2),
  ('Paula', 1994, 368, 45.00, 2),
  ('Rayuela', 1963, 600, 62.00, 3),
  ('Bestiario', 1951, 160, 32.00, 3),
  ('La ridícula idea de no volver a verte', 2013, 240, 39.90, 4),
  ('Olvidado rey Gudú', 1996, 880, 79.00, 5);

INSERT INTO socios (nombre, correo, alta) VALUES
  ('Lucía Ramos', 'lucia@correo.test', '2026-01-10'),
  ('Mateo Silva', 'mateo@correo.test', '2026-02-03'),
  ('Valeria Paz', 'valeria@correo.test', '2026-02-20'),
  ('Tomás Rojas', 'tomas@correo.test', '2026-03-15');

INSERT INTO prestamos (libro_id, socio_id, salida, devolucion) VALUES
  (1, 1, '2026-03-01', '2026-03-12'),
  (6, 1, '2026-03-15', NULL),
  (4, 2, '2026-03-02', '2026-03-20'),
  (1, 3, '2026-03-18', '2026-04-01'),
  (8, 3, '2026-04-02', NULL),
  (3, 2, '2026-04-05', '2026-04-09');

SELECT (SELECT COUNT(*) FROM autores) AS autores, (SELECT COUNT(*) FROM libros) AS libros,
       (SELECT COUNT(*) FROM socios) AS socios, (SELECT COUNT(*) FROM prestamos) AS prestamos;
