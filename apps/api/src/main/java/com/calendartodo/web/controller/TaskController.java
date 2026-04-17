package com.calendartodo.web.controller;

import com.calendartodo.application.usecase.TaskUseCase;
import com.calendartodo.domain.entity.Task;
import com.calendartodo.web.dto.CreateTaskRequest;
import com.calendartodo.web.dto.UpdateTaskRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Task 控制器
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskUseCase taskUseCase;

    /**
     * Get current authenticated user ID from SecurityContext
     */
    private UUID getCurrentUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasks(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        UUID userId = getCurrentUserId();
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(taskUseCase.getTasksByDateRange(userId, startDate, endDate));
        }
        return ResponseEntity.ok(taskUseCase.getTasksByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.getTaskById(id, userId));
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody CreateTaskRequest request) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskUseCase.createTask(userId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable UUID id,
            @RequestBody UpdateTaskRequest request) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.updateTask(id, userId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        taskUseCase.softDeleteTask(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.completeTask(id, userId));
    }

    @PatchMapping("/{id}/uncomplete")
    public ResponseEntity<Task> uncompleteTask(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.uncompleteTask(id, userId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Task>> searchTasks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "false") Boolean inTrash) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.searchTasks(userId, q, inTrash));
    }

    @GetMapping("/unfinished")
    public ResponseEntity<List<Task>> getUnfinishedTasks() {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.getUnfinishedTasks(userId));
    }

    @GetMapping("/trash")
    public ResponseEntity<List<Task>> getTrashTasks() {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.getTrashTasks(userId));
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Task> restoreTask(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(taskUseCase.restoreTask(id, userId));
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> permanentlyDeleteTask(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        taskUseCase.permanentlyDeleteTask(id, userId);
        return ResponseEntity.noContent().build();
    }
}
