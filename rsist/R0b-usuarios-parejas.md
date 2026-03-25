# R0b - Módulo Usuarios y Parejas (Microservicio)

## Descripción
Módulo que gestiona los perfiles de usuario y el ciclo de vida de la pareja:
creación, invitación mediante link único, vinculación y disolución.
El concepto de **pareja** (couple) es el eje central de toda la plataforma:
todos los datos privados (calendario, tareas, etc.) están aislados por `couple_id`.

## Microservicio
`user-service` — Puerto **8082**

---

## Estado
**IMPLEMENTADO** ✓

---

## Entidades

### UserProfile (user_profiles)
| Campo        | Tipo         | Descripción                                        |
|--------------|--------------|----------------------------------------------------|
| id           | UUID (PK)    | Mismo UUID que `user_credentials.id` en auth       |
| display_name | VARCHAR(100) | Nombre del usuario                                 |
| avatar_url   | VARCHAR(500) | URL del avatar (opcional)                          |
| couple_id    | UUID (FK)    | Referencia a la pareja activa (null si no tiene)   |
| created_at   | TIMESTAMP    | Fecha de creación                                  |
| updated_at   | TIMESTAMP    | Fecha de última modificación                       |

### Couple (couples)
| Campo         | Tipo        | Descripción                                       |
|---------------|-------------|---------------------------------------------------|
| id            | UUID (PK)   | Identificador único de la pareja                  |
| member_one_id | UUID        | Primer miembro (quien crea la pareja)             |
| member_two_id | UUID        | Segundo miembro (quien acepta el invite)          |
| status        | VARCHAR(20) | PENDING → ACTIVE → DISSOLVED                      |
| created_at    | TIMESTAMP   | Fecha de creación                                 |

### InviteLink (invite_links)
| Campo               | Tipo         | Descripción                                |
|---------------------|--------------|--------------------------------------------|
| id                  | BIGSERIAL    | Identificador incremental                  |
| token               | VARCHAR(100) | Token único del link de invitación         |
| created_by_user_id  | UUID         | Usuario que generó el link                 |
| couple_id           | UUID         | Pareja a la que invita                     |
| expires_at          | TIMESTAMP    | 48 horas desde la generación               |
| used                | BOOLEAN      | Si ya fue usado                            |
| created_at          | TIMESTAMP    | Fecha de generación                        |

---

## Flujo de Vinculación de Pareja

```
Usuario A                    Backend                    Usuario B
   │                            │                           │
   ├─POST /api/users/couples──▶│                           │
   │                            ├─Crea couple (PENDING)    │
   │◀──inviteUrl + token────────┤                          │
   │                            │                           │
   ├──Comparte inviteUrl───────────────────────────────────▶│
   │                            │                           │
   │                            │◀──POST /couples/join/{token}─┤
   │                            ├─Vincula member_two_id     │
   │                            ├─couple.status = ACTIVE    │
   │                            │                           │
   │                            ├─Llama auth-service/internal/token-with-couple
   │                            │                           │
   │◀────────────────────coupleResponse─────────────────────┤
   │                            │                           │
   ├─POST /api/auth/refresh───▶│  (obtener JWT con coupleId)│
   │◀──nuevo accessToken────────┤                           │
```

---

## Índices de Base de Datos
- `idx_user_profiles_couple_id` → `couple_id`
- `idx_invite_links_token` → `token` (UNIQUE)
- `idx_invite_links_creator` → `created_by_user_id`

---

## Endpoints

### Perfil de Usuario
| Método | Ruta               | Descripción                    |
|--------|--------------------|--------------------------------|
| POST   | /api/users/profile | Crear perfil tras el registro  |
| GET    | /api/users/profile | Obtener mi perfil              |
| PUT    | /api/users/profile | Actualizar mi perfil           |

### Gestión de Pareja
| Método | Ruta                           | Descripción                               |
|--------|--------------------------------|-------------------------------------------|
| POST   | /api/users/couples             | Crear pareja y generar link de invitación |
| GET    | /api/users/couples/me          | Obtener datos de mi pareja                |
| POST   | /api/users/couples/invite      | Generar nuevo link de invitación          |
| POST   | /api/users/couples/join/{token}| Aceptar invitación y unirse a la pareja   |
| DELETE | /api/users/couples/leave       | Abandonar la pareja                       |

---

## Criterios de Aceptación
1. Solo se puede crear perfil una vez por usuario.
2. Un usuario solo puede pertenecer a una pareja activa a la vez.
3. El link de invitación expira en 48 horas.
4. Un link ya usado no puede volver a utilizarse.
5. Al unirse, `user-service` notifica a `auth-service` para emitir nuevo token con `coupleId`.
6. El frontend debe llamar a `POST /api/auth/refresh` tras unirse para obtener el JWT actualizado.
7. Al abandonar la pareja, el `couple_id` del usuario queda en null.
8. La pareja queda en estado DISSOLVED si algún miembro abandona.

---

## Dependencias de Otros Servicios
- **auth-service**: Recibe llamada interna para emitir JWT con `coupleId`.
- **gateway-service**: Valida JWT, inyecta `X-User-Id`.
- **config-service**: Configuración de `invite.link.base-url` y `expiration-hours`.
- **eureka-service**: Registro y descubrimiento.
