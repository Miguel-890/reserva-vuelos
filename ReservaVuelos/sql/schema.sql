CREATE DATABASE IF NOT EXISTS reservavuelos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE reservavuelos;

CREATE TABLE IF NOT EXISTS usuario (
    id INT PRIMARY KEY,
    rol VARCHAR(20) NOT NULL,
    primer_nombre VARCHAR(60) NOT NULL,
    segundo_nombre VARCHAR(60) NOT NULL DEFAULT '',
    primer_apellido VARCHAR(60) NOT NULL,
    segundo_apellido VARCHAR(60) NOT NULL DEFAULT '',
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    intentos_login INT NOT NULL DEFAULT 0,
    cuenta_bloqueada BOOLEAN NOT NULL DEFAULT FALSE,
    
    nacionalidad VARCHAR(60) NULL,
    fecha_nacimiento DATE NULL,
    nivel_acceso VARCHAR(30) NULL
);

CREATE TABLE IF NOT EXISTS vuelo (
    codigo_vuelo VARCHAR(20) PRIMARY KEY,
    origen VARCHAR(100) NOT NULL,
    destino VARCHAR(100) NOT NULL,
    fecha_hora_salida DATETIME NOT NULL,
    tamano_avion VARCHAR(30) NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL
);
