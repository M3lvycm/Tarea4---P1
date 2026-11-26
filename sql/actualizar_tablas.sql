-- Actualiza las tablas viejas al diagrama nuevo del profesor, sin perder los datos.
-- Se ejecuta una sola vez:   mysql -u root < sql/actualizar_tablas.sql
-- (Si las tablas se crearon con el crear_tablas.sql nuevo, no hace falta.)

USE almacenitlafinal;

-- usuarios: fechas de creación, modificación y soft delete.
ALTER TABLE usuarios
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD COLUMN deleted_at TIMESTAMP NULL DEFAULT NULL;

-- productos: el precio pasa a decimal (para los centavos) y se agregan las mismas fechas.
ALTER TABLE productos
    MODIFY COLUMN PrecioProducto DECIMAL(10, 2),
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD COLUMN deleted_at TIMESTAMP NULL DEFAULT NULL;
