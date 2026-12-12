-- =============================================================
-- OpenAula - Script 02: datos iniciales obligatorios
-- Roles, permisos y categorías base
-- =============================================================
USE openaula;

SET NAMES utf8mb4;

INSERT INTO roles (id, nombre, descripcion) VALUES
  (1, 'ADMINISTRADOR', 'Gestiona toda la plataforma'),
  (2, 'INSTRUCTOR',    'Crea y dicta cursos'),
  (3, 'ESTUDIANTE',    'Se matricula y aprende');

INSERT INTO permisos (id, codigo, descripcion) VALUES
  (1, 'USUARIOS_VER',            'Consultar usuarios'),
  (2, 'USUARIOS_GESTIONAR',      'Crear, editar y cambiar el rol de usuarios'),
  (3, 'CURSOS_VER',              'Consultar cursos'),
  (4, 'CURSOS_CREAR',            'Crear y editar cursos propios'),
  (5, 'CURSOS_PUBLICAR',         'Publicar, archivar y destacar cursos'),
  (6, 'EVALUACIONES_GESTIONAR',  'Crear y calificar evaluaciones'),
  (7, 'MATRICULAS_GESTIONAR',    'Administrar matrículas'),
  (8, 'REPORTES_VER',            'Consultar reportes y estadísticas'),
  (9, 'CONFIGURACION_GESTIONAR', 'Administrar categorías, roles y permisos'),
  (10, 'CERTIFICADOS_GESTIONAR', 'Emitir y revocar certificados');

-- Administrador: todos los permisos
INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT 1, id FROM permisos;

-- Instructor
INSERT INTO rol_permisos (rol_id, permiso_id) VALUES
  (2, 1), (2, 3), (2, 4), (2, 6), (2, 8);

-- Estudiante
INSERT INTO rol_permisos (rol_id, permiso_id) VALUES
  (3, 3);

INSERT INTO categorias (nombre, descripcion) VALUES
  ('Programación',   'Lenguajes, lógica y desarrollo de software'),
  ('Base de datos',  'Diseño, consultas y administración de datos'),
  ('Redes',          'Comunicación entre equipos e Internet'),
  ('Investigación',  'Metodología y redacción científica');
