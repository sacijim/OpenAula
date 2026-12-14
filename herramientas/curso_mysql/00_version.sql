-- Comprueba la instalación: versión del servidor y base de datos actual
SELECT VERSION() AS version_mysql, CURRENT_USER() AS usuario;
SHOW DATABASES;
