-- Cambios de base de datos de la actualización de 2026 (MySQL 8).
-- Ejecutar una vez sobre la base de datos ERP existente.

-- Inventario: historial de entradas y salidas de stock
CREATE TABLE IF NOT EXISTS MovimientoStock (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    prendaid         INT          NOT NULL,
    prenda           VARCHAR(255),
    cantidad         INT          NOT NULL,
    stockresultante  INT          NOT NULL,
    motivo           VARCHAR(255),
    usuario          VARCHAR(255),
    fecha            DATETIME     NOT NULL,
    INDEX idx_movimiento_prenda (prendaid, fecha)
);

-- Peticiones de nueva contraseña (las atiende el administrador)
CREATE TABLE IF NOT EXISTS SolicitudContrasena (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    dni     VARCHAR(9)   NOT NULL,
    nombre  VARCHAR(255),
    fecha   DATETIME     NOT NULL
);

-- Líneas de pedido: el identificador pasa a ser autoincremental
ALTER TABLE Product_add MODIFY addproductid INT NOT NULL AUTO_INCREMENT;

-- Módulo de Inventario en la página de inicio (si todavía no existe)
INSERT INTO Modulos (nombre, proveedor, vendedor)
SELECT 'Inventario', false, true FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM Modulos WHERE nombre = 'Inventario');
