package com.cumpple.todo.service;

import com.cumpple.todo.dto.TodoImageResponse;
import com.cumpple.todo.dto.TodoRequest;
import com.cumpple.todo.dto.TodoResponse;
import com.cumpple.todo.entity.TodoImage;
import com.cumpple.todo.entity.TodoItem;
import com.cumpple.todo.entity.TodoStatus;
import com.cumpple.todo.exception.TodoException;
import com.cumpple.todo.repository.TodoImageRepository;
import com.cumpple.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TodoService {

    private final TodoRepository todoRepository;
    private final TodoImageRepository todoImageRepository;

    @Value("${todo.upload.dir:uploads/todos}")
    private String uploadDir;

    @Value("${todo.upload.base-url:http://localhost:8085}")
    private String baseUrl;

    // ── CRUD de tareas ────────────────────────────────────────────────────────

    @Transactional
    public TodoResponse create(UUID coupleId, UUID userId, TodoRequest request) {
        TodoItem item = TodoItem.builder()
                .coupleId(coupleId)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TodoStatus.PENDING)
                .estimatedDate(request.getEstimatedDate())
                .createdBy(userId)
                .build();
        return toResponse(todoRepository.save(item));
    }

    public List<TodoResponse> findAll(UUID coupleId, TodoStatus status) {
        List<TodoItem> items = status != null
                ? todoRepository.findByCoupleIdAndStatusOrderByCreatedAtDesc(coupleId, status)
                : todoRepository.findByCoupleIdOrderByCreatedAtDesc(coupleId);
        return items.stream().map(this::toResponse).toList();
    }

    public TodoResponse findById(UUID coupleId, UUID todoId) {
        return todoRepository.findByIdAndCoupleId(todoId, coupleId)
                .map(this::toResponse)
                .orElseThrow(() -> new TodoException("Tarea no encontrada"));
    }

    @Transactional
    public TodoResponse update(UUID coupleId, UUID todoId, UUID userId, TodoRequest request) {
        TodoItem item = todoRepository.findByIdAndCoupleId(todoId, coupleId)
                .orElseThrow(() -> new TodoException("Tarea no encontrada"));

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        if (request.getStatus() != null) item.setStatus(request.getStatus());
        item.setEstimatedDate(request.getEstimatedDate());
        item.setUpdatedBy(userId);

        return toResponse(todoRepository.save(item));
    }

    @Transactional
    public void delete(UUID coupleId, UUID todoId) {
        TodoItem item = todoRepository.findByIdAndCoupleId(todoId, coupleId)
                .orElseThrow(() -> new TodoException("Tarea no encontrada"));
        // Eliminar archivos físicos asociados
        item.getImages().forEach(img -> deleteFile(img.getFilePath()));
        todoRepository.delete(item);
    }

    // ── Imágenes ──────────────────────────────────────────────────────────────

    @Transactional
    public TodoImageResponse uploadImage(UUID coupleId, UUID todoId, UUID userId, MultipartFile file) {
        TodoItem item = todoRepository.findByIdAndCoupleId(todoId, coupleId)
                .orElseThrow(() -> new TodoException("Tarea no encontrada"));

        String extension = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        String relativePath = "todos/" + todoId + "/" + filename;
        Path target = Paths.get(uploadDir, "todos", todoId.toString(), filename);

        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
        } catch (IOException e) {
            throw new TodoException("Error al guardar la imagen: " + e.getMessage());
        }

        TodoImage image = TodoImage.builder()
                .todoItem(item)
                .filePath(relativePath)
                .originalFilename(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .uploadedBy(userId)
                .build();

        return toImageResponse(todoImageRepository.save(image));
    }

    @Transactional
    public void deleteImage(UUID coupleId, UUID todoId, UUID imageId) {
        // Verificar que la tarea pertenece a la pareja
        todoRepository.findByIdAndCoupleId(todoId, coupleId)
                .orElseThrow(() -> new TodoException("Tarea no encontrada"));

        TodoImage image = todoImageRepository.findByIdAndTodoItemId(imageId, todoId)
                .orElseThrow(() -> new TodoException("Imagen no encontrada"));

        deleteFile(image.getFilePath());
        todoImageRepository.delete(image);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void deleteFile(String relativePath) {
        try {
            Path path = Paths.get(uploadDir, relativePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo: {}", relativePath);
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private TodoResponse toResponse(TodoItem item) {
        List<TodoImageResponse> images = item.getImages().stream()
                .map(this::toImageResponse)
                .toList();

        return TodoResponse.builder()
                .id(item.getId())
                .coupleId(item.getCoupleId())
                .title(item.getTitle())
                .description(item.getDescription())
                .status(item.getStatus())
                .estimatedDate(item.getEstimatedDate())
                .images(images)
                .createdBy(item.getCreatedBy())
                .updatedBy(item.getUpdatedBy())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }

    private TodoImageResponse toImageResponse(TodoImage img) {
        return TodoImageResponse.builder()
                .id(img.getId())
                .imageUrl(baseUrl + "/api/todos/images/" + img.getFilePath())
                .originalFilename(img.getOriginalFilename())
                .contentType(img.getContentType())
                .fileSize(img.getFileSize())
                .uploadedBy(img.getUploadedBy())
                .uploadedAt(img.getUploadedAt())
                .build();
    }
}
