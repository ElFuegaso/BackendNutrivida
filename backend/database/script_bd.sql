-- ============================================================
-- NutriVida - Script completo de base de datos (independiente de Flyway)
-- Crea la base, las tablas, el catálogo inicial y el administrador.
-- Uso: mysql -u root -p < script_bd.sql
-- Administrador inicial: admin@nutrivida.cl / admin1234 (cámbiala fuera de desarrollo)
-- Si luego se inicia el backend con Flyway, es compatible (los scripts son idempotentes).
-- ============================================================
CREATE DATABASE IF NOT EXISTS nutrivida
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE nutrivida;

-- ---------- Tablas ----------
-- Esquema inicial de NutriVida: productos, clientes y ventas.

CREATE TABLE IF NOT EXISTS productos (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    codigo      VARCHAR(30)  NOT NULL,
    nombre      VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    categoria   VARCHAR(80)  NOT NULL,
    precio      INT          NOT NULL,
    stock       INT          NOT NULL,
    imagen      VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uk_productos_codigo UNIQUE (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS clientes (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    run      VARCHAR(12)  NOT NULL,
    nombre   VARCHAR(100) NOT NULL,
    correo   VARCHAR(150) NOT NULL,
    password VARCHAR(100) NOT NULL,
    region   VARCHAR(100) NOT NULL,
    comuna   VARCHAR(100) NOT NULL,
    objetivo VARCHAR(100) NOT NULL,
    rol      VARCHAR(20)  NOT NULL DEFAULT 'USER',
    PRIMARY KEY (id),
    CONSTRAINT uk_clientes_run UNIQUE (run),
    CONSTRAINT uk_clientes_correo UNIQUE (correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ventas (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    fecha      DATETIME(6)  NOT NULL,
    cliente_id BIGINT,
    total      INT          NOT NULL,
    estado     VARCHAR(30)  NOT NULL,
    detalle    VARCHAR(2000),
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------- Catálogo inicial ----------
-- Los 4 servicios del catálogo del front. No duplica si el código ya existe.

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-001', 'Control de peso',
       'Plan de seguimiento nutricional para pérdida o mantención de peso, con control cada 15 días.',
       'Control de peso', 25000, 10, 'servicio1'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-001');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-002', 'Nutrición deportiva',
       'Asesoría enfocada en rendimiento físico y recuperación para deportistas.',
       'Nutrición deportiva', 30000, 10, 'servicio2'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-002');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-003', 'Control de enfermedades metabólicas',
       'Plan alimenticio para pacientes con diabetes, hipertensión u otras condiciones metabólicas.',
       'Enfermedades metabólicas', 28000, 10, 'servicio3'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-003');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-004', 'Alimentación vegetariana / vegana',
       'Planes balanceados 100% vegetales, adaptados a tus objetivos de salud.',
       'Alimentación vegetariana', 26000, 10, 'servicio4'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-004');

-- ---------- Administrador inicial (rol ADMIN, clave cifrada con BCrypt) ----------
INSERT INTO clientes (run, nombre, correo, password, region, comuna, objetivo, rol)
SELECT '11111111K', 'Administrador NutriVida', 'admin@nutrivida.cl',
       '$2a$10$ZapPD91ODdnaMBs/XFgyker67ffR08yQ9AUNwlTIVS0GBrO.iT81G',
       'Región Metropolitana', 'Santiago', 'Administración', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE correo = 'admin@nutrivida.cl');
