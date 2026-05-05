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
│   └── pom.xml
├── frontend/            # Proyecto Angular (se crea en Paso 9)
├── docker-compose.yml   # PostgreSQL en Docker
└── README.md
```

## Cómo levantar el proyecto en local

### 1. Levantar PostgreSQL
```bash
docker compose up -d
```

### 2. Levantar el backend
```bash
cd backend
./mvnw spring-boot:run         # Linux / macOS
.\mvnw.cmd spring-boot:run     # Windows PowerShell
```

El backend corre en `http://localhost:8080`.

### 3. Levantar el frontend (más adelante)
```bash
cd frontend
npm install
npm start
```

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
