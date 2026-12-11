# LogiTrack S.A. – Sistema de Gestión y Auditoría de Bodegas

**Proyecto desplegado:**

- Frontend: https://250930.github.io/Springbootk4_Proyecto/
- API (Swagger): https://springbootk4proyecto-production.up.railway.app/swagger-ui.html

## Descripción del proyecto

LogiTrack S.A. es una empresa que maneja varias bodegas en distintas ciudades. Hasta ahora el control del inventario se hacía a mano, y no había forma de saber quién cambió qué ni cuándo.

Este proyecto es un **backend en Spring Boot** que resuelve ese problema. Permite:

- **Gestionar bodegas y productos**: crear, consultar, actualizar y eliminar.
- **Registrar movimientos de inventario**:
  - **Entrada**: llega mercancía a una bodega.
  - **Salida**: sale mercancía de una bodega.
  - **Transferencia**: la mercancía pasa de una bodega a otra.

  Cada movimiento actualiza solo el stock y valida que haya unidades suficientes y que no se supere la capacidad de la bodega.
- **Auditar los cambios automáticamente**: cada vez que se crea, modifica o elimina un registro, se guarda quién lo hizo, cuándo y los valores de antes y de después.
- **Controlar el acceso con JWT**: los usuarios inician sesión y reciben un token. Hay dos roles:
  - **ADMIN**: puede hacer todo, incluido ver auditorías y reportes.
  - **EMPLEADO**: consulta información y registra movimientos.
- **Consultar información útil**:
  - Productos con stock bajo.
  - Movimientos por rango de fechas o por tipo.
  - Auditorías por usuario, por operación o por entidad.
  - Un reporte con el stock de cada bodega y los productos más movidos.
- **Probar la API desde Swagger** y usarla desde un **frontend** sencillo en HTML, CSS y JavaScript.

### Tecnologías

| Parte | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 4.1.2 (Web, Data JPA, Validation, Security) |
| Base de datos | MySQL 8 |
| Seguridad | Spring Security + JWT (jjwt 0.11.5) + BCrypt |
| Documentación | Swagger / OpenAPI (springdoc 3.0.1) |
| Otros | Lombok, Maven |
| Frontend | HTML, CSS y JavaScript |
| Despliegue | Railway (backend y MySQL) y GitHub Pages (frontend) |

### Estructura del repositorio

```
Springbootk4_Proyecto/
├── backend/     → API REST en Spring Boot
├── database/    → schema.sql (tablas) y data.sql (datos de prueba)
├── frontend/    → páginas HTML, CSS y JS que consumen la API
├── docs/        → capturas de Swagger y del frontend
└── .github/     → workflow que publica el frontend en GitHub Pages
```

---

## Instalación y ejecución

### Requisitos

- **Java 17** (o superior)
- **MySQL 8**: puede ser local o en Railway
- **Git**
- Opcional: **IntelliJ IDEA**, **DBeaver** para manejar la base de datos y **VS Code** con la extensión *Live Server* para el frontend

> No hace falta instalar Maven: el proyecto trae el *wrapper* (`mvnw`).

### 1. Clonar el repositorio

```bash
git clone https://github.com/250930/Springbootk4_Proyecto.git
cd Springbootk4_Proyecto
```

### 2. Crear la base de datos

1. Crea una base de datos vacía en MySQL (por ejemplo `logitrack`). En Railway ya viene creada con el nombre `railway`.
2. Ejecuta los scripts en este orden. Puedes usar DBeaver, MySQL Workbench o la consola:
   1. `database/schema.sql`: crea las 7 tablas.
   2. `database/data.sql`: carga los datos de prueba (usuarios, bodegas, productos, inventario y movimientos).

Los dos scripts se pueden ejecutar varias veces sin borrar ni duplicar datos.

### 3. Configurar las variables de entorno

La aplicación no guarda contraseñas en el código: las lee de variables de entorno. El archivo `.env.example` tiene la lista.

| Variable | Descripción | Ejemplo local |
|---|---|---|
| `DB_HOST` | Servidor de MySQL | `localhost` |
| `DB_PORT` | Puerto de MySQL | `3306` |
| `DB_NAME` | Nombre de la base de datos | `logitrack` |
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | *(la tuya)* |
| `JWT_SECRET` | Clave para firmar los tokens, mínimo 32 caracteres. Opcional en local | `una_clave_larga_de_minimo_32_caracteres` |

**En IntelliJ:** *Run → Edit Configurations → LogitrackApplication → Environment variables* y pega todo en una sola línea, separado por `;`:

```
DB_HOST=localhost;DB_PORT=3306;DB_NAME=logitrack;DB_USER=root;DB_PASSWORD=tu_contraseña
```

