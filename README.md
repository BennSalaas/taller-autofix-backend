# Taller AutoFix — Backend

API REST para la gestión de un taller mecánico y la venta de repuestos, desarrollada con **Spring Boot 3 (Java 21)**, **Spring Security + JWT** y **SQLite**. Se consume desde el frontend en React (Vite + Bootstrap 5).

Proyecto de la Evaluación Final Transversal — **DSY1104 Desarrollo Fullstack II**, Duoc UC.

- Frontend: https://github.com/BennSalaas/taller-autofix-frontend
- Backend: https://github.com/BennSalaas/taller-autofix-backend

---

## Tecnologías

| Área | Tecnología |
| :--- | :--- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5 (Web, Data JPA, Security, Validation) |
| Base de datos | SQLite (archivo local `autofix.db`, generado al iniciar) |
| Seguridad | Spring Security, JWT (jjwt 0.12), BCrypt |
| Documentación | Swagger UI (springdoc-openapi 2.8) |
| Utilidades | Lombok, Maven Wrapper |

## Requisitos previos

- **JDK 21** instalado (no cambiar `java.version` en el `pom.xml`).
- No necesitas instalar Maven: el proyecto incluye `mvnw`.
- No necesitas instalar ningún motor de base de datos: SQLite crea el archivo automáticamente.

## Ejecución

```bash
git clone https://github.com/BennSalaas/taller-autofix-backend.git
cd taller-autofix-backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

El servidor queda disponible en `http://localhost:8080`.

| Recurso | URL |
| :--- | :--- |
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |

Al primer arranque, `DataSeeder` crea las tablas y carga datos de prueba (usuarios, sucursales, servicios y repuestos). No crear otro `DataSeeder`.

## Variables de entorno

Los valores por defecto sirven **solo para desarrollo**. En cualquier otro entorno define tus propios valores.

| Variable | Descripción | Valor por defecto (solo desarrollo) |
| :--- | :--- | :--- |
| `JWT_SECRET` | Clave de firma de los tokens (mínimo 32 caracteres) | `clave-solo-para-desarrollo-cambiar-1234567890` |
| `ADMIN_USER` | Usuario administrador inicial | `admin` |
| `ADMIN_PASSWORD` | Contraseña del administrador inicial | `admin123` |

Ejemplo:

```bash
export JWT_SECRET="una-clave-larga-y-aleatoria-de-al-menos-32-caracteres"
export ADMIN_PASSWORD="otra-clave-segura"
./mvnw spring-boot:run
```

## Credenciales de prueba

| Rol | Usuario | Contraseña |
| :--- | :--- | :--- |
| Administrador | `admin` | `admin123` |
| Mecánico | `mecanico` | `mecanico123` |
| Cliente | *(se crea desde el registro)* | — |

## Arquitectura

```
src/main/java/com/autofix/backend
├── common/       CrudController, CrudService, Identificable, ApiExceptionHandler
├── config/       DataSeeder (datos iniciales)
├── controller/   Controladores REST
├── model/        Entidades JPA
├── repository/   Repositorios Spring Data
├── service/      Servicios de negocio
└── security/     SecurityConfig, JwtFilter, JwtService, UsuarioDetailsService
```

### Modelo de datos

Entidades principales: `Usuario`, `Cliente`, `Vehiculo`, `Mecanico`, `Sucursal`, `Servicio`, `Repuesto`, `OrdenTrabajo`, `DetalleRepuesto` y `SolicitudMovil`.

Relaciones clave:
- `Usuario` → `Cliente` (un usuario de rol CLIENTE se asocia a un cliente).
- `Vehiculo` → `Cliente`.
- `OrdenTrabajo` → `Vehiculo`, con referencias a mecánico, sucursal y servicio.
- `DetalleRepuesto` → `OrdenTrabajo` (líneas de repuestos de cada orden).

## Autenticación y roles

La autenticación usa **JWT** enviado en el header:

```
Authorization: Bearer <token>
```

El token se obtiene en `POST /api/auth/login` y tiene una duración de 8 horas.

| Rol | Alcance |
| :--- | :--- |
| `ADMIN` | Acceso total: CRUD de repuestos, servicios, sucursales, mecánicos, clientes, vehículos, órdenes y usuarios |
| `MECANICO` | Ve y gestiona solo las órdenes asignadas a él; atiende solicitudes a domicilio; consulta el catálogo de repuestos |
| `CLIENTE` | Registra solicitudes a domicilio, consulta y paga sus órdenes |

## Endpoints

### Públicos

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | `/api/auth/login` | Inicia sesión y devuelve token, usuario y rol |
| POST | `/api/auth/register` | Registra un cliente nuevo |
| GET | `/api/servicios/**` | Lista y consulta servicios |
| GET | `/api/sucursales/**` | Lista y consulta sucursales |

