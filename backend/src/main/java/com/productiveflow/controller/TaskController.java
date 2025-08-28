package com.productiveflow.controller;

import com.productiveflow.dto.CreateTaskRequest;
import com.productiveflow.dto.UpdateTaskRequest;
import com.productiveflow.dto.TaskResponse;
import com.productiveflow.model.TaskStatus;
import com.productiveflow.service.TaskService;
import com.productiveflow.service.TaskService.TaskStatistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:3000")
public class TaskController {

    @Autowired
    private TaskService taskService;

    // Create a new task
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            TaskResponse response = taskService.createTask(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // Get all tasks for the authenticated user
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.getAllTasksByUser(userId);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get task by ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable String id,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            Optional<TaskResponse> task = taskService.getTaskById(id, userId);
            
            if (task.isPresent()) {
                return ResponseEntity.ok(task.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Update a task
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskRequest request,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            TaskResponse response = taskService.updateTask(id, request, userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Delete a task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable String id,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            boolean deleted = taskService.deleteTask(id, userId);
            
            if (deleted) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get tasks by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponse>> getTasksByStatus(
            @PathVariable String status,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            TaskStatus taskStatus = TaskStatus.fromString(status);
            List<TaskResponse> tasks = taskService.getTasksByStatus(userId, taskStatus);
            return ResponseEntity.ok(tasks);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Update task status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable String id,
            @RequestParam String status,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            TaskStatus taskStatus = TaskStatus.fromString(status);
            TaskResponse response = taskService.updateTaskStatus(id, taskStatus, userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get overdue tasks
    @GetMapping("/overdue")
    public ResponseEntity<List<TaskResponse>> getOverdueTasks(Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.getOverdueTasks(userId);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get tasks due today
    @GetMapping("/due-today")
    public ResponseEntity<List<TaskResponse>> getTasksDueToday(Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.getTasksDueToday(userId);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Search tasks
    @GetMapping("/search")
    public ResponseEntity<List<TaskResponse>> searchTasks(
            @RequestParam String q,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.searchTasks(userId, q);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get tasks by priority
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskResponse>> getTasksByPriority(
            @PathVariable Integer priority,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.getTasksByPriority(userId, priority);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get tasks by tags
    @GetMapping("/tags")
    public ResponseEntity<List<TaskResponse>> getTasksByTags(
            @RequestParam List<String> tags,
            Authentication authentication) {
        try {
            String userId = authentication.getName();
            List<TaskResponse> tasks = taskService.getTasksByTags(userId, tags);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get task statistics
    @GetMapping("/stats")
    public ResponseEntity<TaskStatistics> getTaskStatistics(Authentication authentication) {
        try {
            String userId = authentication.getName();
            TaskStatistics stats = taskService.getTaskStatistics(userId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Health check endpoint for tasks
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Task service is running");
    }
}
