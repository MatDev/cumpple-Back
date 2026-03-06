package com.cumpple.todo.controller;

import com.cumpple.todo.dto.TodoImageResponse;
import com.cumpple.todo.dto.TodoRequest;
import com.cumpple.todo.dto.TodoResponse;
import com.cumpple.todo.entity.TodoStatus;
import com.cumpple.todo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Tag(name = "Tareas (Todo)", description = "Lista de tareas compartida por la pareja. Visible únicamente para la pareja.")
public class TodoController {

    private final TodoService todoService;

    @Operation(summary = "Crear una nueva tarea")
    @PostMapping
    public ResponseEntity<TodoResponse> create(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(todoService.create(UUID.fromString(coupleId), UUID.fromString(userId), request));
    }

    @Operation(
        summary = "Listar tareas de la pareja",
        description = "Devuelve todas las tareas. Filtrable por estado (PENDING / DONE)."
    )
    @GetMapping
    public ResponseEntity<List<TodoResponse>> findAll(
            @RequestHeader("X-Couple-Id") String coupleId,
            @Parameter(description = "Filtrar por estado: PENDING o DONE") @RequestParam(required = false) TodoStatus status) {
        return ResponseEntity.ok(todoService.findAll(UUID.fromString(coupleId), status));
    }

    @Operation(summary = "Obtener una tarea por ID")
    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> findById(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(todoService.findById(UUID.fromString(coupleId), id));
    }

    @Operation(summary = "Actualizar una tarea (título, descripción, estado, fecha estimada)")
    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> update(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID id,
            @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.ok(todoService.update(UUID.fromString(coupleId), id, UUID.fromString(userId), request));
    }

    @Operation(summary = "Eliminar una tarea y sus imágenes")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        todoService.delete(UUID.fromString(coupleId), id);
        return ResponseEntity.noContent().build();
    }

    // ── Imágenes ──────────────────────────────────────────────────────────────

    @Operation(
        summary = "Subir imagen a una tarea",
        description = "Acepta un archivo multipart/form-data. Máximo 10 MB. " +
                      "La URL de descarga se incluye en la respuesta."
    )
    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TodoImageResponse> uploadImage(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(todoService.uploadImage(UUID.fromString(coupleId), id, UUID.fromString(userId), file));
    }

    @Operation(summary = "Eliminar una imagen de una tarea")
    @DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id,
            @PathVariable UUID imageId) {
        todoService.deleteImage(UUID.fromString(coupleId), id, imageId);
        return ResponseEntity.noContent().build();
    }
}
