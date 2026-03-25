# R1 - Módulo Calendario (Microservicio)

## Descripción
Módulo que permite a la pareja gestionar el ciclo menstrual de la mujer,
registrar relaciones sexuales, el uso de métodos anticonceptivos,
y predecir automáticamente la fecha de la próxima regla para marcarla en el calendario.

## Microservicio
`calendar-service` — Puerto **8084**

---

## Estado
**IMPLEMENTADO** ✓ (incluye predicción de próxima regla)

---

## Entidades

### MenstrualCycle (menstrual_cycles)
| Campo                     | Tipo      | Descripción                              |
|---------------------------|-----------|------------------------------------------|
| id                        | UUID (PK) | Identificador único                      |
| couple_id                 | UUID      | ID de la pareja                          |
| start_date                | DATE      | Fecha de inicio del ciclo (requerido)    |
| end_date                  | DATE      | Fecha de fin (null si ciclo activo)      |
| approximate_duration_days | INTEGER   | Duración del sangrado en días (opcional) |
| notes                     | TEXT      | Notas adicionales                        |
| created_by                | UUID      | Usuario que creó el registro             |
| updated_by                | UUID      | Último usuario que modificó              |
| created_at                | TIMESTAMP | Fecha de creación                        |
| updated_at                | TIMESTAMP | Fecha de última modificación             |

### SexualActivity (sexual_activities)
| Campo         | Tipo      | Descripción                                  |
|---------------|-----------|----------------------------------------------|
| id            | UUID (PK) | Identificador único                          |
| couple_id     | UUID      | ID de la pareja                              |
| activity_date | DATE      | Fecha de la actividad (requerido)            |
| used_condom   | BOOLEAN   | Si se usó preservativo                       |
| took_pill     | BOOLEAN   | Si se tomó la pastilla anticonceptiva        |
| notes         | TEXT      | Notas adicionales                            |
| created_by    | UUID      | Usuario que creó el registro                 |
| updated_by    | UUID      | Último usuario que modificó                  |
| created_at    | TIMESTAMP | Fecha de creación                            |
| updated_at    | TIMESTAMP | Fecha de última modificación                 |

---

## Índices de Base de Datos
- `idx_menstrual_cycles_couple_id` → `couple_id`
- `idx_menstrual_cycles_start_date` → `(couple_id, start_date)`
- `idx_sexual_activities_couple_id` → `couple_id`
- `idx_sexual_activities_date` → `(couple_id, activity_date)`

---

## Endpoints

### Ciclo Menstrual
| Método | Ruta                              | Descripción                          |
|--------|-----------------------------------|--------------------------------------|
| POST   | /api/calendar/cycles              | Registrar nuevo ciclo                |
| GET    | /api/calendar/cycles              | Listar todos los ciclos (desc)       |
| GET    | /api/calendar/cycles/current      | Obtener el ciclo activo              |
| GET    | /api/calendar/cycles/prediction   | **Predecir la próxima regla**        |
| GET    | /api/calendar/cycles/{id}         | Obtener ciclo por ID                 |
| PUT    | /api/calendar/cycles/{id}         | Actualizar ciclo                     |
| DELETE | /api/calendar/cycles/{id}         | Eliminar ciclo                       |

### Actividad Sexual
| Método | Ruta                                          | Descripción                      |
|--------|-----------------------------------------------|----------------------------------|
| POST   | /api/calendar/activities                      | Registrar actividad              |
| GET    | /api/calendar/activities                      | Listar todas las actividades     |
| GET    | /api/calendar/activities/by-date?from=&to=    | Filtrar por rango de fechas      |
| GET    | /api/calendar/activities/{id}                 | Obtener actividad por ID         |
| PUT    | /api/calendar/activities/{id}                 | Actualizar actividad             |
| DELETE | /api/calendar/activities/{id}                 | Eliminar actividad               |

---

## Predicción de Próxima Regla

### Algoritmo
1. Obtiene todos los ciclos de la pareja ordenados por `start_date ASC`.
2. Calcula los intervalos de días entre `start_date`s consecutivos.
3. Promedia todos los intervalos → longitud promedio del ciclo.
4. `predictedNextStartDate = último start_date + longitud promedio`.
5. Si solo hay 1 ciclo registrado, usa 28 días por defecto y marca `sufficientData = false`.
6. La duración promedio del sangrado se calcula desde `approximate_duration_days`
   o, si no está disponible, desde `end_date - start_date`.

### Respuesta del endpoint GET /api/calendar/cycles/prediction
```json
{
  "predictedNextStartDate":    "2026-04-22",
  "averageCycleLengthDays":    28,
  "averagePeriodDurationDays": 5,
  "cyclesAnalyzed":            4,
  "sufficientData":            true,
  "lastCycleStartDate":        "2026-03-25"
}
```

### Uso en el Calendario (Frontend)
- Pintar `predictedNextStartDate` en el calendario como evento futuro estimado.
- Rango del sangrado estimado: desde `predictedNextStartDate` hasta
  `predictedNextStartDate + averagePeriodDurationDays días`.
- Si `sufficientData = false`, mostrar aviso al usuario para registrar más ciclos.

---

## Criterios de Aceptación
1. Cualquier integrante de la pareja puede registrar, editar y eliminar ciclos y actividades.
2. Ambos ven todos los registros de su `couple_id`.
3. No se puede acceder a datos de otra pareja.
4. Se puede tener historial de múltiples ciclos menstruales.
5. Se pueden registrar múltiples actividades sexuales por fecha.
6. El ciclo activo es el más reciente sin `end_date`.
7. Se puede filtrar actividades por rango de fechas.
8. La predicción requiere al menos 1 ciclo registrado.
9. Con 2 o más ciclos, la predicción usa el promedio histórico real.
10. La fecha predicha se puede usar directamente para marcar en el calendario.

---

## Seguridad
- El Gateway valida el JWT e inyecta `X-User-Id` y `X-Couple-Id`.
- El `calendar-service` confía en esos headers (comunicación interna).
- Toda operación queda trazada con `created_by` / `updated_by`.

---

## Documentación
- Swagger UI disponible en: `http://localhost:8084/swagger-ui.html`
- OpenAPI JSON en: `http://localhost:8084/v3/api-docs`

---

## Dependencias de Otros Servicios
- **gateway-service**: Ruteo y validación JWT.
- **config-service**: Datasource, puerto, configuración Swagger.
- **eureka-service**: Registro y descubrimiento.
