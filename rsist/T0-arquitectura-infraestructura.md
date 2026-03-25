# T0 - Requerimiento Técnico: Arquitectura e Infraestructura Base

## Descripción
Define la arquitectura de microservicios de Cumpple Backend, los servicios de
infraestructura (Config, Eureka, Gateway), la base de datos, el sistema de
contenedores y las convenciones técnicas que rigen todo el proyecto.

## Tipo
**Requerimiento Técnico Base** — infraestructura común a todos los módulos.

---

## Estado
**IMPLEMENTADO** ✓

---

## Topología de Servicios

```
Cliente (App)
     │ :8080
     ▼
┌──────────────────────────────────────────────────────┐
│               API GATEWAY  :8080                     │
│  Spring Cloud Gateway (reactivo / no bloqueante)     │
│  • Valida JWT → extrae userId, coupleId, email       │
│  • Inyecta headers: X-User-Id, X-Couple-Id,          │
│    X-User-Email en cada request a microservicios     │
│  • CORS abierto para todos los orígenes              │
└──┬──────────┬──────────┬──────────┬──────────────────┘
   │          │          │          │
:8081      :8082      :8084      :8085
auth       user      calendar    todo
service   service    service    service
   │          │          │          │
   └──────────┴──────────┴──────────┘
                    │
            PostgreSQL :5432
   ┌────────────────────────────────┐
   │  cumpple_auth                  │
   │  cumpple_users                 │
   │  cumpple_calendar              │
   │  cumpple_todos                 │
   └────────────────────────────────┘

Infraestructura de soporte:
  config-service  :8888  → Spring Cloud Config Server
  eureka-service  :8761  → Netflix Eureka (Service Discovery)
```

---

## Servicios de Infraestructura

### Config Service (puerto 8888)
- Spring Cloud Config Server en modo nativo.
- Lee configuraciones desde `classpath:/configs/`.
- Un archivo por servicio: `auth-service.yml`, `user-service.yml`, etc.
- Todos los microservicios arrancan apuntando a este servicio.
- Configuración global compartida en `application.yml`.

### Eureka Service (puerto 8761)
- Netflix Eureka Server para descubrimiento de servicios.
- Todos los microservicios se registran con su nombre lógico.
- El Gateway usa balanceo de carga (`lb://nombre-servicio`).
- URL de administración: `http://localhost:8761`.

### API Gateway (puerto 8080)
- Spring Cloud Gateway (reactivo, Netty).
- Filtro global `AuthGlobalFilter` que:
  1. Deja pasar rutas abiertas (login, register, actuator).
  2. Para rutas protegidas, extrae y valida el JWT.
  3. Añade headers internos: `X-User-Id`, `X-Couple-Id`, `X-User-Email`.
  4. Retorna `401 Unauthorized` si el token es inválido o ausente.
- Configuración de rutas en `gateway-service.yml` del config-server.

---

## Convenciones Técnicas

### Cabeceras Internas
Los microservicios NUNCA validan el JWT directamente.
Confían en los headers inyectados por el Gateway:
```
X-User-Id:    UUID del usuario autenticado
X-Couple-Id:  UUID de la pareja (vacío si no tiene)
X-User-Email: Email del usuario
```

### Aislamiento de Datos por Pareja
Todos los datos sensibles del negocio están filtrados por `couple_id`.
El `couple_id` se extrae del header `X-Couple-Id`, que viene del JWT
validado por el Gateway. Ningún servicio confía en `couple_id` enviado
por el cliente directamente.

### Migraciones de Base de Datos
- Todas las migraciones usan **Flyway**.
- Archivos en `src/main/resources/db/migration/`.
- Nomenclatura: `V{número}__{descripción}.sql`
  - Ejemplo: `V1__create_calendar_tables.sql`
- `ddl-auto` en JPA siempre en modo `validate` (nunca `update` ni `create`).

### Identificadores
- Todos los IDs de negocio son **UUID v4**.
- Los IDs de tablas auxiliares (tokens, proveedores oauth, invites) pueden ser BIGSERIAL.
- La extensión `pgcrypto` se usa para `gen_random_uuid()` en PostgreSQL.

### Trazabilidad
Todas las entidades de negocio incluyen:
```
created_by  UUID   → usuario que creó el registro
updated_by  UUID   → último usuario que modificó
created_at  TIMESTAMP
updated_at  TIMESTAMP
```

---

## Stack Tecnológico Completo

| Componente      | Tecnología                          | Versión   |
|-----------------|-------------------------------------|-----------|
| Lenguaje        | Java                                | 17        |
| Framework       | Spring Boot                         | 3.2.3     |
| Cloud           | Spring Cloud                        | 2023.0.0  |
| Gateway         | Spring Cloud Gateway (Reactive)     | 2023.0.0  |
| Config          | Spring Cloud Config Server          | 2023.0.0  |
| Discovery       | Netflix Eureka                      | 2023.0.0  |
| ORM             | Spring Data JPA + Hibernate         | 3.2.3     |
| Base de Datos   | PostgreSQL                          | 16        |
| Migraciones     | Flyway                              | (managed) |
| Seguridad       | Spring Security                     | 3.2.3     |
| JWT             | JJWT                                | 0.12.3    |
| Algoritmo JWT   | HMAC-SHA256 (HS256)                 | —         |
| Docs API        | springdoc-openapi-starter-webmvc-ui | 2.3.0     |
| Utilidades      | Lombok                              | (managed) |
| Build           | Maven (multi-módulo)                | 3.9.6     |
| Contenedores    | Docker + Docker Compose             | 3.9       |

---

## Puertos de Servicios

| Servicio         | Puerto | Base de Datos    |
|------------------|--------|------------------|
| gateway-service  | 8080   | —                |
| auth-service     | 8081   | cumpple_auth     |
| user-service     | 8082   | cumpple_users    |
| calendar-service | 8084   | cumpple_calendar |
| todo-service     | 8085   | cumpple_todos    |
| config-service   | 8888   | —                |
| eureka-service   | 8761   | —                |
| postgresql       | 5432   | —                |

---

## Docker Compose
- Un solo `docker-compose.yml` en la raíz del proyecto.
- Una instancia de PostgreSQL con múltiples bases de datos lógicas.
- Script `scripts/init-databases.sh` para crear las bases al iniciar.
- Orden de arranque: postgres → config → eureka → gateway → servicios.
- Health checks en postgres, config y eureka para garantizar el orden.
- Volúmenes persistentes:
  - `postgres-data`: datos de PostgreSQL.
  - `todo-uploads`: imágenes subidas al todo-service.

---

## Rutas Abiertas (sin autenticación)
```
POST /api/auth/login
POST /api/auth/register
GET  /api/auth/oauth/**
GET  /actuator/**
```

---

## Criterios de Aceptación
1. Todos los servicios se registran en Eureka correctamente.
2. El Gateway enruta requests a cada servicio mediante load balancer.
3. Un request sin JWT a una ruta protegida retorna 401.
4. Las rutas públicas son accesibles sin token.
5. Los headers internos son correctamente inyectados por el Gateway.
6. Las bases de datos se crean automáticamente al levantar el entorno.
7. Las migraciones Flyway corren automáticamente al iniciar cada servicio.
8. Ningún microservicio cae si otro está temporalmente caído (circuit breaking futuro).
