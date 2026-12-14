USE biblioteca;
-- Patrones con LIKE, rangos con BETWEEN y listas con IN
SELECT titulo FROM libros WHERE titulo LIKE '%amor%' OR titulo LIKE 'La %';
SELECT titulo, anio FROM libros WHERE anio BETWEEN 1980 AND 1995 ORDER BY anio;
SELECT nombre, pais FROM autores WHERE pais IN ('Chile', 'Argentina');

-- Valores nulos: se preguntan con IS NULL, nunca con = NULL
SELECT nombre FROM autores WHERE pais IS NULL;

-- Funciones de texto y de fecha
SELECT UPPER(nombre) AS mayusculas, CHAR_LENGTH(nombre) AS letras,
       CONCAT(nombre, ' <', correo, '>') AS contacto,
       DATEDIFF('2026-05-01', alta) AS dias_de_socio
FROM socios ORDER BY alta;
