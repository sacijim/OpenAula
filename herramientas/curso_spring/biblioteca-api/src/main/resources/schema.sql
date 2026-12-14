CREATE TABLE IF NOT EXISTS autores (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(120) NOT NULL,
    pais        VARCHAR(60)
);

CREATE TABLE IF NOT EXISTS libros (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    titulo      VARCHAR(200) NOT NULL,
    isbn        VARCHAR(13)  NOT NULL UNIQUE,
    anio        INT          NOT NULL,
    ejemplares  INT          NOT NULL DEFAULT 1,
    autor_id    BIGINT       NOT NULL,
    CONSTRAINT fk_libros_autor FOREIGN KEY (autor_id) REFERENCES autores (id),
    CONSTRAINT ck_libros_ejemplares CHECK (ejemplares >= 0)
);
