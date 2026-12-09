USE db_ultraphone70;

CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    nombre_empresa VARCHAR(100) NOT NULL,
    nit VARCHAR(50) NOT NULL UNIQUE,
    telefono VARCHAR(30),
    direccion VARCHAR(150),
    correo VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS bodega (
    id_bodega INT AUTO_INCREMENT PRIMARY KEY,
    nombre_bodega VARCHAR(100) NOT NULL,
    pasillo VARCHAR(30),
    estanteria VARCHAR(30),
    gaveta VARCHAR(30),
    direccion VARCHAR(150),
    estado VARCHAR(20) DEFAULT 'ACTIVO'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Agrega cada columna solo si aún no existe en tu tabla `producto`
-- (Si alguna columna ya existe, MySQL dirá "Duplicate column name"; puedes omitir esa línea)
ALTER TABLE producto ADD COLUMN sku VARCHAR(50) UNIQUE;
ALTER TABLE producto ADD COLUMN descripcion TEXT;
ALTER TABLE producto ADD COLUMN stock_minimo INT DEFAULT 5;
ALTER TABLE producto ADD COLUMN estado VARCHAR(20) DEFAULT 'ACTIVO';
ALTER TABLE producto ADD COLUMN id_bodega INT;