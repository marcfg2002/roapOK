-- Base de datos completa de ROAP para una instalación nueva (MySQL 8).
--   mysql -u root -p < src/main/resources/db/esquema.sql

CREATE DATABASE IF NOT EXISTS ERP CHARACTER SET utf8mb4;
USE ERP;

CREATE TABLE usuario (
    dni      VARCHAR(9)   PRIMARY KEY,
    nombre   VARCHAR(255) NOT NULL,
    contra   VARCHAR(255) NOT NULL,          -- hash BCrypt
    edat     INT          NOT NULL,
    email    VARCHAR(255) NOT NULL,
    telefono INT          NOT NULL,
    dpostal  VARCHAR(255),
    rol      INT          NOT NULL           -- 1 administrador, 2 proveedor, 3 pedidos
);

CREATE TABLE modulos (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(255) NOT NULL,         -- también es la ruta: /pedidos, /inventario…
    proveedor BIT NOT NULL,
    vendedor  BIT NOT NULL
);

CREATE TABLE categorias (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL
);

CREATE TABLE prenda (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(255) NOT NULL,
    unidades  INT          NOT NULL,
    precio    FLOAT        NOT NULL,
    tipo      VARCHAR(255),
    estado    VARCHAR(255) NOT NULL,
    talla     INT          NOT NULL,
    color     VARCHAR(255) NOT NULL,
    categoria INT          NOT NULL
);

CREATE TABLE cliente (
    dni      VARCHAR(9)   PRIMARY KEY,
    nombre   VARCHAR(255) NOT NULL,
    edat     INT          NOT NULL,
    email    VARCHAR(255) NOT NULL,
    telefono BIGINT       NOT NULL,
    dpostal  INT          NOT NULL
);

CREATE TABLE pedidos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    cliente     VARCHAR(9) NOT NULL,
    vendedor    VARCHAR(9) NOT NULL,
    fecha       DATETIME,
    estado      VARCHAR(255),
    preciototal FLOAT NOT NULL,
    FOREIGN KEY (cliente)  REFERENCES cliente (dni),
    FOREIGN KEY (vendedor) REFERENCES usuario (dni)
);

CREATE TABLE product_add (
    addproductid INT AUTO_INCREMENT PRIMARY KEY,
    pedidoid     INT NOT NULL,
    prendaid     INT NOT NULL,
    cantidad     INT NOT NULL,
    FOREIGN KEY (pedidoid) REFERENCES pedidos (id),
    FOREIGN KEY (prendaid) REFERENCES prenda (id)
);

CREATE TABLE envio (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    idpedido       INT          NOT NULL,
    fecha          DATETIME     NOT NULL,
    hora           TIME         NOT NULL,
    direccionenvio VARCHAR(255) NOT NULL,
    estado         VARCHAR(255),
    FOREIGN KEY (idpedido) REFERENCES pedidos (id)
);

CREATE TABLE devolucion (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    cliente  VARCHAR(9) NOT NULL,
    prendaid INT,
    cantidad INT        NOT NULL,
    fecha    DATETIME,
    estado   VARCHAR(255),
    FOREIGN KEY (cliente) REFERENCES cliente (dni)
);

CREATE TABLE encargo (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    unidades  INT          NOT NULL,
    precio    INT          NOT NULL,
    tipo      VARCHAR(255) NOT NULL,
    estado    VARCHAR(255) NOT NULL,
    talla     VARCHAR(255) NOT NULL,
    prenda_id INT,
    FOREIGN KEY (prenda_id) REFERENCES prenda (id)
);

CREATE TABLE movimiento_stock (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    prendaid        INT      NOT NULL,
    prenda          VARCHAR(255),
    cantidad        INT      NOT NULL,
    stockresultante INT      NOT NULL,
    motivo          VARCHAR(255),
    usuario         VARCHAR(255),
    fecha           DATETIME NOT NULL,
    INDEX idx_movimiento_prenda (prendaid, fecha)
);

CREATE TABLE solicitud_contrasena (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    dni    VARCHAR(9) NOT NULL,
    nombre VARCHAR(255),
    fecha  DATETIME   NOT NULL
);

-- Tablas del diseño original que la aplicación todavía no usa
CREATE TABLE producto (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(255) NOT NULL,
    unidades       INT          NOT NULL,
    precio         FLOAT        NOT NULL,
    prendaropa     VARCHAR(255),
    estadoproducto VARCHAR(255),
    talla          INT          NOT NULL,
    color          VARCHAR(255) NOT NULL,
    categoria      INT          NOT NULL
);

CREATE TABLE rol (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255)
);

INSERT INTO rol (nombre) VALUES ('Administrador'), ('Proveedor'), ('Vendedor');

INSERT INTO modulos (nombre, proveedor, vendedor) VALUES
    ('Pedidos', false, true),
    ('Inventario', false, true),
    ('Encargos', false, false),
    ('EncargosProveedor', true, false);
