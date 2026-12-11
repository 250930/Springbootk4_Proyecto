-- =====================================================================
-- LogiTrack S.A. - Esquema de base de datos (MySQL 8+)
-- Ejecutar PRIMERO este script en la base de datos MySQL (por ejemplo en la consola de Railway).
-- Usa CREATE TABLE IF NOT EXISTS: ejecutarlo de nuevo NO borra datos.
-- Orden: primero las tablas sin llaves foraneas, luego las que dependen de ellas.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Usuarios del sistema (login JWT). Rol: ADMIN o EMPLEADO.
-- La contrasena se guarda cifrada con BCrypt.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(255) NOT NULL,
    rol       VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_username UNIQUE (username),
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMIN', 'EMPLEADO'))
);

-- ---------------------------------------------------------------------
-- Bodegas. capacidad = unidades maximas que puede almacenar.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bodega (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(100) NOT NULL,
    ubicacion  VARCHAR(150) NOT NULL,
    capacidad  INT          NOT NULL,
    encargado  VARCHAR(100) NOT NULL,
    CONSTRAINT pk_bodega PRIMARY KEY (id),
    CONSTRAINT uk_bodega_nombre UNIQUE (nombre),
    CONSTRAINT chk_bodega_capacidad CHECK (capacidad > 0)
);

-- ---------------------------------------------------------------------
-- Productos. stock = total general (suma del inventario de todas las bodegas).
-- Solo cambia con movimientos.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto (
    id         BIGINT         NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(100)   NOT NULL,
    categoria  VARCHAR(50)    NOT NULL,
    stock      INT            NOT NULL DEFAULT 0,
    precio     DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (id),
    CONSTRAINT uk_producto_nombre UNIQUE (nombre),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_precio CHECK (precio > 0)
);

-- ---------------------------------------------------------------------
-- Inventario: stock de cada producto en cada bodega.
-- Un producto aparece una sola vez por bodega.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventario (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    bodega_id    BIGINT NOT NULL,
    producto_id  BIGINT NOT NULL,
    cantidad     INT    NOT NULL DEFAULT 0,
    CONSTRAINT pk_inventario PRIMARY KEY (id),
    CONSTRAINT uk_inventario_bodega_producto UNIQUE (bodega_id, producto_id),
    CONSTRAINT fk_inventario_bodega   FOREIGN KEY (bodega_id)   REFERENCES bodega (id),
    CONSTRAINT fk_inventario_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT chk_inventario_cantidad CHECK (cantidad >= 0)
);

-- ---------------------------------------------------------------------
-- Movimientos de inventario (cabecera).
-- ENTRADA: solo destino | SALIDA: solo origen | TRANSFERENCIA: origen y destino.
-- usuario_id = empleado logueado que registro el movimiento.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimiento (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    fecha              DATETIME(6) NOT NULL,
    tipo               VARCHAR(20) NOT NULL,
    usuario_id         BIGINT      NOT NULL,
    bodega_origen_id   BIGINT      NULL,
    bodega_destino_id  BIGINT      NULL,
    CONSTRAINT pk_movimiento PRIMARY KEY (id),
    CONSTRAINT fk_movimiento_usuario        FOREIGN KEY (usuario_id)        REFERENCES usuario (id),
    CONSTRAINT fk_movimiento_bodega_origen  FOREIGN KEY (bodega_origen_id)  REFERENCES bodega (id),
    CONSTRAINT fk_movimiento_bodega_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodega (id),
    CONSTRAINT chk_movimiento_tipo CHECK (tipo IN ('ENTRADA', 'SALIDA', 'TRANSFERENCIA')),
    INDEX idx_movimiento_fecha (fecha),
    INDEX idx_movimiento_tipo (tipo)
);

-- ---------------------------------------------------------------------
-- Detalle del movimiento: productos y cantidades.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detalle_movimiento (
    id             BIGINT NOT NULL AUTO_INCREMENT,
    movimiento_id  BIGINT NOT NULL,
    producto_id    BIGINT NOT NULL,
    cantidad       INT    NOT NULL,
    CONSTRAINT pk_detalle_movimiento PRIMARY KEY (id),
    CONSTRAINT uk_detalle_movimiento_producto UNIQUE (movimiento_id, producto_id),
    CONSTRAINT fk_detalle_movimiento_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimiento (id),
    CONSTRAINT fk_detalle_movimiento_producto   FOREIGN KEY (producto_id)   REFERENCES producto (id),
    CONSTRAINT chk_detalle_movimiento_cantidad CHECK (cantidad > 0)
);

-- ---------------------------------------------------------------------
-- Auditoria de cambios. La llena automaticamente el AuditoriaListener (JPA).
-- usuario = username del token (o 'SISTEMA' si no hay sesion).
-- valores_anteriores / valores_nuevos = JSON en texto.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS auditoria (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    tipo_operacion      VARCHAR(10) NOT NULL,
    fecha_hora          DATETIME(6) NOT NULL,
    usuario             VARCHAR(50) NOT NULL,
    entidad             VARCHAR(50) NOT NULL,
    entidad_id          BIGINT      NULL,
    valores_anteriores  TEXT        NULL,
    valores_nuevos      TEXT        NULL,
    CONSTRAINT pk_auditoria PRIMARY KEY (id),
    CONSTRAINT chk_auditoria_tipo CHECK (tipo_operacion IN ('INSERT', 'UPDATE', 'DELETE')),
    INDEX idx_auditoria_usuario (usuario),
    INDEX idx_auditoria_tipo (tipo_operacion),
    INDEX idx_auditoria_fecha (fecha_hora)
);
