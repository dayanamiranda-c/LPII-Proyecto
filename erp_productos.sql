-- =====================================================================
--  ERP - MÓDULO DE PRODUCTOS Y SEGURIDAD UNIFICADOS
-- =====================================================================

DROP DATABASE IF EXISTS erp_productos;
CREATE DATABASE erp_productos CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE erp_productos;

-- =========================================================
-- ESTRUCTURAS DE SEGURIDAD (ACTUALIZADAS A BIGINT)
-- =========================================================

-- 1. TABLA ROL (com.example.demo.security.Role)
DROP TABLE IF EXISTS rol;
CREATE TABLE rol (
    -- Usamos BIGINT para ser consistentes con la entidad Long de Java
    rol_id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    PRIMARY KEY (rol_id)
) ENGINE=InnoDB;

-- 2. TABLA USUARIO (com.example.demo.entity.Usuario)
DROP TABLE IF EXISTS usuario;
CREATE TABLE usuario (
    -- Usamos BIGINT para ser consistentes con el Long de Java
    usuario_id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    -- Agregamos 'enabled' para coherencia con CustomUserDetailsService
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (usuario_id)
) ENGINE=InnoDB;

-- 3. TABLA INTERMEDIA (Relación Muchos a Muchos)
DROP TABLE IF EXISTS usuario_roles;
CREATE TABLE usuario_roles (
    -- Usamos BIGINT para ambas claves foráneas
    usuario_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    
    PRIMARY KEY (usuario_id, rol_id),
    
    CONSTRAINT fk_usuario_roles_usuario
      FOREIGN KEY (usuario_id) REFERENCES usuario (usuario_id)
      ON DELETE CASCADE ON UPDATE CASCADE,
    
    CONSTRAINT fk_usuario_roles_rol
      FOREIGN KEY (rol_id) REFERENCES rol (rol_id)
      ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =========================================================
-- ESTRUCTURAS DEL MÓDULO DE PRODUCTOS (ORIGINALES)
-- =========================================================

-- categoria (catálogo de categorías)
-- ===========================
DROP TABLE IF EXISTS categoria;
CREATE TABLE categoria (
  categoria_id       SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre             VARCHAR(80)  NOT NULL,
  descripcion        VARCHAR(255) NULL,
  activo             TINYINT(1)   NOT NULL DEFAULT 1,
  ultima_actualizacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (categoria_id),
  UNIQUE KEY idx_categoria_nombre (nombre)
) ENGINE=InnoDB;

-- ===========================
-- unidad (catálogo de unidades de medida)
-- ===========================
DROP TABLE IF EXISTS unidad;
CREATE TABLE unidad (
  unidad_id           SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
  codigo              VARCHAR(10)  NOT NULL,       -- UND, KG, LT, CAJA, etc.
  nombre              VARCHAR(40)  NOT NULL,
  factor_base         DECIMAL(18,6) NOT NULL DEFAULT 1.000000,
  es_base             TINYINT(1)    NOT NULL DEFAULT 1,
  ultima_actualizacion TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (unidad_id),
  UNIQUE KEY idx_unidad_codigo (codigo)
) ENGINE=InnoDB;

-- ===========================
-- producto (maestro de productos)
-- ===========================
DROP TABLE IF EXISTS producto;
CREATE TABLE producto (
  producto_id         INT UNSIGNED NOT NULL AUTO_INCREMENT,
  sku                 VARCHAR(30)   NOT NULL,
  nombre              VARCHAR(120)  NOT NULL,
  descripcion         VARCHAR(500)  NULL,
  categoria_id        SMALLINT UNSIGNED NOT NULL,
  codigo_barras       VARCHAR(50)   NULL,         -- EAN/UPC
  precio_lista        DECIMAL(18,2) NULL,
  activo              TINYINT(1)    NOT NULL DEFAULT 1,
  creado_en           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ultima_actualizacion TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (producto_id),
  CONSTRAINT fk_producto_categoria
    FOREIGN KEY (categoria_id) REFERENCES categoria (categoria_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  UNIQUE KEY idx_producto_sku (sku),
  KEY idx_producto_nombre (nombre),
  KEY idx_producto_categoria (categoria_id)
) ENGINE=InnoDB;

-- ===========================
-- producto_unidad (unidades/presentaciones por producto)
-- ===========================
DROP TABLE IF EXISTS producto_unidad;
CREATE TABLE producto_unidad (
  producto_id         INT UNSIGNED        NOT NULL,
  unidad_id           SMALLINT UNSIGNED NOT NULL,
  factor              DECIMAL(18,6)       NOT NULL DEFAULT 1.000000, -- ej: 1 CAJA = 12 UND => 12
  es_base             TINYINT(1)          NOT NULL DEFAULT 0,
  ultima_actualizacion TIMESTAMP          NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (producto_id, unidad_id),
  CONSTRAINT fk_producto_unidad_producto
    FOREIGN KEY (producto_id) REFERENCES producto (producto_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_producto_unidad_unidad
    FOREIGN KEY (unidad_id)   REFERENCES unidad (unidad_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_producto_unidad_factor CHECK (factor > 0),
  KEY idx_producto_unidad_base (producto_id, es_base)
) ENGINE=InnoDB;

-- ===========================
-- almacen (catálogo de almacenes)
-- ===========================
DROP TABLE IF EXISTS almacen;
CREATE TABLE almacen (
  almacen_id          SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre              VARCHAR(80) NOT NULL,
  tipo                ENUM('PRINCIPAL','SECUNDARIO','TRANSITO') NOT NULL DEFAULT 'PRINCIPAL',
  direccion           VARCHAR(180) NULL,
  activo              TINYINT(1) NOT NULL DEFAULT 1,
  ultima_actualizacion TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (almacen_id),
  UNIQUE KEY idx_almacen_nombre (nombre)
) ENGINE=InnoDB;

-- ===========================
-- inventario (stock por almacén y producto)
-- ===========================
DROP TABLE IF EXISTS inventario;
CREATE TABLE inventario (
  almacen_id          SMALLINT UNSIGNED NOT NULL,
  producto_id         INT UNSIGNED      NOT NULL,
  cantidad            DECIMAL(18,6)     NOT NULL DEFAULT 0,
  stock_min           DECIMAL(18,6)     NOT NULL DEFAULT 0,
  stock_max           DECIMAL(18,6)     NULL,
  ultima_actualizacion TIMESTAMP         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (almacen_id, producto_id),
  CONSTRAINT fk_inventario_almacen
    FOREIGN KEY (almacen_id) REFERENCES almacen (almacen_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_inventario_producto
    FOREIGN KEY (producto_id) REFERENCES producto (producto_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_inventario_noneg CHECK (cantidad >= 0 AND stock_min >= 0),
  KEY idx_inventario_cantidad (cantidad)
) ENGINE=InnoDB;

-- ===========================
-- inventario_movimiento (kardex de inventario)
-- NOTA: Se asume que el campo 'usuario' es el nombre o email, no un FK.
-- ===========================
DROP TABLE IF EXISTS inventario_movimiento;
CREATE TABLE inventario_movimiento (
  inventario_movimiento_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  fecha_movimiento           DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  almacen_id                 SMALLINT UNSIGNED NOT NULL,
  producto_id                INT UNSIGNED      NOT NULL,
  tipo_movimiento            ENUM('ENTRADA','SALIDA','AJUSTE') NOT NULL,
  cantidad                   DECIMAL(18,6) NOT NULL,
  costo_unitario             DECIMAL(18,6) NULL,
  referencia                 VARCHAR(100)  NULL,
  usuario                    VARCHAR(60)   NULL, -- Aquí no se mapea al ID de usuario, es el nombre de usuario
  ultima_actualizacion       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (inventario_movimiento_id),
  CONSTRAINT fk_inv_mov_almacen
    FOREIGN KEY (almacen_id)  REFERENCES almacen (almacen_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_inv_mov_producto
    FOREIGN KEY (producto_id) REFERENCES producto (producto_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_inv_mov_cantidad CHECK (cantidad <> 0),
  KEY idx_inv_mov_fecha (fecha_movimiento),
  KEY idx_inv_mov_ap (almacen_id, producto_id)
) ENGINE=InnoDB;


-- ===========================
-- Vistas (Sin cambios)
-- ===========================
DROP VIEW IF EXISTS v_inventario_por_almacen;
CREATE VIEW v_inventario_por_almacen AS
SELECT
  m.almacen_id,
  m.producto_id,
  SUM(
    CASE m.tipo_movimiento
      WHEN 'ENTRADA' THEN  m.cantidad
      WHEN 'SALIDA'  THEN -m.cantidad
      WHEN 'AJUSTE'  THEN  m.cantidad
    END
  ) AS stock_calculado
FROM inventario_movimiento m
GROUP BY m.almacen_id, m.producto_id;