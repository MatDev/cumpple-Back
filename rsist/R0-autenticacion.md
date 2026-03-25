# R0 - Módulo Autenticación (Microservicio)

## Descripción
Módulo base que gestiona el registro de usuarios, autenticación mediante email/password,
emisión y renovación de tokens JWT, logout y configuración de proveedores OAuth externos.
Es el primer servicio que debe estar operativo para que el resto de la plataforma funcione.

## Microservicio
`auth-service` — Puerto **8081**

---

## Estado
**IMPLEMENTADO** ✓

---

## Entidades

### UserCredential (user_credentials)
| Campo         | Tipo          | Descripción                                  |
|---------------|---------------|----------------------------------------------|
| id            | UUID (PK)     | Identificador único (mismo en user-service)  |
| email         | VARCHAR(255)  | Email único del usuario                      |
| password_hash | VARCHAR       | Hash BCrypt de la contraseña                 |
| display_name  | VARCHAR(100)  | Nombre para mostrar                          |
| enabled       | BOOLEAN       | Si la cuenta está activa                     |
| created_at    | TIMESTAMP     | Fecha de creación                            |
| updated_at    | TIMESTAMP     | Fecha de última modificación                 |

### RefreshToken (refresh_tokens)
| Campo      | Tipo         | Descripción                                   |
|------------|--------------|-----------------------------------------------|
| id         | BIGSERIAL    | Identificador incremental                     |
| user_id    | UUID         | Usuario propietario                           |
| token      | VARCHAR(500) | Valor único del refresh token                 |
| expires_at | TIMESTAMP    | Expiración (30 días desde emisión)            |
| revoked    | BOOLEAN      | Si fue revocado (logout o renovación)         |
| created_at | TIMESTAMP    | Fecha de emisión                              |

### OAuthProvider (oauth_providers)
| Campo         | Tipo         | Descripción                                  |
|---------------|--------------|----------------------------------------------|
| id            | BIGSERIAL    | Identificador incremental                    |
| provider_name | VARCHAR(50)  | Nombre: google, github, facebook             |
| client_id     | VARCHAR(500) | Client ID de la app registrada               |
| client_secret | VARCHAR(500) | Client Secret                                |
| redirect_uri  | VARCHAR(500) | URI de redirección registrada                |
| scopes        | VARCHAR(500) | Scopes solicitados                           |
| auth_url      | VARCHAR(500) | URL de autorización del proveedor            |
| token_url     | VARCHAR(500) | URL de intercambio de tokens                 |
| user_info_url | VARCHAR(500) | URL para obtener datos del usuario           |
| enabled       | BOOLEAN      | Si el proveedor está activo                  |

---

## Seguridad
- Contraseñas hasheadas con **BCrypt**.
- Tokens firmados con **HMAC-SHA256** (HS256).
- **Access token**: 1 hora de vigencia.
- **Refresh token**: 30 días de vigencia, rotación en cada renovación.
- Al hacer logout se revocan **todos** los refresh tokens del usuario.

### Claims del JWT
| Claim       | Valor                    |
|-------------|--------------------------|
| sub         | userId (UUID)            |
| email       | email del usuario        |
| displayName | nombre del usuario       |
| coupleId    | UUID de la pareja o null |
| iat         | timestamp de emisión     |
| exp         | timestamp de expiración  |

---

## Endpoints

| Método | Ruta                                    | Auth | Descripción                             |
|--------|-----------------------------------------|------|-----------------------------------------|
| POST   | /api/auth/register                      | No   | Registrar nuevo usuario                 |
| POST   | /api/auth/login                         | No   | Iniciar sesión                          |
| POST   | /api/auth/refresh                       | No   | Renovar access token                    |
| POST   | /api/auth/logout                        | Sí   | Cerrar sesión (revocar tokens)          |
| POST   | /api/auth/internal/token-with-couple    | Int  | Emitir token con coupleId (interno)     |
| GET    | /api/auth/oauth/providers               | No   | Listar todos los proveedores            |
| GET    | /api/auth/oauth/providers/enabled       | No   | Listar proveedores activos              |
| PUT    | /api/auth/oauth/providers/{name}        | No*  | Crear/actualizar proveedor OAuth        |

*Pendiente protección con rol ADMIN.

---

## Criterios de Aceptación
1. Un email no puede registrarse dos veces.
2. La contraseña nunca se almacena en texto plano.
3. Un access token expirado debe retornar 401.
4. El refresh token de un logout queda revocado inmediatamente.
5. Al renovar token, el refresh token anterior se invalida (rotación).
6. El endpoint interno `/token-with-couple` solo debe ser invocado por `user-service`.
7. El coupleId se embebe en el JWT tras vincularse con una pareja.

---

## Dependencias de Otros Servicios
- **gateway-service**: Expone los endpoints públicos de auth.
- **user-service**: Llama a `/internal/token-with-couple` tras vincular pareja.
- **config-service**: Configuración de JWT secret, datasource, tiempos de expiración.
- **eureka-service**: Registro y descubrimiento.
