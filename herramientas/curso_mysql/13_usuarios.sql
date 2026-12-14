-- Un usuario para la aplicación, con solo los permisos que necesita
DROP USER IF EXISTS 'app_biblioteca'@'%';
CREATE USER 'app_biblioteca'@'%' IDENTIFIED BY 'Clave-Segura-2026';
GRANT SELECT, INSERT, UPDATE ON biblioteca.* TO 'app_biblioteca'@'%';
SHOW GRANTS FOR 'app_biblioteca'@'%';
