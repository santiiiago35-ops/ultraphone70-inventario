    -- =====================================================================
    -- Script incremental v2: Soporte para Entradas, Salidas, Bodega, Canal,
    -- Proveedor, Observaciones y Trazabilidad de Movimientos (Kardex)
    -- =====================================================================

    USE db_ultraphone70;

    -- 1. Asegurar tabla de movimientos / kardex si no existe o actualizarla
    CREATE TABLE IF NOT EXISTS movimientos_inventario (
        id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
        id_celular INT NOT NULL,
        tipo ENUM('ENTRADA', 'SALIDA') NOT NULL,
        cantidad INT NOT NULL,
        proveedor VARCHAR(150) NULL,
        bodega VARCHAR(100) NULL,
        motivo VARCHAR(150) NULL,
        canal ENUM('Éxito', 'ADDI', 'Bancolombia', 'Página web', 'Tienda física') NULL,
        observaciones TEXT NULL,
        fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        id_usuario INT NOT NULL,
        CONSTRAINT fk_mov_celular FOREIGN KEY (id_celular) REFERENCES producto(id_celular) ON DELETE CASCADE,
        CONSTRAINT fk_mov_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    -- 2. Asegurar columnas opcionales en producto_celular si se requieren en el futuro
    -- (Las consultas usan stock, imei, marca, modelo, precio_compra, precio_venta ya existentes)
