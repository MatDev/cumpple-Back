package com.cumpple.todo.repository;

import com.cumpple.todo.entity.TodoItem;
import com.cumpple.todo.entity.TodoStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TodoRepository extends JpaRepository<TodoItem, UUID> {

    List<TodoItem> findByCoupleIdOrderByCreatedAtDesc(UUID coupleId);

    List<TodoItem> findByCoupleIdAndStatusOrderByCreatedAtDesc(UUID coupleId, TodoStatus status);

    Optional<TodoItem> findByIdAndCoupleId(UUID id, UUID coupleId);
}
