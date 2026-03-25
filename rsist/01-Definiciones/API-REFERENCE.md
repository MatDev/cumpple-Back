# CUMPPLE BACKEND — REFERENCIA COMPLETA DE APIs
# Versión: 1.0 | Fecha: 2026-03-25
# Para uso del equipo de frontend y desarrollo
#
# ÍNDICE
#   1. Convenciones Generales
#   2. Autenticación (auth-service)
#   3. Usuarios y Parejas (user-service)
#   4. Calendario y Ciclos (calendar-service)
#   5. Lista de Tareas (todo-service)
#   6. Arquitectura General
#   7. Modelos de Datos Completos
#   8. Códigos de Error Estándar
# ============================================================


================================================================================
1. CONVENCIONES GENERALES
================================================================================

BASE URL (Gateway)
  http://localhost:8080

AUTENTICACIÓN
  Todas las rutas (salvo las públicas) requieren el header:
    Authorization: Bearer <access_token>

  El Gateway valida el JWT y añade automáticamente a los microservicios:
    X-User-Id:    <uuid del usuario>
    X-Couple-Id:  <uuid de la pareja> (vacío si el usuario no tiene pareja)
    X-User-Email: <email del usuario>

  El frontend NUNCA envía X-User-Id ni X-Couple-Id manualmente.
  Esos headers son solo para comunicación interna.

FORMATO
  Content-Type: application/json  (salvo upload de imágenes)
  Fechas:       ISO 8601 → "2026-03-25"
  Timestamps:   ISO 8601 → "2026-03-25T14:30:00"
  IDs:          UUID v4  → "550e8400-e29b-41d4-a716-446655440000"

RUTAS PÚBLICAS (no requieren token)
  POST /api/auth/login
  POST /api/auth/register
  GET  /api/auth/oauth/providers/enabled

SWAGGER UI (por microservicio, acceso directo al contenedor)
  auth-service:     http://localhost:8081/swagger-ui.html
  user-service:     http://localhost:8082/swagger-ui.html
  calendar-service: http://localhost:8084/swagger-ui.html
  todo-service:     http://localhost:8085/swagger-ui.html


================================================================================
2. AUTH SERVICE — Autenticación y Tokens
================================================================================

