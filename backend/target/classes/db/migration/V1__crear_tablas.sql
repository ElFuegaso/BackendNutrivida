-- Esquema inicial de NutriVida: productos, clientes y ventas.

CREATE TABLE IF NOT EXISTS productos (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    codigo      VARCHAR(30)  NOT NULL,
    nombre      VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    categoria   VARCHAR(80)  NOT NULL,
    precio      INT          NOT NULL,
    stock       INT          NOT NULL,
    imagen      VARCHAR(200),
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
    rol      VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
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