### CRUD (solo `ADMIN`)

Cada recurso expone `GET /`, `GET /{id}`, `POST /`, `PUT /{id}` y `DELETE /{id}`:

`/api/repuestos` · `/api/servicios` · `/api/sucursales` · `/api/mecanicos` · `/api/clientes` · `/api/vehiculos` · `/api/ordenes` · `/api/detalle-repuestos`

Además: `POST /api/usuarios/mecanico` crea una cuenta de mecánico.

### Flujo de órdenes y solicitudes

| Método | Ruta | Roles | Descripción |
| :--- | :--- | :--- | :--- |
| GET | `/api/ordenes/mias` | MECANICO, ADMIN | Órdenes del mecánico autenticado |
| PATCH | `/api/ordenes/{id}/estado` | MECANICO, ADMIN | Cambia el estado de la orden |
| GET | `/api/mecanico/repuestos` | MECANICO, ADMIN | Catálogo de repuestos |
| GET | `/api/mecanico/ordenes/{id}` | MECANICO, ADMIN | Detalle de una orden |
| POST | `/api/mecanico/ordenes/{id}/repuestos` | MECANICO, ADMIN | Agrega un repuesto a la orden |
| DELETE | `/api/mecanico/ordenes/{id}/repuestos/{detalleId}` | MECANICO, ADMIN | Quita un repuesto de la orden |
| PUT | `/api/mecanico/ordenes/{id}/mano-obra` | MECANICO, ADMIN | Define el monto de mano de obra |
| POST | `/api/mecanico/solicitudes/{id}/aceptar` | MECANICO, ADMIN | Acepta una solicitud y crea la orden |
| GET | `/api/solicitudes-movil` | MECANICO, ADMIN | Lista todas las solicitudes |
| PATCH | `/api/solicitudes-movil/{id}/estado` | MECANICO, ADMIN | Cambia el estado de una solicitud |
| POST | `/api/solicitudes-movil` | CLIENTE, ADMIN | Crea una solicitud a domicilio |
| GET | `/api/solicitudes-movil/mias` | CLIENTE, ADMIN | Solicitudes del cliente autenticado |
| GET | `/api/cliente/ordenes` | CLIENTE, ADMIN | Órdenes del cliente autenticado |
| POST | `/api/cliente/ordenes/{id}/pagar` | CLIENTE, ADMIN | Paga una orden (pago simulado) |

> **Pago simulado:** el número de tarjeta debe tener entre 13 y 19 dígitos. Si termina en `0`, el pago es rechazado (HTTP 402), para poder probar el flujo de error.

### Estados de una orden

`Pendiente` → `En Proceso` → `Listo` → `Entregado` → `Pagada`

Una orden pagada no puede modificarse.

## Manejo de errores

`ApiExceptionHandler` devuelve siempre un JSON con el campo `message`:

| Código | Situación |
| :--- | :--- |
| 400 | Datos inválidos o campos obligatorios faltantes |
| 401 | Credenciales incorrectas o token ausente/inválido |
| 403 | Orden o recurso que no pertenece al usuario |
| 404 | Registro no encontrado |
| 409 | Dato duplicado, registro en uso u orden ya pagada |
| 402 | Pago rechazado |

## Documentación con Swagger

Con el backend en ejecución, abre http://localhost:8080/swagger-ui.html para ver y probar los endpoints.

## Pruebas

```bash
./mvnw test
```

## Frontend

El frontend (React 19, Vite, Bootstrap 5 y pruebas con Jasmine + Karma) está en un repositorio aparte:

```bash
git clone https://github.com/BennSalaas/taller-autofix-frontend.git
cd taller-autofix-frontend
npm install
npm run dev      # http://localhost:5173
npm test         # pruebas unitarias con Karma
```

El backend permite CORS únicamente desde `http://localhost:5173` y `http://127.0.0.1:5173`.

## Flujo de trabajo con Git

- Antes de subir cambios, ejecutar `git pull origin main`.
- Escribir mensajes de commit claros que describan el cambio.
- No subir `autofix.db`, `target/` ni `.idea/` (ya están en `.gitignore`).

## Mejoras planificadas

- Versionar las rutas de la API (`/api/v1/...`).
- Agregar renovación de token (`/api/v1/auth/refresh`).
- Mover la lógica de órdenes desde `OrdenFlujoController` a una clase de servicio.
- Ampliar las pruebas unitarias del backend (flujo de órdenes y pago).
- Configurar el esquema de seguridad Bearer en Swagger para probar endpoints protegidos.
