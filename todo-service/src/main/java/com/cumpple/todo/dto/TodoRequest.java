package com.cumpple.todo.dto;

import com.cumpple.todo.entity.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Datos para crear o actualizar una tarea")
public class TodoRequest {

    @NotBlank(message = "El título es requerido")
    @Size(max = 255, message = "El título no puede superar 255 caracteres")
    @Schema(description = "Título de la tarea", example = "Comprar flores")
    private String title;

    @Schema(description = "Descripción detallada de la tarea")
    private String description;

    @Schema(description = "Estado de la tarea: PENDING o DONE", example = "PENDING")
    private TodoStatus status;

    @Schema(description = "Fecha estimada para realizar la tarea", example = "2026-03-20")
    private LocalDate estimatedDate;
}
