# R2 - Módulo Lista de Tareas (Microservicio)

## Descripción
Módulo que permite a la pareja gestionar una lista de tareas compartida (todo list).
Cada tarea puede marcarse como pendiente o realizada, tener una fecha estimada
de ejecución y llevar imágenes adjuntas que evidencien lo realizado.
Los datos son completamente privados: ninguna otra pareja puede ver ni acceder a ellos.

## Microservicio
`todo-service` — Puerto **8085**

---

## Estado
**IMPLEMENTADO** ✓

---

## Entidades

### TodoItem (todo_items)
| Campo          | Tipo         | Descripción                                      |
|----------------|--------------|--------------------------------------------------|
| id             | UUID (PK)    | Identificador único                              |
| couple_id      | UUID         | ID de la pareja propietaria                      |
| title          | VARCHAR(255) | Título de la tarea (requerido)                   |
| description    | TEXT         | Descripción detallada (opcional)                 |
| status         | VARCHAR(20)  | Estado: PENDING (pendiente) o DONE (realizada)   |
| estimated_date | DATE         | Fecha estimada de realización (opcional)         |
| created_by     | UUID         | Usuario que creó la tarea                        |
| updated_by     | UUID         | Usuario que hizo el último cambio                |
| created_at     | TIMESTAMP    | Fecha de creación                                |
| updated_at     | TIMESTAMP    | Fecha de última modificación                     |

### TodoImage (todo_images)
| Campo             | Tipo         | Descripción                                   |
|-------------------|--------------|-----------------------------------------------|
| id                | UUID (PK)    | Identificador único                           |
| todo_id           | UUID (FK)    | Tarea a la que pertenece (CASCADE DELETE)     |
| file_path         | VARCHAR(500) | Ruta relativa del archivo en el servidor      |
| original_filename | VARCHAR(255) | Nombre original del archivo subido            |
| content_type      | VARCHAR(100) | Tipo MIME (image/jpeg, image/png, etc.)       |
| file_size         | BIGINT       | Tamaño del archivo en bytes                   |
| uploaded_by       | UUID         | Usuario que subió la imagen                   |
| uploaded_at       | TIMESTAMP    | Fecha de subida                               |

---

## Índices de Base de Datos
- `idx_todo_items_couple_id` → `couple_id`
- `idx_todo_items_status` → `(couple_id, status)`
- `idx_todo_images_todo_id` → `todo_id`

---

## Almacenamiento de Imágenes
- Las imágenes se guardan en el sistema de archivos del contenedor.
- Ruta configurada: `/app/uploads/todos` (Docker volume: `todo-uploads`).
- Estructura de carpetas: `todos/{todo_id}/{uuid}.{ext}`.
- Se sirven como recursos estáticos bajo `/api/todos/images/**`.
- Máximo de tamaño por imagen: **10 MB**.

---

## Endpoints

| Método | Ruta                              | Descripción                                  |
|--------|-----------------------------------|----------------------------------------------|
| POST   | /api/todos                        | Crear una nueva tarea                        |
| GET    | /api/todos                        | Listar todas las tareas de la pareja         |
| GET    | /api/todos?status=PENDING         | Filtrar tareas pendientes                    |
| GET    | /api/todos?status=DONE            | Filtrar tareas realizadas                    |
| GET    | /api/todos/{id}                   | Obtener tarea con sus imágenes               |
| PUT    | /api/todos/{id}                   | Actualizar tarea (incluye cambio de estado)  |
| DELETE | /api/todos/{id}                   | Eliminar tarea y sus imágenes del disco      |
| POST   | /api/todos/{id}/images            | Subir imagen a una tarea (multipart)         |
| DELETE | /api/todos/{id}/images/{imageId}  | Eliminar una imagen específica               |

---

## Criterios de Aceptación
1. Cualquier integrante de la pareja puede crear, editar y eliminar tareas.
2. Ambos miembros ven las mismas tareas (compartidas por `couple_id`).
3. Ninguna otra pareja puede ver ni acceder a las tareas.
4. Una tarea puede tener múltiples imágenes adjuntas.
5. Al eliminar una tarea se eliminan también todas sus imágenes del disco.
6. Al eliminar una imagen se elimina el archivo físico del disco.
7. Se puede filtrar por estado `PENDING` o `DONE`.
8. La fecha estimada es opcional y puede eliminarse (enviando `null`).
9. Una imagen no puede superar los 10 MB.
10. Las imágenes adjuntas se incluyen en la respuesta al listar y obtener tareas.

---

## Seguridad
- El Gateway valida el JWT y añade `X-Couple-Id`.
- El `todo-service` usa `X-Couple-Id` para filtrar y aislar datos.
- Solo usuarios con `coupleId` en su JWT pueden usar este servicio.

---

## Dependencias de Otros Servicios
- **gateway-service**: Ruteo, validación JWT e inyección de `X-Couple-Id`.
- **config-service**: Datasource, puerto, directorio de uploads.
- **eureka-service**: Registro y descubrimiento.
