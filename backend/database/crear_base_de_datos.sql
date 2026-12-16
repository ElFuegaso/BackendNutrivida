-- Crea la base de datos de NutriVida en el MySQL local.
-- Ejecutar una vez (MySQL Workbench o consola: mysql -u root -p < crear_base_de_datos.sql).
-- Las tablas las crea Flyway al iniciar la aplicación (src/main/resources/db/migration).
CREATE DATABASE IF NOT EXISTS nutrivida
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nutrivida;
