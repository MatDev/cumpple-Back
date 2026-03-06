package com.cumpple.todo.dto;

import com.cumpple.todo.entity.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Respuesta de una tarea")
public class TodoResponse {
    private UUID id;
    private UUID coupleId;
    private String title;
    private String description;
    @Schema(description = "Estado de la tarea: PENDING o DONE")
    private TodoStatus status;
    private LocalDate estimatedDate;
    @Schema(description = "Imágenes adjuntas a la tarea")
    private List<TodoImageResponse> images;
    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
