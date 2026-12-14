USE biblioteca;
-- Columnas elegidas, filtro y orden
SELECT titulo, anio, paginas
FROM libros
WHERE paginas > 300
ORDER BY paginas DESC;

-- Los 3 libros más baratos
SELECT titulo, precio FROM libros ORDER BY precio ASC LIMIT 3;

-- Columna calculada con alias
SELECT titulo, precio, ROUND(precio * 0.9, 2) AS con_descuento
FROM libros WHERE anio < 1970;
