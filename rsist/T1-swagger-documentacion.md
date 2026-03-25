# T1 - Requerimiento Técnico: Documentación de APIs (Swagger / OpenAPI)

## Descripción
Todo microservicio que exponga endpoints HTTP debe mantener su documentación
OpenAPI 3.0 actualizada y accesible mediante Swagger UI.
Este requerimiento aplica a todos los servicios actuales y futuros del proyecto.

## Tipo
**Requerimiento Técnico Transversal** — aplica a todos los microservicios.

---

## Estado
**IMPLEMENTADO** ✓

---

## Implementación

### Dependencia (pom.xml padre)
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### Anotaciones requeridas en cada servicio

**Clase principal de la aplicación:**
```java
@OpenAPIDefinition(info = @Info(
    title   = "Nombre del Servicio API",
    version = "1.0",
    description = "Descripción del servicio"
))
```

**Controllers:**
```java
@Tag(name = "Nombre del recurso", description = "Descripción")
```

**Endpoints:**
```java
@Operation(summary = "Descripción breve del endpoint")
```

### URLs de acceso

| Servicio         | Swagger UI                              | API Docs (JSON)                         |
|------------------|-----------------------------------------|-----------------------------------------|
| auth-service     | http://localhost:8081/swagger-ui.html   | http://localhost:8081/v3/api-docs       |
| user-service     | http://localhost:8082/swagger-ui.html   | http://localhost:8082/v3/api-docs       |
| calendar-service | http://localhost:8084/swagger-ui.html   | http://localhost:8084/v3/api-docs       |
| todo-service     | http://localhost:8085/swagger-ui.html   | http://localhost:8085/v3/api-docs       |

### Configuración en SecurityConfig (todos los servicios)
Las rutas de Swagger deben estar explícitamente permitidas:
```
/swagger-ui/**
/swagger-ui.html
/v3/api-docs/**
```

---

## Regla para Nuevos Microservicios
Cualquier nuevo microservicio que se agregue al proyecto DEBE:
1. Incluir la dependencia `springdoc-openapi-starter-webmvc-ui`.
2. Agregar `@OpenAPIDefinition` en la clase Application.
3. Agregar `@Tag` en todos los controllers.
4. Agregar `@Operation` en todos los endpoints públicos.
5. Agregar `@Schema` en los DTOs de request y response.
6. Permitir las rutas de Swagger en el SecurityConfig.
7. Incluir la config de Swagger en su `{servicio}.yml` del config-server.

---

## Criterios de Aceptación
1. Cada servicio tiene Swagger UI accesible sin autenticación.
2. Todos los endpoints están documentados con summary y descripción.
3. Los modelos de request/response tienen sus campos descritos.
4. La documentación refleja el estado actual del código (no desactualizada).
5. Los nuevos endpoints se documentan en el mismo PR que los implementa.

---

## Configuración en config-server (por servicio)
```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html
  api-docs:
    path: /v3/api-docs
```
