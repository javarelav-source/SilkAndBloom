-- Crear la base de datos

CREATE DATABASE IF NOT EXISTS silk_and_bloom
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE silk_and_bloom;

-- Creacion de tablas

CREATE TABLE cliente (
                         id_cliente INT AUTO_INCREMENT,
                         rut VARCHAR(12) NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,
                         busto DOUBLE NOT NULL,
                         cintura DOUBLE NOT NULL,
                         cadera DOUBLE NOT NULL,

                         PRIMARY KEY (id_cliente),
                         UNIQUE (rut),

                         CHECK (busto BETWEEN 30 AND 250),
                         CHECK (cintura BETWEEN 30 AND 250),
                         CHECK (cadera BETWEEN 30 AND 250)
);

CREATE TABLE prenda (
                        codigo VARCHAR(8) NOT NULL,
                        id_cliente INT NOT NULL,

                        tipo_prenda ENUM(
        'Blusa',
        'Falda',
        'Vestido'
    ) NOT NULL,

                        estilo ENUM(
        'Informal',
        'Romántico',
        'Elegante'
    ) NOT NULL,

                        tipo_tela ENUM(
        'Algodón',
        'Lino',
        'Seda'
    ) NOT NULL,

                        color VARCHAR(7) NOT NULL,
                        cantidad_tela DOUBLE NOT NULL,
                        accesorios BOOLEAN NOT NULL,

                        estado ENUM(
        'Solicitado',
        'En confección',
        'Terminado',
        'Entregado'
    ) NOT NULL DEFAULT 'Solicitado',

                        tipo_manga ENUM('Corta', 'Larga'),
                        cuello BOOLEAN,
                        corte ENUM('Recto', 'Acampanado'),
                        bajo_rodilla BOOLEAN,

                        PRIMARY KEY (codigo),

                        FOREIGN KEY (id_cliente)
                            REFERENCES cliente(id_cliente),

                        CHECK (cantidad_tela BETWEEN 0.5 AND 5)
);