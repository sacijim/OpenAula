-- =============================================================
-- OpenAula: cursos de pago (para una base de datos creada antes de esta versión).
-- En una instalación nueva no hace falta: 01_schema.sql ya incluye estos cambios.
-- =============================================================
SET NAMES utf8mb4;

ALTER TABLE cursos ADD COLUMN precio DECIMAL(8,2) NOT NULL DEFAULT 0 AFTER portada_archivo,
                   ADD CONSTRAINT ck_cursos_precio CHECK (precio >= 0);

ALTER TABLE notificaciones DROP CHECK ck_notificaciones_tipo;
ALTER TABLE notificaciones ADD CONSTRAINT ck_notificaciones_tipo CHECK (tipo IN ('ANUNCIO', 'CALIFICACION',
  'MATRICULA', 'REVISION', 'PUBLICACION', 'CERTIFICADO', 'ASIGNACION', 'POR_CALIFICAR', 'PAGO'));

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