### 4. Ejecutar el backend

**Opción A, desde IntelliJ:** abre la carpeta `backend/` y ejecuta `LogitrackApplication`.

**Opción B, desde la terminal** (con las variables de entorno ya definidas):

```bash
cd backend
./mvnw spring-boot:run        # Linux / Mac
mvnw.cmd spring-boot:run      # Windows
```

La API queda disponible en `http://localhost:8080`.

### 5. Probar con Swagger

Abre `http://localhost:8080/swagger-ui.html` y sigue estos pasos:

1. Ejecuta `POST /auth/login` con uno de los usuarios de prueba.
2. Copia el `token` de la respuesta.
3. Pulsa **Authorize** y pega el token, sin la palabra `Bearer`.
4. Ya puedes probar el resto de endpoints.

**Usuarios de prueba** (vienen en `data.sql`):

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `empleado` | `empleado123` | EMPLEADO |

### 6. Ejecutar el frontend en local

1. Abre la carpeta `frontend/` en VS Code.
2. Clic derecho sobre `index.html` → **Open with Live Server**.
3. Inicia sesión con uno de los usuarios de prueba.

El backend tiene que estar encendido. La dirección de la API se cambia en `frontend/js/config.js`.

---

## Despliegue

| Parte | Dónde se despliega |
|---|---|
| Base de datos (MySQL) | Railway |
| Backend (Spring Boot) | Railway |
| Frontend (HTML/CSS/JS) | GitHub Pages |

### Backend y base de datos en Railway

1. Crea un proyecto en Railway con un servicio **MySQL** y ejecuta `schema.sql` y `data.sql` en esa base de datos.
2. Agrega un servicio desde este repositorio de GitHub con **Root Directory = `backend`**.
3. En las variables del servicio pon:
   - `DB_HOST=${{MySQL.MYSQLHOST}}`
   - `DB_PORT=${{MySQL.MYSQLPORT}}`
   - `DB_NAME=${{MySQL.MYSQLDATABASE}}`
   - `DB_USER=${{MySQL.MYSQLUSER}}`
   - `DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}`
   - `JWT_SECRET` con una clave propia
4. En *Settings → Networking* genera un dominio público, por ejemplo `https://springbootk4proyecto-production.up.railway.app`.

> Railway atiende por https pero le pasa la petición a la app por http. Por eso `application.properties` tiene `server.forward-headers-strategy=framework`: así Swagger arma las URLs con https y las pruebas funcionan desde el navegador.

### Frontend en GitHub Pages

1. En `frontend/js/config.js` cambia `API_URL` por la URL pública del backend en Railway y sube el cambio.
2. En GitHub entra a **Settings → Pages** y en **Source** elige **GitHub Actions**.
3. El workflow `.github/workflows/frontend-pages.yml` publica la carpeta `frontend/` cada vez que se sube un cambio en ella. También se puede lanzar a mano desde la pestaña **Actions**.
4. El frontend queda en `https://250930.github.io/Springbootk4_Proyecto/`.

> El backend ya permite peticiones desde `*.github.io` (CORS configurado en `SecurityConfig`).

---

## Ejemplos de endpoints

Todos los endpoints, menos `/auth/login` y `/auth/register`, necesitan el header:

```
Authorization: Bearer <token>
```

### Resumen de endpoints

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| POST | `/auth/login` | Iniciar sesión y obtener el token | Público |
| POST | `/auth/register` | Registrar un empleado | Público |
| GET | `/bodegas` | Listar bodegas | ADMIN, EMPLEADO |
| GET | `/bodegas/{id}` | Buscar una bodega | ADMIN, EMPLEADO |
| POST | `/bodegas` | Crear bodega | ADMIN |
| PUT | `/bodegas/{id}` | Actualizar bodega | ADMIN |
| DELETE | `/bodegas/{id}` | Eliminar bodega | ADMIN |
| GET | `/productos` | Listar productos | ADMIN, EMPLEADO |
| GET | `/productos/{id}` | Buscar un producto | ADMIN, EMPLEADO |
| GET | `/productos/stock-bajo?umbral=10` | Productos con stock menor al umbral | ADMIN, EMPLEADO |
| POST | `/productos` | Crear producto | ADMIN |
| PUT | `/productos/{id}` | Actualizar producto | ADMIN |
| DELETE | `/productos/{id}` | Eliminar producto | ADMIN |
| GET | `/inventario` | Stock de cada producto en cada bodega | ADMIN, EMPLEADO |
| GET | `/inventario/bodega/{id}` | Inventario y ocupación de una bodega | ADMIN, EMPLEADO |
| GET | `/inventario/producto/{id}` | En qué bodegas está un producto | ADMIN, EMPLEADO |
| POST | `/movimientos` | Registrar entrada, salida o transferencia | ADMIN, EMPLEADO |
| GET | `/movimientos` | Listar movimientos | ADMIN, EMPLEADO |
| GET | `/movimientos/{id}` | Buscar un movimiento | ADMIN, EMPLEADO |
| GET | `/movimientos/rango?inicio=2026-11-01&fin=2026-11-30` | Movimientos por rango de fechas | ADMIN, EMPLEADO |
| GET | `/movimientos/tipo/{tipo}` | Movimientos por tipo (ENTRADA, SALIDA, TRANSFERENCIA) | ADMIN, EMPLEADO |
| GET | `/auditorias` | Listar auditorías | ADMIN |
| GET | `/auditorias/{id}` | Buscar una auditoría | ADMIN |
| GET | `/auditorias/usuario/{username}` | Auditorías de un usuario | ADMIN |
| GET | `/auditorias/operacion/{tipo}` | Por operación (INSERT, UPDATE, DELETE) | ADMIN |
| GET | `/auditorias/entidad/{entidad}?entidadId=3` | Historial de una entidad | ADMIN |
| GET | `/reportes/resumen?top=5` | Stock por bodega y productos más movidos | ADMIN |

