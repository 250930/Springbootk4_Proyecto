# Frontend — LogiTrack S.A.

Frontend básico en **HTML, CSS y JavaScript puro** (sin librerías ni instalación) que consume la API del backend.

## Estructura

```
frontend/
├── index.html              Login y registro (POST /auth/login, /auth/register)
├── panel.html              Panel principal con menú
├── css/styles.css
└── js/
    ├── config.js           URL del backend (API_URL)
    ├── api.js              Sesión (token JWT en localStorage) y función api() con fetch
    ├── ui.js               Ayudas: tablas, alertas, formatos, escape de HTML
    ├── login.js            Lógica de index.html
    ├── panel.js            Menú según el rol y cambio de sección (#hash)
    └── secciones/
        ├── inicio.js       Stock bajo (< 10) y últimos movimientos
        ├── bodegas.js      CRUD de bodegas (crear/editar/eliminar solo ADMIN)
        ├── productos.js    CRUD de productos + filtro de stock bajo
        ├── inventario.js   Stock por bodega con capacidad y ocupación
        ├── movimientos.js  Registrar ENTRADA/SALIDA/TRANSFERENCIA + filtros por tipo y fechas
        ├── auditorias.js   Auditoría por usuario, operación o entidad (solo ADMIN)
        └── reportes.js     Stock por bodega y productos más movidos (solo ADMIN)
```

## Cómo ejecutarlo

1. Enciende el backend (`backend/`, puerto 8080).
2. Abre la carpeta `frontend` con **Live Server** de VS Code (u otro servidor local) y entra a `index.html`.
   El CORS del backend ya permite `http://localhost:*` y `http://127.0.0.1:*`.
3. Usuarios de prueba (de `database/data.sql`): `admin` / `admin123` (ADMIN) y `empleado` / `empleado123` (EMPLEADO).

## Permisos en la interfaz

| Pantalla | ADMIN | EMPLEADO |
|---|---|---|
| Inicio, Inventario | ✅ | ✅ |
| Bodegas, Productos | Ver, crear, editar y eliminar | Solo ver |
| Movimientos | Registrar y consultar | Registrar y consultar |
| Auditoría, Reportes | ✅ | ❌ (no aparecen en el menú) |

El backend valida los permisos de todas formas. Si el token vence, la app vuelve al login.

## Al desplegar

Cambiar `API_URL` en `js/config.js` por la URL pública del backend en Railway.
