-- =============================================================
-- OpenAula - Plataforma educativa
-- Script 01: creación de la base de datos y sus tablas (MySQL 8)
-- =============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS openaula
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE openaula;

-- -------------------------------------------------------------
-- Seguridad: roles, permisos y usuarios
-- -------------------------------------------------------------
CREATE TABLE roles (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  nombre      VARCHAR(30)  NOT NULL,
  descripcion VARCHAR(150) NULL,
  CONSTRAINT pk_roles PRIMARY KEY (id),
  CONSTRAINT uq_roles_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE permisos (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  codigo      VARCHAR(50)  NOT NULL,
  descripcion VARCHAR(150) NOT NULL,
  CONSTRAINT pk_permisos PRIMARY KEY (id),
  CONSTRAINT uq_permisos_codigo UNIQUE (codigo)
) ENGINE = InnoDB;

-- Tabla intermedia (relación muchos a muchos entre roles y permisos)
CREATE TABLE rol_permisos (
  rol_id     BIGINT NOT NULL,
  permiso_id BIGINT NOT NULL,
  CONSTRAINT pk_rol_permisos PRIMARY KEY (rol_id, permiso_id),
  CONSTRAINT fk_rp_rol     FOREIGN KEY (rol_id)     REFERENCES roles (id)    ON DELETE CASCADE,
  CONSTRAINT fk_rp_permiso FOREIGN KEY (permiso_id) REFERENCES permisos (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE usuarios (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  email         VARCHAR(150) NOT NULL,
  nombre        VARCHAR(120) NOT NULL,
  avatar_url    VARCHAR(500) NULL,
  proveedor     VARCHAR(20)  NULL,
  proveedor_id  VARCHAR(150) NULL,
  rol_id        BIGINT       NOT NULL,
  activo        BOOLEAN      NOT NULL DEFAULT TRUE,
  creado_en     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ultimo_acceso DATETIME     NULL,
  CONSTRAINT pk_usuarios PRIMARY KEY (id),
  CONSTRAINT uq_usuarios_email UNIQUE (email),
  CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id),
  CONSTRAINT ck_usuarios_proveedor CHECK (proveedor IN ('GOOGLE', 'MICROSOFT'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Académico: categorías, cursos y su contenido
-- -------------------------------------------------------------
CREATE TABLE categorias (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  nombre      VARCHAR(80)  NOT NULL,
  descripcion VARCHAR(255) NULL,
  CONSTRAINT pk_categorias PRIMARY KEY (id),
  CONSTRAINT uq_categorias_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE cursos (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  titulo           VARCHAR(150)  NOT NULL,
  descripcion      TEXT          NULL,
  objetivos        TEXT          NULL,
  requisitos       TEXT          NULL,
  publico_objetivo TEXT          NULL,
  nivel            VARCHAR(20)   NOT NULL DEFAULT 'PRINCIPIANTE',
  duracion_min     INT           NOT NULL DEFAULT 0,
  imagen_url       VARCHAR(500)  NULL,
  video_url        VARCHAR(500)  NULL,
  idioma           VARCHAR(10)   NOT NULL DEFAULT 'es',
  estado           VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR',
  destacado        BOOLEAN       NOT NULL DEFAULT FALSE,
  etiquetas        VARCHAR(255)  NULL,
  disponible_hasta DATE          NULL,
  portada_archivo  VARCHAR(255)  NULL,
  -- 0 = curso gratuito; si es mayor, el estudiante paga con Mercado Pago antes de matricularse
  precio           DECIMAL(8,2)  NOT NULL DEFAULT 0,
  categoria_id     BIGINT        NOT NULL,
  instructor_id    BIGINT        NOT NULL,
  creado_en        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  publicado_en     DATETIME      NULL,
  CONSTRAINT pk_cursos PRIMARY KEY (id),
  CONSTRAINT fk_cursos_categoria  FOREIGN KEY (categoria_id)  REFERENCES categorias (id),
  CONSTRAINT fk_cursos_instructor FOREIGN KEY (instructor_id) REFERENCES usuarios (id),
  CONSTRAINT ck_cursos_nivel  CHECK (nivel IN ('PRINCIPIANTE', 'INTERMEDIO', 'AVANZADO')),
  CONSTRAINT ck_cursos_estado CHECK (estado IN ('BORRADOR', 'EN_REVISION', 'PUBLICADO', 'ARCHIVADO')),
  CONSTRAINT ck_cursos_duracion CHECK (duracion_min >= 0),
  CONSTRAINT ck_cursos_precio CHECK (precio >= 0)
) ENGINE = InnoDB;

CREATE INDEX ix_cursos_estado ON cursos (estado);

-- Instructores adicionales de un curso (el responsable principal está en cursos.instructor_id)
CREATE TABLE curso_instructores (
  curso_id   BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  CONSTRAINT pk_curso_instructores PRIMARY KEY (curso_id, usuario_id),
  CONSTRAINT fk_ci_curso   FOREIGN KEY (curso_id)   REFERENCES cursos (id)   ON DELETE CASCADE,
  CONSTRAINT fk_ci_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE secciones (
  id       BIGINT       NOT NULL AUTO_INCREMENT,
  curso_id BIGINT       NOT NULL,
  titulo   VARCHAR(150) NOT NULL,
  orden    INT          NOT NULL DEFAULT 1,
  CONSTRAINT pk_secciones PRIMARY KEY (id),
  CONSTRAINT fk_secciones_curso FOREIGN KEY (curso_id) REFERENCES cursos (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE lecciones (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  seccion_id   BIGINT       NOT NULL,
  titulo       VARCHAR(150) NOT NULL,
  tipo         VARCHAR(20)  NOT NULL DEFAULT 'LECTURA',
  duracion_min INT          NOT NULL DEFAULT 0,
  descripcion  VARCHAR(500) NULL,
  contenido    TEXT         NULL,
  url_recurso  VARCHAR(500) NULL,
  orden        INT          NOT NULL DEFAULT 1,
  CONSTRAINT pk_lecciones PRIMARY KEY (id),
  CONSTRAINT fk_lecciones_seccion FOREIGN KEY (seccion_id) REFERENCES secciones (id) ON DELETE CASCADE,
  CONSTRAINT ck_lecciones_tipo CHECK (tipo IN ('VIDEO', 'LECTURA', 'DOCUMENTO', 'ENLACE', 'PRACTICA')),
  CONSTRAINT ck_lecciones_duracion CHECK (duracion_min >= 0)
) ENGINE = InnoDB;

CREATE TABLE materiales (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  leccion_id       BIGINT       NOT NULL,
  nombre           VARCHAR(150) NOT NULL,
  descripcion      VARCHAR(255) NULL,
  tipo             VARCHAR(20)  NOT NULL,
  url              VARCHAR(500) NULL,
  archivo_ruta     VARCHAR(255) NULL,
  archivo_nombre   VARCHAR(255) NULL,
  archivo_tipo     VARCHAR(100) NULL,
  permitir_descarga BOOLEAN     NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_materiales PRIMARY KEY (id),
  CONSTRAINT fk_materiales_leccion FOREIGN KEY (leccion_id) REFERENCES lecciones (id) ON DELETE CASCADE,
  CONSTRAINT ck_materiales_tipo CHECK (tipo IN ('ARCHIVO', 'ENLACE'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Matrículas y avance del estudiante
-- -------------------------------------------------------------
CREATE TABLE matriculas (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  curso_id      BIGINT      NOT NULL,
  estudiante_id BIGINT      NOT NULL,
  fecha         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado        VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
  CONSTRAINT pk_matriculas PRIMARY KEY (id),
  CONSTRAINT uq_matriculas UNIQUE (curso_id, estudiante_id),
  CONSTRAINT fk_matriculas_curso      FOREIGN KEY (curso_id)      REFERENCES cursos (id)   ON DELETE CASCADE,
  CONSTRAINT fk_matriculas_estudiante FOREIGN KEY (estudiante_id) REFERENCES usuarios (id),
  CONSTRAINT ck_matriculas_estado CHECK (estado IN ('ACTIVA', 'COMPLETADA', 'ANULADA'))
) ENGINE = InnoDB;

CREATE TABLE lecciones_completadas (
  matricula_id BIGINT   NOT NULL,
  leccion_id   BIGINT   NOT NULL,
  fecha        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_lecciones_completadas PRIMARY KEY (matricula_id, leccion_id),
  CONSTRAINT fk_lc_matricula FOREIGN KEY (matricula_id) REFERENCES matriculas (id) ON DELETE CASCADE,
  CONSTRAINT fk_lc_leccion   FOREIGN KEY (leccion_id)   REFERENCES lecciones (id)  ON DELETE CASCADE
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Evaluaciones
-- -------------------------------------------------------------
CREATE TABLE evaluaciones (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  curso_id          BIGINT       NOT NULL,
  leccion_id        BIGINT       NULL,
  titulo            VARCHAR(150) NOT NULL,
  instrucciones     TEXT         NULL,
  minimo_aprobar    INT          NOT NULL DEFAULT 70,
  tiempo_limite_min INT          NULL,
  intentos_max      INT          NULL,
  orden_aleatorio   BOOLEAN      NOT NULL DEFAULT FALSE,
  estado            VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
  CONSTRAINT pk_evaluaciones PRIMARY KEY (id),
  CONSTRAINT fk_evaluaciones_curso   FOREIGN KEY (curso_id)   REFERENCES cursos (id)    ON DELETE CASCADE,
  CONSTRAINT fk_evaluaciones_leccion FOREIGN KEY (leccion_id) REFERENCES lecciones (id) ON DELETE SET NULL,
  CONSTRAINT ck_evaluaciones_minimo CHECK (minimo_aprobar BETWEEN 0 AND 100),
  CONSTRAINT ck_evaluaciones_estado CHECK (estado IN ('BORRADOR', 'PUBLICADA'))
) ENGINE = InnoDB;

CREATE TABLE preguntas (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  evaluacion_id     BIGINT       NOT NULL,
  tipo              VARCHAR(25)  NOT NULL,
  enunciado         TEXT         NOT NULL,
  puntaje           DECIMAL(6,2) NOT NULL DEFAULT 1,
  orden             INT          NOT NULL DEFAULT 1,
  respuesta_esperada VARCHAR(255) NULL,
  CONSTRAINT pk_preguntas PRIMARY KEY (id),
  CONSTRAINT fk_preguntas_evaluacion FOREIGN KEY (evaluacion_id) REFERENCES evaluaciones (id) ON DELETE CASCADE,
  CONSTRAINT ck_preguntas_tipo CHECK (tipo IN ('OPCION_MULTIPLE', 'VERDADERO_FALSO', 'RESPUESTA_CORTA', 'ENSAYO')),
  CONSTRAINT ck_preguntas_puntaje CHECK (puntaje > 0)
) ENGINE = InnoDB;

CREATE TABLE opciones (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  pregunta_id BIGINT       NOT NULL,
  texto       VARCHAR(500) NOT NULL,
  correcta    BOOLEAN      NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_opciones PRIMARY KEY (id),
  CONSTRAINT fk_opciones_pregunta FOREIGN KEY (pregunta_id) REFERENCES preguntas (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE intentos (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  evaluacion_id BIGINT       NOT NULL,
  estudiante_id BIGINT       NOT NULL,
  inicio        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fin           DATETIME     NULL,
  puntaje       DECIMAL(8,2) NULL,
  porcentaje    DECIMAL(5,2) NULL,
  aprobado      BOOLEAN      NULL,
  estado        VARCHAR(20)  NOT NULL DEFAULT 'EN_CURSO',
  CONSTRAINT pk_intentos PRIMARY KEY (id),
  CONSTRAINT fk_intentos_evaluacion FOREIGN KEY (evaluacion_id) REFERENCES evaluaciones (id) ON DELETE CASCADE,
  CONSTRAINT fk_intentos_estudiante FOREIGN KEY (estudiante_id) REFERENCES usuarios (id),
  CONSTRAINT ck_intentos_estado CHECK (estado IN ('EN_CURSO', 'POR_CALIFICAR', 'CALIFICADO'))
) ENGINE = InnoDB;

CREATE TABLE respuestas (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  intento_id       BIGINT       NOT NULL,
  pregunta_id      BIGINT       NOT NULL,
  opcion_id        BIGINT       NULL,
  texto            TEXT         NULL,
  puntaje_obtenido DECIMAL(6,2) NULL,
  calificada       BOOLEAN      NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_respuestas PRIMARY KEY (id),
  CONSTRAINT uq_respuestas UNIQUE (intento_id, pregunta_id),
  CONSTRAINT fk_respuestas_intento  FOREIGN KEY (intento_id)  REFERENCES intentos (id)  ON DELETE CASCADE,
  CONSTRAINT fk_respuestas_pregunta FOREIGN KEY (pregunta_id) REFERENCES preguntas (id) ON DELETE CASCADE,
  CONSTRAINT fk_respuestas_opcion   FOREIGN KEY (opcion_id)   REFERENCES opciones (id)  ON DELETE SET NULL
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Comunicación
-- -------------------------------------------------------------
CREATE TABLE anuncios (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  curso_id  BIGINT       NOT NULL,
  autor_id  BIGINT       NOT NULL,
  titulo    VARCHAR(150) NOT NULL,
  contenido TEXT         NOT NULL,
  fecha     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_anuncios PRIMARY KEY (id),
  CONSTRAINT fk_anuncios_curso FOREIGN KEY (curso_id) REFERENCES cursos (id) ON DELETE CASCADE,
  CONSTRAINT fk_anuncios_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE = InnoDB;

-- Avisos personales que aparecen en la campana de la barra superior
CREATE TABLE notificaciones (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT       NOT NULL,
  tipo       VARCHAR(30)  NOT NULL,
  titulo     VARCHAR(150) NOT NULL,
  mensaje    VARCHAR(255) NOT NULL,
  enlace     VARCHAR(255) NULL,
  leida      BOOLEAN      NOT NULL DEFAULT FALSE,
  creada_en  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_notificaciones PRIMARY KEY (id),
  CONSTRAINT fk_notificaciones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
  CONSTRAINT ck_notificaciones_tipo CHECK (tipo IN ('ANUNCIO', 'CALIFICACION', 'MATRICULA', 'REVISION',
                                                    'PUBLICACION', 'CERTIFICADO', 'ASIGNACION', 'POR_CALIFICAR', 'PAGO'))
) ENGINE = InnoDB;

CREATE INDEX ix_notificaciones_usuario ON notificaciones (usuario_id, leida, creada_en);

-- -------------------------------------------------------------
-- Pagos de cursos con Mercado Pago (Checkout Pro)
CREATE TABLE pagos (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  curso_id        BIGINT       NOT NULL,
  estudiante_id   BIGINT       NOT NULL,
  monto           DECIMAL(8,2) NOT NULL,
  moneda          VARCHAR(3)   NOT NULL DEFAULT 'PEN',
  estado          VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
  preferencia_id  VARCHAR(100) NULL,
  pago_externo_id VARCHAR(40)  NULL,
  detalle         VARCHAR(60)  NULL,
  creado_en       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en  DATETIME     NULL,
  CONSTRAINT pk_pagos PRIMARY KEY (id),
  CONSTRAINT fk_pagos_curso      FOREIGN KEY (curso_id)      REFERENCES cursos (id)   ON DELETE CASCADE,
  CONSTRAINT fk_pagos_estudiante FOREIGN KEY (estudiante_id) REFERENCES usuarios (id),
  CONSTRAINT uq_pagos_externo UNIQUE (pago_externo_id),
  CONSTRAINT ck_pagos_estado CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')),
  CONSTRAINT ck_pagos_monto CHECK (monto > 0)
) ENGINE = InnoDB;

CREATE INDEX ix_pagos_estudiante ON pagos (estudiante_id, curso_id, estado);

-- -------------------------------------------------------------
-- Certificados
-- -------------------------------------------------------------
CREATE TABLE certificados (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  codigo        VARCHAR(20)  NOT NULL,
  curso_id      BIGINT       NOT NULL,
  estudiante_id BIGINT       NOT NULL,
  emitido_en    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  manual        BOOLEAN      NOT NULL DEFAULT FALSE,
  revocado      BOOLEAN      NOT NULL DEFAULT FALSE,
  revocado_en   DATETIME     NULL,
  motivo        VARCHAR(255) NULL,
  CONSTRAINT pk_certificados PRIMARY KEY (id),
  CONSTRAINT uq_certificados_codigo UNIQUE (codigo),
  CONSTRAINT uq_certificados UNIQUE (curso_id, estudiante_id),
  CONSTRAINT fk_certificados_curso      FOREIGN KEY (curso_id)      REFERENCES cursos (id)   ON DELETE CASCADE,
  CONSTRAINT fk_certificados_estudiante FOREIGN KEY (estudiante_id) REFERENCES usuarios (id)
) ENGINE = InnoDB;
