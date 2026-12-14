USE biblioteca;
-- Totales de toda la tabla
SELECT COUNT(*) AS libros, SUM(paginas) AS paginas, ROUND(AVG(precio), 2) AS precio_promedio,
       MIN(anio) AS mas_antiguo, MAX(anio) AS mas_reciente
FROM libros;

-- Un total por grupo
SELECT autor_id, COUNT(*) AS libros, ROUND(AVG(paginas)) AS paginas_promedio
FROM libros
GROUP BY autor_id
ORDER BY libros DESC;

-- HAVING filtra grupos (WHERE filtra filas)
SELECT socio_id, COUNT(*) AS prestamos
FROM prestamos
GROUP BY socio_id
HAVING COUNT(*) >= 2;
