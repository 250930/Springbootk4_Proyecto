# Base de datos — LogiTrack S.A.

Scripts MySQL (8 o superior) del proyecto.

| Archivo | Contenido |
|---|---|
| `schema.sql` | Crea las 7 tablas: `usuario`, `bodega`, `producto`, `inventario`, `movimiento`, `detalle_movimiento`, `auditoria` |
| `data.sql` | Datos de prueba: usuarios, 3 bodegas, 8 productos, 6 movimientos e inventario |

## Orden de ejecución

1. `schema.sql`
2. `data.sql`

Se pueden ejecutar varias veces: `CREATE TABLE IF NOT EXISTS` no borra tablas y `INSERT IGNORE` no duplica datos.

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `empleado` | `empleado123` | EMPLEADO |
