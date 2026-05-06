# Smart City: Control Inteligente de Estacionamientos

Sistema web para reservar plazas de parqueadero en una ciudad inteligente.
Backend en **Spring Boot 3** + JWT, frontend en **Angular 21**, base de datos
**PostgreSQL** en Docker, despliegue en **AWS EC2**.

## Stack

| Capa       | Tecnología                  |
| ---------- | --------------------------- |
| Frontend   | Angular 21 + TypeScript     |
| Backend    | Spring Boot 3.5 (Java 17)   |
| Seguridad  | Spring Security + JWT       |
| ORM        | Spring Data JPA / Hibernate |
| BD         | PostgreSQL 16               |
| Build      | Maven Wrapper (mvnw)        |
| Contenedor | Docker / docker-compose     |
| Despliegue | AWS EC2 (free tier)         |

## Estructura del repositorio

```
preparcial/
├── backend/             # Proyecto Spring Boot
│   ├── src/main/java/com/smartcity/parking/
│   │   ├── controller/  # endpoints REST
│   │   ├── service/     # lógica de negocio
│   │   ├── repository/  # acceso a BD (JPA)
│   │   ├── model/       # entidades JPA
│   │   ├── dto/         # objetos de transporte
│   │   ├── security/    # JWT + filtros
│   │   ├── config/      # configuraciones
│   │   └── exception/   # manejo global de errores
│   ├── Dockerfile       # imagen multistage Maven -> JRE alpine
│   └── pom.xml
├── frontend/            # Proyecto Angular 21 + Tailwind
│   ├── src/
│   ├── Dockerfile       # imagen multistage Node build -> Nginx
│   └── nginx.conf       # SPA fallback + reverse proxy /api -> backend
├── docker-compose.yml   # db + backend + frontend
├── .env.example         # variables de entorno (copiar a .env)
└── README.md
```

## Cómo levantar el proyecto

### Opción A — Todo en Docker (recomendado)

```bash
cp .env.example .env       # editar valores antes de prod
docker compose up -d --build
```

Luego:

| Servicio  | URL                       |
| --------- | ------------------------- |
| Frontend  | http://localhost          |
| Backend   | http://localhost:8080     |
| Postgres  | localhost:5432            |

El frontend en producción consume `/api/*` y Nginx hace proxy reverso al
servicio `backend` interno, así que **no hay CORS** ni IPs hardcodeadas.

#### Cuenta admin por defecto

El backend siembra un usuario admin al arrancar (idempotente):

| Email                   | Password   | Rol   |
| ----------------------- | ---------- | ----- |
| `admin@smartcity.com`   | `admin123` | ADMIN |

Cámbialo en producción vía `ADMIN_EMAIL` y `ADMIN_PASSWORD` en el `.env`.

> **Si cambias `POSTGRES_PASSWORD` después del primer arranque**, debes
> recrear el volumen porque Postgres solo lo aplica en la inicialización:
> `docker compose down && docker volume rm preparcial_smartcity_data && docker compose up -d`

### Opción B — Desarrollo local (sin Docker para front/back)

```bash
# 1. Solo la base de datos
docker compose up -d db

# 2. Backend
cd backend
.\mvnw.cmd spring-boot:run     # Windows PowerShell
./mvnw spring-boot:run         # Linux / macOS

# 3. Frontend (otra terminal)
cd frontend
npm install
npm start                       # http://localhost:4200
```

En modo dev el frontend usa `environment.ts` con `apiUrl: http://localhost:8080`.

## Roles y autorización

Hay dos roles: **USER** (default al registrarse) y **ADMIN** (sembrado al
arrancar). El JWT incluye un claim `role` y el frontend lo expone como un
signal `isAdmin` para mostrar/ocultar acciones de administración.

| Acción                              | USER | ADMIN |
| ----------------------------------- | :--: | :---: |
| Registrarse / loguearse             |  ✅  |  ✅   |
| Listar parqueaderos                 |  ✅  |  ✅   |
| Crear / editar / borrar parqueadero |  ❌  |  ✅   |
| Reservar / cancelar reserva         |  ✅  |  ✅   |

## Despliegue en AWS EC2

Guía paso a paso (instancia, security group, instalación Docker, swap,
clonar repo, `.env`, levantar stack, troubleshooting):

📘 **[DEPLOYMENT.md](./DEPLOYMENT.md)**

## Endpoints principales (resumen)

Las rutas mostradas son **internas** (las que expone Spring). Desde el
browser, todo va prefijado con `/api/` (Nginx hace el strip al hacer proxy).

| Método | Ruta                       | Auth     | Descripción                |
| ------ | -------------------------- | -------- | -------------------------- |
| POST   | /auth/register             | ❌       | Crear cuenta (rol USER)    |
| POST   | /auth/login                | ❌       | Obtener token JWT          |
| GET    | /parking                   | USER+    | Listar parqueaderos        |
| POST   | /parking                   | ADMIN    | Crear parqueadero          |
| PUT    | /parking/{id}              | ADMIN    | Editar parqueadero         |
| DELETE | /parking/{id}              | ADMIN    | Eliminar parqueadero       |
| POST   | /reservations              | USER+    | Reservar un parqueadero    |
| GET    | /reservations/user/{id}    | USER+    | Listar reservas de usuario |
| DELETE | /reservations/{id}         | USER+    | Cancelar reserva           |

> `USER+` significa "cualquier usuario autenticado" (USER o ADMIN).
