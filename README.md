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

## Endpoints principales (resumen)

| Método | Ruta                       | Auth | Descripción                |
| ------ | -------------------------- | ---- | -------------------------- |
| POST   | /auth/register             | ❌    | Crear cuenta               |
| POST   | /auth/login                | ❌    | Obtener token JWT          |
| GET    | /parking                   | ✅    | Listar parqueaderos        |
| POST   | /parking                   | ✅    | Crear parqueadero          |
| PUT    | /parking/{id}              | ✅    | Editar parqueadero         |
| DELETE | /parking/{id}              | ✅    | Eliminar parqueadero       |
| POST   | /reservations              | ✅    | Reservar un parqueadero    |
| GET    | /reservations/user/{id}    | ✅    | Listar reservas de usuario |
| DELETE | /reservations/{id}         | ✅    | Cancelar reserva           |
