# R1 - Módulo Calendario (Microservicio)

## Descripción
Módulo que permite a la pareja gestionar el ciclo menstrual de la mujer,
registrar relaciones sexuales y el uso de métodos anticonceptivos.

## Microservicio
`calendar-service` — Puerto **8084**

---

## Entidades

### MenstrualCycle (ciclo_menstrual)
| Campo                    | Tipo      | Descripción                             |
|--------------------------|-----------|-----------------------------------------|
| id                       | UUID (PK) | Identificador único                     |
| couple_id                | UUID      | ID del ambiente de pareja               |
| start_date               | DATE      | Fecha de inicio del ciclo               |
| end_date                 | DATE      | Fecha de término del ciclo              |
| approximate_duration_days| INTEGER   | Duración aproximada en días             |
| notes                    | TEXT      | Notas adicionales                       |
| created_by               | UUID      | Usuario que creó el registro            |
| updated_by               | UUID      | Último usuario que modificó el registro |
| created_at               | TIMESTAMP | Fecha de creación                       |
| updated_at               | TIMESTAMP | Fecha de última modificación            |

### SexualActivity (actividad_sexual)
| Campo         | Tipo      | Descripción                                 |
|---------------|-----------|---------------------------------------------|
| id            | UUID (PK) | Identificador único                         |
| couple_id     | UUID      | ID del ambiente de pareja                   |
| activity_date | DATE      | Fecha de la relación sexual                 |
| used_condom   | BOOLEAN   | Si se usó preservativo                      |
| took_pill     | BOOLEAN   | Si se tomó la pastilla anticonceptiva       |
| notes         | TEXT      | Notas adicionales                           |
| created_by    | UUID      | Usuario que creó el registro                |
| updated_by    | UUID      | Último usuario que modificó el registro     |
| created_at    | TIMESTAMP | Fecha de creación                           |
| updated_at    | TIMESTAMP | Fecha de última modificación                |

---

## Índices de Base de Datos
- `idx_menstrual_cycles_couple_id` → `couple_id`
- `idx_menstrual_cycles_start_date` → `(couple_id, start_date)`
- `idx_sexual_activities_couple_id` → `couple_id`
- `idx_sexual_activities_date` → `(couple_id, activity_date)`

---

## Criterios de Aceptación
1. Cualquiera de los 2 integrantes de la pareja puede registrar, editar y eliminar datos.
2. Ambos comparten visibilidad sobre todos los registros de su `couple_id`.
3. No se puede acceder a datos de otra pareja (validación por `couple_id` del JWT).
4. Se puede registrar más de un ciclo menstrual (historial).
5. Se pueden registrar múltiples actividades sexuales por fecha.
6. Se puede consultar el ciclo activo (sin `end_date` o el más reciente).
7. Se puede filtrar actividades por rango de fechas.

---

## Endpoints

### Ciclo Menstrual
| Método | Ruta                            | Descripción                          |
|--------|---------------------------------|--------------------------------------|
| POST   | /api/calendar/cycles            | Registrar nuevo ciclo                |
| GET    | /api/calendar/cycles            | Listar todos los ciclos de la pareja |
| GET    | /api/calendar/cycles/current    | Obtener el ciclo activo              |
| GET    | /api/calendar/cycles/{id}       | Obtener ciclo por ID                 |
| PUT    | /api/calendar/cycles/{id}       | Actualizar ciclo                     |
| DELETE | /api/calendar/cycles/{id}       | Eliminar ciclo                       |

### Actividad Sexual
| Método | Ruta                                         | Descripción                        |
|--------|----------------------------------------------|------------------------------------|
| POST   | /api/calendar/activities                     | Registrar actividad                |
| GET    | /api/calendar/activities                     | Listar actividades de la pareja    |
| GET    | /api/calendar/activities/{id}                | Obtener actividad por ID           |
| PUT    | /api/calendar/activities/{id}                | Actualizar actividad               |
| DELETE | /api/calendar/activities/{id}                | Eliminar actividad                 |
| GET    | /api/calendar/activities/by-date?from=&to=   | Filtrar por rango de fechas        |

---

## Seguridad
- El Gateway valida el JWT y añade los headers `X-User-Id` y `X-Couple-Id`.
- El `calendar-service` confía en esos headers (comunicación interna).
- Toda operación queda trazada con `created_by` / `updated_by`.

---

## Dependencias de Otros Servicios
- **gateway-service**: Ruteo y validación JWT.
- **config-service**: Configuración de datasource y puerto.
- **eureka-service**: Registro y descubrimiento.
