-- Base de datos de una biblioteca: autores, libros, socios y préstamos
DROP DATABASE IF EXISTS biblioteca;
CREATE DATABASE biblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE biblioteca;

CREATE TABLE autores (
  id        INT          NOT NULL AUTO_INCREMENT,
  nombre    VARCHAR(100) NOT NULL,
  pais      VARCHAR(50)  NULL,
  PRIMARY KEY (id)
);

CREATE TABLE libros (
  id         INT          NOT NULL AUTO_INCREMENT,
  titulo     VARCHAR(150) NOT NULL,
  anio       SMALLINT     NULL,
  paginas    INT          NOT NULL,
  precio     DECIMAL(6,2) NOT NULL DEFAULT 0,
  autor_id   INT          NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_libros_autor FOREIGN KEY (autor_id) REFERENCES autores (id),
  CONSTRAINT ck_libros_paginas CHECK (paginas > 0)
);

CREATE TABLE socios (
  id       INT          NOT NULL AUTO_INCREMENT,
  nombre   VARCHAR(100) NOT NULL,
  correo   VARCHAR(120) NOT NULL,
  alta     DATE         NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_socios_correo (correo)
);

CREATE TABLE prestamos (
  id          INT  NOT NULL AUTO_INCREMENT,
  libro_id    INT  NOT NULL,
  socio_id    INT  NOT NULL,
  salida      DATE NOT NULL,
  devolucion  DATE NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_prestamos_libro FOREIGN KEY (libro_id) REFERENCES libros (id),
  CONSTRAINT fk_prestamos_socio FOREIGN KEY (socio_id) REFERENCES socios (id)
);

SHOW TABLES;
DESCRIBE libros;