### Login

`POST /auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Respuesta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "username": "admin",
  "rol": "ADMIN",
  "expiraEnMinutos": 30
}
```

### Registrar un empleado

`POST /auth/register`. El usuario queda con rol EMPLEADO.

```json
{
  "nombre": "Juan Perez",
  "username": "jperez",
  "password": "clave123"
}
```

### Crear una bodega

`POST /bodegas` (solo ADMIN)

```json
{
  "nombre": "Bodega Sur",
  "ubicacion": "Cali - Zona Industrial Acopi",
  "capacidad": 2500,
  "encargado": "Maria Lopez"
}
```

Respuesta `201 Created`:

```json
{
  "id": 4,
  "nombre": "Bodega Sur",
  "ubicacion": "Cali - Zona Industrial Acopi",
  "capacidad": 2500,
  "encargado": "Maria Lopez"
}
```

### Crear un producto

`POST /productos` (solo ADMIN). El stock empieza en 0 y sube con una ENTRADA.

```json
{
  "nombre": "Disco SSD 1TB",
  "categoria": "Tecnologia",
  "precio": 320000.00
}
```

### Registrar movimientos

`POST /movimientos`. La fecha y el usuario los pone el sistema.

**Entrada** (solo bodega destino):

```json
{
  "tipo": "ENTRADA",
  "bodegaDestinoId": 1,
  "detalles": [
    { "productoId": 1, "cantidad": 10 },
    { "productoId": 4, "cantidad": 25 }
  ]
}
```

**Salida** (solo bodega origen):

```json
{
  "tipo": "SALIDA",
  "bodegaOrigenId": 1,
  "detalles": [ { "productoId": 3, "cantidad": 5 } ]
}
```

**Transferencia** (las dos bodegas):

```json
{
  "tipo": "TRANSFERENCIA",
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 2,
  "detalles": [ { "productoId": 3, "cantidad": 10 } ]
}
```

Respuesta `201 Created`:

```json
{
  "id": 7,
  "fecha": "2026-12-04T10:15:00",
  "tipo": "TRANSFERENCIA",
  "usuario": "admin",
  "bodegaOrigen": { "id": 1, "nombre": "Bodega Central" },
  "bodegaDestino": { "id": 2, "nombre": "Bodega Norte" },
  "detalles": [ { "id": 16, "productoId": 3, "producto": "Teclado mecanico", "cantidad": 10 } ],
  "totalUnidades": 10
}
```

### Productos con stock bajo

`GET /productos/stock-bajo?umbral=10`

```json
[
  { "id": 6, "nombre": "Escritorio en L", "categoria": "Mobiliario", "stock": 4, "precio": 950000.00 },
  { "id": 8, "nombre": "Impresora multifuncional", "categoria": "Tecnologia", "stock": 5, "precio": 1200000.00 }
]
```

### Auditoría de un producto

`GET /auditorias/entidad/Producto?entidadId=3` (solo ADMIN)

```json
[
  {
    "id": 15,
    "tipoOperacion": "UPDATE",
    "fechaHora": "2026-12-04T10:20:00",
    "usuario": "admin",
    "entidad": "Producto",
    "entidadId": 3,
    "valoresAnteriores": { "id": 3, "nombre": "Teclado mecanico", "categoria": "Accesorios", "stock": 70, "precio": 180000.00 },
    "valoresNuevos":     { "id": 3, "nombre": "Teclado mecanico", "categoria": "Accesorios", "stock": 70, "precio": 195000.00 }
  }
]
```

