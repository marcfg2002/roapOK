-- Cambios de base de datos de la actualización de 2026 (MySQL 8).
-- Ejecutar una vez sobre la base de datos ERP existente. Para una instalación nueva usa esquema.sql.
--
-- Los nombres van en minúsculas y con guion bajo porque así los busca Hibernate (MovimientoStock →
-- movimiento_stock). La primera versión de este script creaba MovimientoStock y SolicitudContrasena, que la
-- aplicación no encontraba: si la ejecutaste, puedes borrar esas dos tablas.

-- Inventario: historial de entradas y salidas de stock
CREATE TABLE IF NOT EXISTS movimiento_stock (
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
CREATE TABLE IF NOT EXISTS solicitud_contrasena (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    dni     VARCHAR(9)   NOT NULL,
    nombre  VARCHAR(255),
    fecha   DATETIME     NOT NULL
);

-- Líneas de pedido: el identificador pasa a ser autoincremental
ALTER TABLE product_add MODIFY addproductid INT NOT NULL AUTO_INCREMENT;

-- Devoluciones: prenda devuelta, para ajustar bien el stock al editarlas
ALTER TABLE devolucion ADD COLUMN prendaid INT NULL;

-- Módulo de Inventario en la página de inicio (si todavía no existe)
INSERT INTO modulos (nombre, proveedor, vendedor)
SELECT 'Inventario', false, true FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM modulos WHERE nombre = 'Inventario');
