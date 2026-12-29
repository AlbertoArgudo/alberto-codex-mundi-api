# Codex Mundi API

API REST para organizar universos de ficción (worldbuilding): universos, entradas, etiquetas, palabras clave, relaciones e historial inmutable de versiones.

## Tecnologías y versiones

- **Java:** 21
- **Spring Boot:** 4.2.1 (Web MVC, Data JPA, Validation, Flyway)
- **Base de datos:** PostgreSQL 16
- **Migraciones:** Flyway (`V1` a `V6`)
- **Build:** Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **CI:** GitHub Actions (`.github/workflows/ci.yml`)

## Requisitos previos

- JDK 21
- PostgreSQL 16 (local o mediante Docker Compose)

## Configuración

Copia `.env.example` y define las variables de entorno:

```powershell
$env:DB_USER="codex_user"
$env:DB_PASSWORD="change_me"
```

## Levantar PostgreSQL con Docker Compose

```powershell
docker compose up -d
```

## Ejecutar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

Al arrancar, Flyway aplica automáticamente las migraciones en `src/main/resources/db/migration/`.

## Ejecutar pruebas

```powershell
.\mvnw.cmd test
```

## Endpoints actuales (`/api/v1`)

### Salud
- `GET /api/v1/health`

### Universos
- `POST /api/v1/universes`
- `GET /api/v1/universes`
- `GET /api/v1/universes/{universeId}`
- `PUT /api/v1/universes/{universeId}`
- `DELETE /api/v1/universes/{universeId}`

### Entradas
- `POST /api/v1/universes/{universeId}/entries`
- `GET /api/v1/universes/{universeId}/entries`
- `GET /api/v1/universes/{universeId}/entries/{entryId}`
- `PUT /api/v1/universes/{universeId}/entries/{entryId}`
- `DELETE /api/v1/universes/{universeId}/entries/{entryId}`

### Versiones (historial inmutable)
- `GET /api/v1/universes/{universeId}/entries/{entryId}/versions`
- `GET /api/v1/universes/{universeId}/entries/{entryId}/versions/{versionNumber}`
- `POST /api/v1/universes/{universeId}/entries/{entryId}/versions/{versionNumber}/restore`

### Relaciones
- `POST /api/v1/universes/{universeId}/entries/{sourceEntryId}/relations`
- `GET /api/v1/universes/{universeId}/entries/{sourceEntryId}/relations`

Tipos soportados: `ALLIED_WITH` (simétrica y normalizada), `MEMBER_OF` (dirigida) y `PART_OF` (dirigida y sin ciclos).

### Etiquetas
- `POST /api/v1/universes/{universeId}/tags`
- `GET /api/v1/universes/{universeId}/tags`
- `DELETE /api/v1/universes/{universeId}/tags/{tagId}`

### Palabras clave
- `POST /api/v1/universes/{universeId}/entries/{entryId}/keywords`
- `GET /api/v1/universes/{universeId}/entries/{entryId}/keywords`
- `DELETE /api/v1/universes/{universeId}/entries/{entryId}/keywords/{keywordId}`

## Estado actual y limitaciones conocidas

- El modelo de datos de `users` y `universe_members` (`OWNER`, `EDITOR`, `READER`) ya está creado en `V6__create_users_and_members.sql`, pendiente de conectar con Spring Security + JWT.
- Pendientes también: documentación OpenAPI/Swagger, cobertura JaCoCo, importación/exportación JSON y el frontend separado en React + TypeScript.
