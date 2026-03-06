package com.cumpple.todo.repository;

import com.cumpple.todo.entity.TodoImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TodoImageRepository extends JpaRepository<TodoImage, UUID> {

    Optional<TodoImage> findByIdAndTodoItemId(UUID imageId, UUID todoId);
}
