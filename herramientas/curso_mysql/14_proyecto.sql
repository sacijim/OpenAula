-- Proyecto final: base de datos de una academia con cursos, alumnos, matrículas y notas
DROP DATABASE IF EXISTS academia;
CREATE DATABASE academia CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE academia;

CREATE TABLE cursos (
  id       INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre   VARCHAR(80)  NOT NULL,
  creditos TINYINT      NOT NULL CHECK (creditos BETWEEN 1 AND 6)
);
CREATE TABLE alumnos (
  id      INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre  VARCHAR(100) NOT NULL,
  correo  VARCHAR(120) NOT NULL UNIQUE
);
CREATE TABLE matriculas (
  alumno_id INT          NOT NULL,
  curso_id  INT          NOT NULL,
  nota      DECIMAL(4,2) NULL CHECK (nota BETWEEN 0 AND 20),
  PRIMARY KEY (alumno_id, curso_id),
  FOREIGN KEY (alumno_id) REFERENCES alumnos (id),
  FOREIGN KEY (curso_id)  REFERENCES cursos (id)
);

INSERT INTO cursos (nombre, creditos) VALUES ('Bases de datos', 4), ('Programación', 5), ('Redes', 3);
INSERT INTO alumnos (nombre, correo) VALUES
  ('Ana', 'ana@academia.test'), ('Bruno', 'bruno@academia.test'),
  ('Carla', 'carla@academia.test'), ('Diego', 'diego@academia.test');
INSERT INTO matriculas VALUES (1, 1, 17), (1, 2, 14), (2, 1, 9), (2, 3, 12), (3, 1, 19), (3, 2, NULL), (4, 2, 11);

-- 1. Promedio, mejor nota y aprobados (11 o más) por curso
SELECT c.nombre, COUNT(m.alumno_id) AS matriculados, ROUND(AVG(m.nota), 2) AS promedio,
       MAX(m.nota) AS mejor, SUM(m.nota >= 11) AS aprobados
FROM cursos c LEFT JOIN matriculas m ON m.curso_id = c.id
GROUP BY c.id, c.nombre ORDER BY promedio DESC;

-- 2. Créditos aprobados por alumno
SELECT a.nombre, COALESCE(SUM(CASE WHEN m.nota >= 11 THEN c.creditos END), 0) AS creditos_aprobados
FROM alumnos a
LEFT JOIN matriculas m ON m.alumno_id = a.id
LEFT JOIN cursos c ON c.id = m.curso_id
GROUP BY a.id, a.nombre ORDER BY creditos_aprobados DESC;

-- 3. Notas pendientes de registrar
SELECT a.nombre, c.nombre AS curso
FROM matriculas m JOIN alumnos a ON a.id = m.alumno_id JOIN cursos c ON c.id = m.curso_id
WHERE m.nota IS NULL;