Puerto directo: 8081
Prefijo en Gateway: /api/auth/**
Base de datos: cumpple_auth

--------------------------------------------------------------------------------
2.1 REGISTRO DE USUARIO
--------------------------------------------------------------------------------

  POST /api/auth/register

  Body (JSON):
  {
    "email":       "usuario@email.com",   // requerido, único
    "password":    "miPassword123",       // requerido, mínimo 8 caracteres
    "displayName": "Juan Pérez"           // requerido, máximo 100 caracteres
  }

  Respuesta 201 Created:
  {
    "accessToken":  "eyJhbGci...",
    "refreshToken": "550e8400-e29b-...",
    "tokenType":    "Bearer",
    "expiresIn":    3600,                 // segundos (1 hora)
    "userId":       "550e8400-e29b-...",
    "email":        "usuario@email.com",
    "displayName":  "Juan Pérez"
  }

  Errores:
    400 → email inválido, password muy corto, displayName vacío
    409 → "El email ya está registrado"

--------------------------------------------------------------------------------
2.2 LOGIN
--------------------------------------------------------------------------------

  POST /api/auth/login

  Body (JSON):
  {
    "email":    "usuario@email.com",
    "password": "miPassword123"
  }

  Respuesta 200 OK: (mismo esquema que register)
  {
    "accessToken":  "eyJhbGci...",
    "refreshToken": "550e8400-e29b-...",
    "tokenType":    "Bearer",
    "expiresIn":    3600,
    "userId":       "550e8400-e29b-...",
    "email":        "usuario@email.com",
    "displayName":  "Juan Pérez"
  }

  Errores:
    400 → campos vacíos / formato inválido
    401 → "Credenciales inválidas"
    403 → "Cuenta deshabilitada"

--------------------------------------------------------------------------------
2.3 RENOVAR ACCESS TOKEN
--------------------------------------------------------------------------------

  POST /api/auth/refresh
  (No requiere Authorization header)

  Body (JSON):
  {
    "refreshToken": "550e8400-e29b-..."
  }

  Respuesta 200 OK: (mismo esquema que login)

  Errores:
    401 → "Refresh token inválido o expirado"

  Notas:
    - El refresh token tiene duración de 30 días.
    - Al renovar, el token anterior queda revocado y se emite uno nuevo.
    - Guardar siempre el nuevo refreshToken recibido.

--------------------------------------------------------------------------------
2.4 LOGOUT
--------------------------------------------------------------------------------

  POST /api/auth/logout
  Headers: Authorization: Bearer <access_token>

  Respuesta 204 No Content

  Notas:
    - Revoca TODOS los refresh tokens del usuario.
    - El frontend debe eliminar ambos tokens del almacenamiento local.

--------------------------------------------------------------------------------
2.5 ESTRUCTURA DEL JWT (access token)
--------------------------------------------------------------------------------

  Claims incluidos:
    sub         → userId (UUID)
    email       → email del usuario
    displayName → nombre del usuario
    coupleId    → UUID de la pareja (null si no tiene pareja aún)
    iat         → issued at (timestamp)
    exp         → expiration (timestamp, +1 hora)

  El frontend puede decodificar el JWT (sin verificar) para leer coupleId
  y saber si el usuario ya tiene pareja vinculada.

--------------------------------------------------------------------------------
2.6 PROVEEDORES OAUTH (configuración)
--------------------------------------------------------------------------------

  GET /api/auth/oauth/providers/enabled
  (Público — sin token)

  Respuesta 200 OK:
  [
    {
      "providerName": "google",
      "enabled":      true,
      "authUrl":      "https://accounts.google.com/o/oauth2/auth",
      "scopes":       "openid email profile"
    }
  ]

  GET  /api/auth/oauth/providers          → Listar todos (admin)
  PUT  /api/auth/oauth/providers/{name}   → Crear/actualizar proveedor (admin)


================================================================================
3. USER SERVICE — Perfiles y Parejas
================================================================================

Puerto directo: 8082
Prefijo en Gateway: /api/users/**
Base de datos: cumpple_users

--------------------------------------------------------------------------------
3.1 PERFIL DE USUARIO
--------------------------------------------------------------------------------

  POST /api/users/profile
  Headers: Authorization: Bearer <token>

  Body (JSON):
  {
    "displayName": "Juan Pérez",           // requerido
    "avatarUrl":   "https://..."           // opcional
  }

  Respuesta 201 Created:
  {
    "id":          "550e8400-...",
    "displayName": "Juan Pérez",
    "avatarUrl":   "https://...",
    "coupleId":    null,                   // null hasta vincularse
    "createdAt":   "2026-03-25T10:00:00",
    "updatedAt":   "2026-03-25T10:00:00"
  }

  ----

  GET /api/users/profile
  Headers: Authorization: Bearer <token>

  Respuesta 200 OK: (mismo esquema)

  ----

  PUT /api/users/profile
  Headers: Authorization: Bearer <token>

  Body (JSON): (mismo que POST)
  Respuesta 200 OK: (mismo esquema)

--------------------------------------------------------------------------------
3.2 GESTIÓN DE PAREJA
--------------------------------------------------------------------------------

  FLUJO COMPLETO:
    1. Usuario A crea la pareja  → obtiene link de invitación
    2. Usuario A envía el link a Usuario B (WhatsApp, etc.)
    3. Usuario B abre el link / llama al endpoint de unirse
    4. Ambos obtienen coupleId en su JWT (deben pedir token renovado)

  ----

  POST /api/users/couples
  Headers: Authorization: Bearer <token>
  (Crea la pareja y genera el primer link de invitación)

  Respuesta 201 Created:
  {
    "inviteUrl":  "http://localhost:8080/api/users/couples/join/abc123xyz",
    "token":      "abc123xyz",
    "expiresAt":  "2026-03-27T10:00:00",    // 48 horas de vigencia
    "coupleId":   "550e8400-..."
  }

  ----

  GET /api/users/couples/me
  Headers: Authorization: Bearer <token>

  Respuesta 200 OK:
  {
    "id":          "550e8400-...",
    "memberOneId": "aaaa-...",
    "memberTwoId": "bbbb-...",             // null si aún espera al segundo miembro
    "status":      "ACTIVE",              // PENDING | ACTIVE | DISSOLVED
    "createdAt":   "2026-03-25T10:00:00"
  }

  ----

  POST /api/users/couples/invite
  Headers: Authorization: Bearer <token>
  (Genera un nuevo link de invitación, invalida el anterior)

  Respuesta 200 OK: (mismo esquema que crear pareja)

  ----

  POST /api/users/couples/join/{token}
  Headers: Authorization: Bearer <token>
  (Usuario B acepta la invitación)
  Parámetro: token = el token del link de invitación

  Respuesta 200 OK:
  {
    "id":          "550e8400-...",
    "memberOneId": "aaaa-...",
    "memberTwoId": "bbbb-...",
    "status":      "ACTIVE",
    "createdAt":   "2026-03-25T10:00:00"
  }

  IMPORTANTE: Tras unirse, el frontend debe llamar a POST /api/auth/refresh
  para obtener un nuevo accessToken que incluya el coupleId en el JWT.

  ----

  DELETE /api/users/couples/leave
  Headers: Authorization: Bearer <token>

  Respuesta 204 No Content

  Errores comunes:
    400 → Link expirado o ya usado
    404 → Pareja no encontrada
    409 → El usuario ya tiene pareja


================================================================================
4. CALENDAR SERVICE — Ciclos Menstruales y Actividad Sexual
================================================================================

Puerto directo: 8084
Prefijo en Gateway: /api/calendar/**
Base de datos: cumpple_calendar
Swagger: http://localhost:8084/swagger-ui.html

REQUISITO: El usuario debe tener coupleId en su JWT (haber completado la vinculación).

--------------------------------------------------------------------------------
4.1 CICLOS MENSTRUALES
--------------------------------------------------------------------------------

  POST /api/calendar/cycles
  Headers: Authorization: Bearer <token>

  Body (JSON):
  {
    "startDate":              "2026-03-01",   // requerido
    "endDate":                "2026-03-05",   // opcional (null si ciclo activo)
    "approximateDurationDays": 5,             // opcional, días de sangrado
    "notes":                  "Dolor leve"   // opcional
  }

  Respuesta 201 Created:
  {
    "id":                      "550e8400-...",
    "coupleId":                "aaaa-...",
    "startDate":               "2026-03-01",
    "endDate":                 "2026-03-05",
    "approximateDurationDays": 5,
    "notes":                   "Dolor leve",
    "createdBy":               "bbbb-...",
    "updatedBy":               null,
    "createdAt":               "2026-03-25T10:00:00",
    "updatedAt":               null
  }

  ----

  GET /api/calendar/cycles
  Headers: Authorization: Bearer <token>

  Respuesta 200 OK: (array del mismo esquema, ordenado por startDate DESC)

  ----

  GET /api/calendar/cycles/current
  Headers: Authorization: Bearer <token>
  (Devuelve el ciclo activo: el más reciente sin endDate)

  Respuesta 200 OK: (objeto del mismo esquema)
  Error 404: "No hay ciclo activo registrado"

  ----

  GET /api/calendar/cycles/{id}
  Respuesta 200 OK: (objeto del mismo esquema)

  ----

  PUT /api/calendar/cycles/{id}
  Body: (mismo que POST)
  Respuesta 200 OK: (objeto actualizado)

  ----

  DELETE /api/calendar/cycles/{id}
  Respuesta 204 No Content

--------------------------------------------------------------------------------
4.2 PREDICCIÓN DE PRÓXIMA REGLA  [NUEVO — R1 actualizado]
--------------------------------------------------------------------------------

  GET /api/calendar/cycles/prediction
  Headers: Authorization: Bearer <token>

  Respuesta 200 OK:
  {
    "predictedNextStartDate":   "2026-04-22",   // fecha a MARCAR en el calendario
    "averageCycleLengthDays":   28,             // días promedio entre inicio de ciclos
    "averagePeriodDurationDays": 5,             // días promedio de sangrado
    "cyclesAnalyzed":           4,              // ciclos usados para calcular
    "sufficientData":           true,           // false si < 2 ciclos (usa 28d por defecto)
    "lastCycleStartDate":       "2026-03-25"    // inicio del último ciclo registrado
  }

  Errores:
    404 → "No hay ciclos registrados para calcular la predicción"

  Notas para el frontend:
    - Si sufficientData = false, mostrar aviso "Necesitamos más historial para
      una predicción precisa. Registra al menos 2 ciclos."
    - predictedNextStartDate es la fecha exacta para pintar en el calendario.
    - Se puede calcular el rango del próximo sangrado como:
        inicio: predictedNextStartDate
        fin:    predictedNextStartDate + averagePeriodDurationDays días

--------------------------------------------------------------------------------
4.3 ACTIVIDADES SEXUALES
--------------------------------------------------------------------------------

  POST /api/calendar/activities
  Headers: Authorization: Bearer <token>

  Body (JSON):
  {
    "activityDate": "2026-03-20",   // requerido
    "usedCondom":   true,           // requerido
    "tookPill":     false,          // requerido
    "notes":        "Notas"         // opcional
  }

  Respuesta 201 Created:
  {
    "id":           "550e8400-...",
    "coupleId":     "aaaa-...",
    "activityDate": "2026-03-20",
    "usedCondom":   true,
    "tookPill":     false,
    "notes":        "Notas",
    "createdBy":    "bbbb-...",
    "updatedBy":    null,
    "createdAt":    "2026-03-25T10:00:00",
    "updatedAt":    null
  }

  ----

  GET /api/calendar/activities
  Respuesta 200 OK: (array del mismo esquema)

  ----

  GET /api/calendar/activities/by-date?from=2026-01-01&to=2026-03-31
  (Filtrar por rango de fechas)
  Respuesta 200 OK: (array filtrado)

  ----

  GET    /api/calendar/activities/{id}   → 200 OK
  PUT    /api/calendar/activities/{id}   → 200 OK  (mismo body que POST)
  DELETE /api/calendar/activities/{id}   → 204 No Content


================================================================================
5. TODO SERVICE — Lista de Tareas de la Pareja
================================================================================

Puerto directo: 8085
Prefijo en Gateway: /api/todos/**
Base de datos: cumpple_todos
Swagger: http://localhost:8085/swagger-ui.html

AISLAMIENTO: Cada pareja solo ve sus propias tareas (filtro por coupleId del JWT).

--------------------------------------------------------------------------------
5.1 TAREAS (CRUD)
--------------------------------------------------------------------------------

  POST /api/todos
  Headers: Authorization: Bearer <token>

  Body (JSON):
  {
    "title":         "Comprar flores",       // requerido, máx 255 caracteres
    "description":   "Rosas rojas para...", // opcional
    "status":        "PENDING",             // opcional: PENDING (default) | DONE
    "estimatedDate": "2026-03-28"           // opcional, fecha estimada de realización
  }

  Respuesta 201 Created:
  {
    "id":            "550e8400-...",
    "coupleId":      "aaaa-...",
    "title":         "Comprar flores",
    "description":   "Rosas rojas para...",
    "status":        "PENDING",
    "estimatedDate": "2026-03-28",
    "images":        [],                    // imágenes adjuntas (ver sección 5.2)
    "createdBy":     "bbbb-...",
    "updatedBy":     null,
    "createdAt":     "2026-03-25T10:00:00",
    "updatedAt":     null
  }

  ----

  GET /api/todos
  GET /api/todos?status=PENDING
  GET /api/todos?status=DONE
  Headers: Authorization: Bearer <token>

  Respuesta 200 OK:
  [
    {
      "id":            "550e8400-...",
      "title":         "Comprar flores",
      "status":        "PENDING",
      "estimatedDate": "2026-03-28",
      "images":        [ { ... } ],
      ...
    }
  ]

  ----

  GET /api/todos/{id}
  Respuesta 200 OK: (objeto completo con imágenes)

  ----

  PUT /api/todos/{id}
  Body (JSON): (mismo que POST — todos los campos)
  Respuesta 200 OK: (objeto actualizado)

  Notas:
    - Para marcar como hecha: { "title": "...", "status": "DONE" }
    - Para cambiar fecha estimada: incluir "estimatedDate": "2026-04-01"
    - Para quitar fecha: "estimatedDate": null

  ----

  DELETE /api/todos/{id}
  Respuesta 204 No Content
  (Elimina la tarea Y todas sus imágenes del disco)

--------------------------------------------------------------------------------
5.2 IMÁGENES ADJUNTAS A TAREAS
--------------------------------------------------------------------------------

  POST /api/todos/{id}/images
  Headers:
    Authorization: Bearer <token>
    Content-Type: multipart/form-data
  Form field: file = <archivo de imagen>
  Límite de tamaño: 10 MB por imagen

  Respuesta 201 Created:
  {
    "id":               "660e8400-...",
    "imageUrl":         "http://localhost:8080/api/todos/images/todos/{todoId}/filename.jpg",
    "originalFilename": "foto.jpg",
    "contentType":      "image/jpeg",
    "fileSize":         204800,         // bytes
    "uploadedBy":       "bbbb-...",
    "uploadedAt":       "2026-03-25T10:05:00"
  }

  ----

  DELETE /api/todos/{id}/images/{imageId}
  Respuesta 204 No Content
  (Elimina la imagen del registro y del disco)

  Notas para el frontend:
    - imageUrl es la URL directa para mostrar la imagen en el cliente.
    - Formatos recomendados: JPEG, PNG, WEBP, GIF.
    - Múltiples imágenes: llamar al endpoint una vez por cada imagen.
    - Las imágenes se incluyen automáticamente en GET /api/todos y GET /api/todos/{id}.


================================================================================
6. ARQUITECTURA GENERAL
================================================================================

  TOPOLOGÍA DE SERVICIOS
  ┌─────────────────────────────────────────────────────────────┐
  │                        CLIENTE (Frontend)                   │
  └──────────────────────────┬──────────────────────────────────┘
                             │ HTTP  :8080
  ┌──────────────────────────▼──────────────────────────────────┐
  │                     API GATEWAY                             │
  │                   (gateway-service)                         │
  │  • Valida JWT (HS256)                                       │
  │  • Inyecta X-User-Id, X-Couple-Id, X-User-Email            │
  │  • Enruta por prefijo de path                               │
  │  • CORS habilitado para todos los orígenes                  │
  └──┬──────────┬──────────┬──────────┬────────────────────────┘
     │:8081     │:8082     │:8084     │:8085
  ┌──▼──┐   ┌──▼──┐   ┌───▼───┐  ┌───▼───┐
  │auth │   │user │   │cal.   │  │todo   │
  │svc  │   │svc  │   │svc    │  │svc    │
  └──┬──┘   └──┬──┘   └───┬───┘  └───┬───┘
     │         │           │          │
  ┌──▼─────────▼───────────▼──────────▼─────────────────────────┐
  │               PostgreSQL :5432                               │
  │  cumpple_auth | cumpple_users | cumpple_calendar | cumpple_todos │
  └──────────────────────────────────────────────────────────────┘

  ┌──────────────────────────────────────────────────────────────┐
  │              INFRAESTRUCTURA                                 │
  │  config-service :8888   → Spring Cloud Config (nativo)      │
  │  eureka-service :8761   → Service Discovery                 │
  └──────────────────────────────────────────────────────────────┘

  RUTEO EN EL GATEWAY
    /api/auth/**      → auth-service     (lb://auth-service)
    /api/users/**     → user-service     (lb://user-service)
    /api/calendar/**  → calendar-service (lb://calendar-service)
    /api/todos/**     → todo-service     (lb://todo-service)

  STACK TECNOLÓGICO
    Lenguaje:     Java 17
    Framework:    Spring Boot 3.2.3
    Cloud:        Spring Cloud 2023.0.0 (Eureka, Config, Gateway)
    ORM:          Spring Data JPA + Hibernate
    DB:           PostgreSQL 16
    Migraciones:  Flyway
    Seguridad:    Spring Security + JWT (JJWT 0.12.3, HS256)
    Docs API:     springdoc-openapi 2.3.0 (Swagger UI)
    Build:        Maven (multi-módulo)
    Deploy:       Docker + Docker Compose

  FLUJO DE AUTENTICACIÓN COMPLETO
    1. POST /api/auth/register  → recibe accessToken + refreshToken
    2. POST /api/users/profile  → crea perfil de usuario
    3. POST /api/users/couples  → crea pareja, recibe inviteUrl
    4. (Pareja) abre inviteUrl  → POST /api/users/couples/join/{token}
    5. POST /api/auth/refresh   → nuevo token con coupleId embebido
    6. A partir de aquí puede usar /api/calendar/** y /api/todos/**


================================================================================
7. MODELOS DE DATOS COMPLETOS
================================================================================

AUTH SERVICE (cumpple_auth)
  ┌─────────────────────────────────────────────────────┐
  │ user_credentials                                    │
  │   id            UUID  PK                            │
  │   email         VARCHAR(255) UNIQUE NOT NULL        │
  │   password_hash VARCHAR                             │
  │   display_name  VARCHAR(100) NOT NULL               │
  │   enabled       BOOLEAN DEFAULT TRUE                │
  │   created_at    TIMESTAMP                           │
  │   updated_at    TIMESTAMP                           │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ refresh_tokens                                      │
  │   id          BIGSERIAL PK                          │
  │   user_id     UUID NOT NULL                         │
  │   token       VARCHAR(500) UNIQUE                   │
  │   expires_at  TIMESTAMP NOT NULL                    │
  │   revoked     BOOLEAN DEFAULT FALSE                 │
  │   created_at  TIMESTAMP                             │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ oauth_providers                                     │
  │   id             BIGSERIAL PK                       │
  │   provider_name  VARCHAR(50) UNIQUE                 │
  │   client_id      VARCHAR(500)                       │
  │   client_secret  VARCHAR(500)                       │
  │   redirect_uri   VARCHAR(500)                       │
  │   scopes         VARCHAR(500)                       │
  │   auth_url       VARCHAR(500)                       │
  │   token_url      VARCHAR(500)                       │
  │   user_info_url  VARCHAR(500)                       │
  │   enabled        BOOLEAN DEFAULT FALSE              │
  └─────────────────────────────────────────────────────┘

USER SERVICE (cumpple_users)
  ┌─────────────────────────────────────────────────────┐
  │ user_profiles                                       │
  │   id           UUID PK (= auth user_credential.id) │
  │   display_name VARCHAR(100) NOT NULL                │
  │   avatar_url   VARCHAR(500)                         │
  │   couple_id    UUID FK → couples.id                 │
  │   created_at   TIMESTAMP                            │
  │   updated_at   TIMESTAMP                            │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ couples                                             │
  │   id            UUID PK                             │
  │   member_one_id UUID UNIQUE NOT NULL                │
  │   member_two_id UUID UNIQUE                         │
  │   status        VARCHAR(20): PENDING|ACTIVE|DISSOLVED│
  │   created_at    TIMESTAMP                           │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ invite_links                                        │
  │   id                BIGSERIAL PK                    │
  │   token             VARCHAR(100) UNIQUE             │
  │   created_by_user_id UUID NOT NULL                  │
  │   couple_id         UUID NOT NULL                   │
  │   expires_at        TIMESTAMP NOT NULL (48h)        │
  │   used              BOOLEAN DEFAULT FALSE           │
  │   created_at        TIMESTAMP                       │
  └─────────────────────────────────────────────────────┘

CALENDAR SERVICE (cumpple_calendar)
  ┌─────────────────────────────────────────────────────┐
  │ menstrual_cycles                                    │
  │   id                        UUID PK                 │
  │   couple_id                 UUID NOT NULL           │
  │   start_date                DATE NOT NULL           │
  │   end_date                  DATE                    │
  │   approximate_duration_days INTEGER                 │
  │   notes                     TEXT                    │
  │   created_by                UUID NOT NULL           │
  │   updated_by                UUID                    │
  │   created_at                TIMESTAMP               │
  │   updated_at                TIMESTAMP               │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ sexual_activities                                   │
  │   id            UUID PK                             │
  │   couple_id     UUID NOT NULL                       │
  │   activity_date DATE NOT NULL                       │
  │   used_condom   BOOLEAN DEFAULT FALSE               │
  │   took_pill     BOOLEAN DEFAULT FALSE               │
  │   notes         TEXT                                │
  │   created_by    UUID NOT NULL                       │
  │   updated_by    UUID                                │
  │   created_at    TIMESTAMP                           │
  │   updated_at    TIMESTAMP                           │
  └─────────────────────────────────────────────────────┘

TODO SERVICE (cumpple_todos)
  ┌─────────────────────────────────────────────────────┐
  │ todo_items                                          │
  │   id             UUID PK                            │
  │   couple_id      UUID NOT NULL                      │
  │   title          VARCHAR(255) NOT NULL              │
  │   description    TEXT                               │
  │   status         VARCHAR(20): PENDING|DONE          │
  │   estimated_date DATE                               │
  │   created_by     UUID NOT NULL                      │
  │   updated_by     UUID                               │
  │   created_at     TIMESTAMP                          │
  │   updated_at     TIMESTAMP                          │
  └─────────────────────────────────────────────────────┘
  ┌─────────────────────────────────────────────────────┐
  │ todo_images                                         │
  │   id                UUID PK                         │
  │   todo_id           UUID FK → todo_items.id CASCADE │
  │   file_path         VARCHAR(500) NOT NULL           │
  │   original_filename VARCHAR(255)                    │
  │   content_type      VARCHAR(100)                    │
  │   file_size         BIGINT (bytes)                  │
  │   uploaded_by       UUID NOT NULL                   │
  │   uploaded_at       TIMESTAMP                       │
  └─────────────────────────────────────────────────────┘


================================================================================
8. CÓDIGOS DE ERROR ESTÁNDAR
================================================================================

  Formato de error:
  {
    "timestamp": "2026-03-25T10:00:00",
    "status":    404,
    "error":     "Descripción del error"
  }

  CÓDIGO  SIGNIFICADO                  CUÁNDO OCURRE
  ------  ---------------------------  ----------------------------------------
  200     OK                           Lectura / actualización exitosa
  201     Created                      Recurso creado correctamente
  204     No Content                   Eliminación exitosa
  400     Bad Request                  Validación fallida, campos incorrectos
  401     Unauthorized                 Token ausente, inválido o expirado
  403     Forbidden                    Cuenta deshabilitada
  404     Not Found                    Recurso no existe o no pertenece a la pareja
  409     Conflict                     Email duplicado, usuario ya en pareja
  413     Payload Too Large            Imagen supera los 10 MB
  500     Internal Server Error        Error inesperado del servidor

  ERRORES DE VALIDACIÓN (400)
  El campo "error" contiene una cadena con todos los problemas, ej:
  "email: Email inválido, password: La contraseña debe tener al menos 8 caracteres"


================================================================================
FIN DEL DOCUMENTO
Última actualización: 2026-03-25
================================================================================
