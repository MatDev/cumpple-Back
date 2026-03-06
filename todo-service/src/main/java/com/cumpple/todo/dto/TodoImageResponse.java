package com.cumpple.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Imagen adjunta a una tarea")
public class TodoImageResponse {
    private UUID id;
    @Schema(description = "URL de descarga de la imagen")
    private String imageUrl;
    private String originalFilename;
    private String contentType;
    private Long fileSize;
    private UUID uploadedBy;
    private LocalDateTime uploadedAt;
}
