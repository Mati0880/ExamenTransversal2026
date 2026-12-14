-- =====================================================================
-- SmartPhone Store - Script de creacion de la base de datos
-- Motor: MySQL / MariaDB (XAMPP)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smartphone_store
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE smartphone_store;

DROP TABLE IF EXISTS gama_alta;
DROP TABLE IF EXISTS gama_media;
DROP TABLE IF EXISTS gama_baja;
DROP TABLE IF EXISTS smartphone;
DROP TABLE IF EXISTS marca;

CREATE TABLE marca (
    id_marca     INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(40) NOT NULL UNIQUE,
    pais_origen  VARCHAR(40) NOT NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- SMARTPHONE: datos comunes a todas las gamas (superclase abstracta).
-- El codigo es la clave primaria: es unico y no se modifica (C5).
-- ---------------------------------------------------------------------
CREATE TABLE smartphone (
    codigo             CHAR(7)      PRIMARY KEY,
    modelo             VARCHAR(60)  NOT NULL,
    precio_base        INT          NOT NULL,
    almacenamiento_gb  SMALLINT     NOT NULL,
    gama               ENUM('Baja', 'Media', 'Alta') NOT NULL,
    estado             ENUM('Disponible', 'Reservado', 'Vendido') NOT NULL DEFAULT 'Disponible',
    id_marca           INT          NOT NULL,
    CONSTRAINT chk_sp_codigo        CHECK (codigo REGEXP '^SP-[0-9]{4}$'),
    CONSTRAINT chk_sp_precio        CHECK (precio_base BETWEEN 50000 AND 2500000),
    CONSTRAINT chk_sp_almacenamiento CHECK (almacenamiento_gb IN (64, 128, 256, 512)),
    CONSTRAINT fk_smartphone_marca  FOREIGN KEY (id_marca) REFERENCES marca (id_marca)
) ENGINE = InnoDB;

CREATE TABLE gama_baja (
    codigo             CHAR(7)       PRIMARY KEY,
    bateria_mah        INT           NOT NULL,
    pantalla_pulgadas  DECIMAL(2, 1) NOT NULL,
    CONSTRAINT chk_baja_bateria  CHECK (bateria_mah BETWEEN 3000 AND 6000),
    CONSTRAINT chk_baja_pantalla CHECK (pantalla_pulgadas BETWEEN 5.0 AND 6.8),
    CONSTRAINT fk_baja_smartphone FOREIGN KEY (codigo) REFERENCES smartphone (codigo)
        ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE gama_media (
    codigo     CHAR(7)   PRIMARY KEY,
    ram_gb     TINYINT   NOT NULL,
    camara_mp  SMALLINT  NOT NULL,
    CONSTRAINT chk_media_ram    CHECK (ram_gb IN (4, 6, 8)),
    CONSTRAINT chk_media_camara CHECK (camara_mp BETWEEN 12 AND 108),
    CONSTRAINT fk_media_smartphone FOREIGN KEY (codigo) REFERENCES smartphone (codigo)
        ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE gama_alta (
    codigo         CHAR(7)  PRIMARY KEY,
    ram_gb         TINYINT  NOT NULL,
    tipo_pantalla  ENUM('OLED', 'AMOLED', 'LTPO') NOT NULL,
    CONSTRAINT chk_alta_ram CHECK (ram_gb IN (8, 12, 16)),
    CONSTRAINT fk_alta_smartphone FOREIGN KEY (codigo) REFERENCES smartphone (codigo)
        ON DELETE CASCADE
) ENGINE = InnoDB;

INSERT INTO marca (nombre, pais_origen) VALUES
    ('Samsung',  'Corea del Sur'),
    ('Xiaomi',   'China'),
    ('Apple',    'Estados Unidos'),
    ('Motorola', 'Estados Unidos');

INSERT INTO smartphone (codigo, modelo, precio_base, almacenamiento_gb, gama, estado, id_marca) VALUES
    ('SP-0001', 'Galaxy A15',        129990, 128, 'Baja',  'Disponible', 1),
    ('SP-0002', 'Redmi Note 13',     199990, 256, 'Media', 'Disponible', 2),
    ('SP-0003', 'iPhone 15',         799990, 128, 'Alta',  'Reservado',  3),
    ('SP-0004', 'Galaxy S24 Ultra', 1199990, 512, 'Alta',  'Disponible', 1),
    ('SP-0005', 'Moto G24',           99990,  64, 'Baja',  'Vendido',    4),
    ('SP-0006', 'Edge 40 Neo',       349990, 256, 'Media', 'Disponible', 4),
    ('SP-0007', 'Xiaomi 14T Pro',    749990, 512, 'Alta',  'Disponible', 2);

INSERT INTO gama_baja (codigo, bateria_mah, pantalla_pulgadas) VALUES
    ('SP-0001', 5000, 6.5),
    ('SP-0005', 5000, 6.6);

INSERT INTO gama_media (codigo, ram_gb, camara_mp) VALUES
    ('SP-0002', 8, 108),
    ('SP-0006', 8, 50);

INSERT INTO gama_alta (codigo, ram_gb, tipo_pantalla) VALUES
    ('SP-0003',  8, 'OLED'),
    ('SP-0004', 12, 'LTPO'),
    ('SP-0007', 16, 'AMOLED');