### Reporte de resumen

`GET /reportes/resumen?top=5` (solo ADMIN)

```json
{
  "fechaGeneracion": "2026-12-07T10:30:00",
  "totalBodegas": 3,
  "totalProductos": 8,
  "totalUnidades": 598,
  "totalMovimientos": 6,
  "stockPorBodega": [
    { "bodegaId": 1, "bodega": "Bodega Central", "capacidad": 5000, "stockTotal": 289, "porcentajeOcupacion": 5.78 }
  ],
  "productosMasMovidos": [
    { "productoId": 7, "producto": "Resma papel carta", "totalMovido": 500, "cantidadMovimientos": 3 }
  ]
}
```

### Errores

Todos los errores tienen el mismo formato:

```json
{
  "timestamp": "2026-12-04T20:15:30",
  "status": 400,
  "message": "Stock insuficiente de 'Mouse inalambrico' en la bodega 'Bodega Norte': disponible 8, solicitado 20",
  "errorCode": "BUSINESS_RULE_VIOLATION"
}
```

| Código | Cuándo pasa |
|---|---|
| 400 | Datos inválidos, stock insuficiente, capacidad superada |
| 401 | Sin token, token vencido o login incorrecto |
| 403 | El rol no tiene permiso (por ejemplo, un EMPLEADO creando una bodega) |
| 404 | La bodega, el producto o el movimiento no existe |
| 409 | Dato repetido o registro en uso |

---

## Swagger y pruebas

La documentación interactiva está en:

- Desplegado: https://springbootk4proyecto-production.up.railway.app/swagger-ui.html
- Local: http://localhost:8080/swagger-ui.html

Cómo probar:

1. En **POST /auth/login** pulsa *Try it out* → *Execute*. El cuerpo de ejemplo ya trae `admin` / `admin123`.
2. Copia el `token` de la respuesta.
3. Pulsa **Authorize**, pega el token y confirma. Desde ahí todos los endpoints mandan el header `Authorization: Bearer <token>`.

Estas capturas son de pruebas hechas contra el backend desplegado en Railway:

**Vista general de la API**

![Swagger](docs/capturas/01-swagger-inicio.jpg)

**Listar bodegas** – `GET /bodegas` → 200

![Listar bodegas](docs/capturas/02-listar-bodegas.jpg)

**Productos con stock bajo** – `GET /productos/stock-bajo?umbral=10` → 200

![Stock bajo](docs/capturas/03-stock-bajo.jpg)

**Registrar una entrada** – `POST /movimientos` con 10 mouses para Bodega Central → 201. El usuario y la fecha los pone el sistema.

![Entrada](docs/capturas/04-movimiento-entrada.jpg)

**Error de negocio** – una salida de 500 teclados de Bodega Norte, que solo tiene 30 → 400

![Stock insuficiente](docs/capturas/05-error-stock-insuficiente.jpg)

**Movimientos por rango de fechas** – `GET /movimientos/rango?inicio=2026-11-01&fin=2026-11-30` → 200

![Rango de fechas](docs/capturas/06-movimientos-rango-fechas.jpg)

**Auditoría automática** – `GET /auditorias/usuario/admin` → 200. Se ve el cambio que dejó la entrada anterior: el stock del mouse pasó de 8 a 18.

![Auditoría](docs/capturas/07-auditoria-por-usuario.jpg)

**Reporte de resumen** – `GET /reportes/resumen?top=5` → 200 (solo ADMIN)

![Reporte](docs/capturas/08-reporte-resumen.jpg)

**Sin token** – `GET /bodegas` sin autorizar → 401

![401](docs/capturas/09-error-401-sin-token.jpg)

---

## Frontend

La carpeta `frontend/` tiene una interfaz sencilla en **HTML, CSS y JavaScript puro** (sin librerías ni instalación) que consume la API con `fetch`.

- Publicada en GitHub Pages: https://250930.github.io/Springbootk4_Proyecto/
- La URL del backend está en `frontend/js/config.js`.
- Al iniciar sesión el token se guarda en `localStorage` y se manda en cada petición.
- El menú cambia según el rol: el EMPLEADO no ve Auditorías ni Reportes.

| Archivo | Para qué sirve |
|---|---|
| `index.html` | Login y registro |
| `panel.html` | Panel con el menú |
| `js/api.js` | Guarda la sesión y hace las peticiones con el token |
| `js/secciones/` | Una pantalla por módulo: inicio, bodegas, productos, inventario, movimientos, auditorías y reportes |

Más detalle en [frontend/README.md](frontend/README.md).

![Login del frontend](docs/capturas/10-frontend-login.jpg)
