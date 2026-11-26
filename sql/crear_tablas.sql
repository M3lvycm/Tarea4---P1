-- Base de datos local, igual a la del profesor (almacenitlafinal), con el diagrama actualizado.
-- Se ejecuta una sola vez:   mysql -u root < sql/crear_tablas.sql
-- Si ya existe, no borra nada (usa IF NOT EXISTS e INSERT IGNORE).
-- Si ya tenía las tablas viejas (sin created_at, updated_at y deleted_at), ejecute
-- sql/actualizar_tablas.sql en vez de este archivo.

CREATE DATABASE IF NOT EXISTS almacenitlafinal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE almacenitlafinal;

-- Tabla que usa la Tarea 4. UserName y Email no se pueden repetir.
--   created_at: cuándo se registró (lo llena MySQL solo).
--   updated_at: cuándo se modificó por última vez (MySQL lo cambia solo en cada UPDATE).
--   deleted_at: SOFT DELETE. Si está vacío (NULL) el usuario está activo; si tiene fecha,
--               el usuario fue eliminado: no se borra la fila, solo se marca y deja de mostrarse.
CREATE TABLE IF NOT EXISTS usuarios (
    idUser     INT AUTO_INCREMENT PRIMARY KEY,
    UserName   VARCHAR(140) NOT NULL UNIQUE,
    Nombre     VARCHAR(140) NOT NULL,
    Apellido   VARCHAR(140) NOT NULL,
    Telefono   VARCHAR(140) NOT NULL,
    Email      VARCHAR(140) NOT NULL UNIQUE,
    Password   VARCHAR(140) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL DEFAULT NULL
);

-- Tabla de productos: está en la base del profesor, por eso se crea igual.
-- La Tarea 4 no la usa (es para el Proyecto Final).
CREATE TABLE IF NOT EXISTS productos (
    idProducto        INT AUTO_INCREMENT PRIMARY KEY,
    NombreProducto    VARCHAR(140),
    MarcaProducto     VARCHAR(140),
    CategoriaProducto VARCHAR(140),
    PrecioProducto    DECIMAL(10, 2),
    StockProducto     INT,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at        TIMESTAMP NULL DEFAULT NULL
);

-- Usuario de MySQL que usa el programa (solo puede entrar desde esta computadora).
-- Sus datos van en el archivo .env (vea .env.example).
CREATE USER IF NOT EXISTS 'tarea4'@'localhost' IDENTIFIED BY 'tarea4';
GRANT SELECT, INSERT, UPDATE, DELETE ON almacenitlafinal.* TO 'tarea4'@'localhost';

-- Usuarios de ejemplo para poder entrar la primera vez.
INSERT IGNORE INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password) VALUES
    ('admin',       'Administrador', 'Sistema', '809-555-0100', 'admin@ejemplo.com',       'admin123'),
    ('juan.perez',  'Juan',          'Pérez',   '809-555-0101', 'juan.perez@ejemplo.com',  'juan123'),
    ('maria.gomez', 'María',         'Gómez',   '829-555-0102', 'maria.gomez@ejemplo.com', 'maria123');
