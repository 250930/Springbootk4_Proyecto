-- =====================================================================
-- LogiTrack S.A. - Datos de prueba
-- Ejecutar DESPUES de schema.sql en la base de datos MySQL.
-- Usa INSERT IGNORE con ids fijos: ejecutarlo de nuevo NO duplica datos.
--
-- Usuarios de prueba (contrasena cifrada con BCrypt):
--   admin    / admin123     -> ADMIN
--   empleado / empleado123  -> EMPLEADO
--
-- Los datos son consistentes entre si:
--   inventario de cada bodega = resultado de los movimientos registrados
--   producto.stock            = suma del inventario en todas las bodegas
-- Productos con stock < 10 (para probar /productos/stock-bajo):
--   Mouse inalambrico (8), Silla ergonomica (6), Escritorio en L (4), Impresora (5)
-- =====================================================================

-- ---------------------------------------------------------------------
-- Usuarios
-- ---------------------------------------------------------------------
INSERT IGNORE INTO usuario (id, nombre, username, password, rol) VALUES
(1, 'Administrador General', 'admin',    '$2a$10$raDcS8KLj5zA8ZU0PWLqTOATKWp2o3tXodIszm.WLMdyXTk3HSnM.', 'ADMIN'),
(2, 'Empleado de Bodega',    'empleado', '$2a$10$mzKM1ka1R.6JPmZ8HcS4Ue5w7Z/l6vj3n/joU3YLin9N33VbK3C0W', 'EMPLEADO');

-- ---------------------------------------------------------------------
-- Bodegas
-- ---------------------------------------------------------------------
INSERT IGNORE INTO bodega (id, nombre, ubicacion, capacidad, encargado) VALUES
(1, 'Bodega Central', 'Bogota - Zona Industrial Montevideo', 5000, 'Carlos Ramirez'),
(2, 'Bodega Norte',   'Medellin - Itagui',                   3000, 'Laura Gomez'),
(3, 'Bodega Costa',   'Barranquilla - Via 40',               2000, 'Andres Torres');

-- ---------------------------------------------------------------------
-- Productos (stock = total en todas las bodegas)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO producto (id, nombre, categoria, stock, precio) VALUES
(1, 'Laptop Lenovo ThinkPad',   'Tecnologia', 20,  3500000.00),
(2, 'Monitor Samsung 24',       'Tecnologia', 35,   850000.00),
(3, 'Teclado mecanico',         'Accesorios', 70,   180000.00),
(4, 'Mouse inalambrico',        'Accesorios',  8,    65000.00),
(5, 'Silla ergonomica',         'Mobiliario',  6,   720000.00),
(6, 'Escritorio en L',          'Mobiliario',  4,   950000.00),
(7, 'Resma papel carta',        'Papeleria', 450,    22000.00),
(8, 'Impresora multifuncional', 'Tecnologia',  5,  1200000.00);

-- ---------------------------------------------------------------------
-- Movimientos (historial que explica el inventario actual)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id) VALUES
(1, '2026-11-03 09:00:00', 'ENTRADA',       1, NULL, 1),
(2, '2026-11-05 10:30:00', 'ENTRADA',       1, NULL, 2),
(3, '2026-11-10 14:00:00', 'ENTRADA',       1, NULL, 3),
(4, '2026-11-15 08:45:00', 'TRANSFERENCIA', 2, 1,    2),
(5, '2026-11-18 11:15:00', 'TRANSFERENCIA', 2, 1,    3),
(6, '2026-11-20 16:20:00', 'SALIDA',        2, 2,    NULL);

INSERT IGNORE INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
-- 1: ENTRADA a Bodega Central
(1,  1, 1,  20),
(2,  1, 2,  35),
(3,  1, 3,  70),
(4,  1, 5,   6),
(5,  1, 7, 300),
(6,  1, 8,   5),
-- 2: ENTRADA a Bodega Norte
(7,  2, 4,  20),
(8,  2, 7, 150),
-- 3: ENTRADA a Bodega Costa
(9,  3, 6,   4),
-- 4: TRANSFERENCIA Central -> Norte
(10, 4, 1,   5),
(11, 4, 3,  30),
(12, 4, 8,   2),
-- 5: TRANSFERENCIA Central -> Costa
(13, 5, 2,  10),
(14, 5, 7, 100),
-- 6: SALIDA desde Bodega Norte
(15, 6, 4,  12);

-- ---------------------------------------------------------------------
-- Inventario actual por bodega (resultado de los movimientos anteriores)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO inventario (id, bodega_id, producto_id, cantidad) VALUES
-- Bodega Central
(1,  1, 1,  15),
(2,  1, 2,  25),
(3,  1, 3,  40),
(4,  1, 5,   6),
(5,  1, 7, 200),
(6,  1, 8,   3),
-- Bodega Norte
(7,  2, 1,   5),
(8,  2, 3,  30),
(9,  2, 4,   8),
(10, 2, 7, 150),
(11, 2, 8,   2),
-- Bodega Costa
(12, 3, 2,  10),
(13, 3, 6,   4),
(14, 3, 7, 100);
