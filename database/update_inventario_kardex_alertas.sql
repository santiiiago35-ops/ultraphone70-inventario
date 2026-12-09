-- Script SQL Incremental para HU-006, HU-010, HU-011 y HU-012
-- UltraPhone70 - Control de Inventarios
-- Agrega soporte para SKU, stock mínimo, canales de venta, bodegas y tabla de alertas de stock si es requerido.

USE db_ultraphone70;

-- 1. Asegurar columnas de SKU, stock_minimo, descripcion en tabla producto si no existen
ALTER TABLE producto 
    ADD COLUMN IF NOT EXISTS sku VARCHAR(50) UNIQUE AFTER id_celular,
    ADD COLUMN IF NOT EXISTS stock_minimo INT NOT NULL DEFAULT 5 AFTER precio_venta,
    ADD COLUMN IF NOT EXISTS descripcion TEXT AFTER imei;

-- 2. Asegurar tipo 'AJUSTE' en movimientos_inventario si el ENUM actual solo tiene ENTRADA, SALIDA
ALTER TABLE movimientos_inventario 
    MODIFY COLUMN tipo ENUM('ENTRADA','SALIDA','AJUSTE') NOT NULL;

-- 3. Crear tabla de Alertas de Stock Mínimo para trazabilidad de alertas generadas
CREATE TABLE IF NOT EXISTS alertas_stock (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    id_celular INT NOT NULL,
    stock_actual INT NOT NULL,
    stock_minimo INT NOT NULL,
    estado ENUM('PENDIENTE','RESUELTA','NOTIFICADA') DEFAULT 'PENDIENTE',
    fecha_generacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    observaciones VARCHAR(255),
    FOREIGN KEY (id_celular) REFERENCES producto(id_celular) ON DELETE CASCADE
);

-- 4. Vista para consultar inventario con estado de stock (Crítico, Bajo, Normal)
CREATE OR REPLACE VIEW vista_inventario_estado AS
p: BEGIN
SELECT 
    p.id_celular,
    p.sku,
    p.marca,
    p.modelo,
    p.imei,
    p.precio_compra,
    p.precio_venta,
    p.stock_actual,
    p.stock_minimo,
    pr.nombre AS nombre_proveedor,
    CASE 
        WHEN p.stock_actual = 0 THEN 'CRÍTICO (Agotado)'
        WHEN p.stock_actual <= p.stock_minimo THEN 'BAJO (Stock Mínimo)'
        ELSE 'NORMAL'
    END AS estado_stock
FROM producto p
LEFT JOIN proveedor pr ON p.id_proveedor = pr.id_proveedor;
END;
