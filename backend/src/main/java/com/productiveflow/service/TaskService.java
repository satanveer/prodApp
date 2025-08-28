package com.productiveflow.service;

import com.productiveflow.dto.CreateTaskRequest;
import com.productiveflow.dto.UpdateTaskRequest;
import com.productiveflow.dto.TaskResponse;
import com.productiveflow.model.Task;
import com.productiveflow.model.TaskStatus;
import com.productiveflow.model.SubTask;
import com.productiveflow.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    // @Autowired
    // private WebSocketService webSocketService;

    // Create a new task
    public TaskResponse createTask(CreateTaskRequest request, String userId) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setDueDate(request.getDueDate());
        task.setUserId(userId);
        task.setPriority(request.getPriority() != null ? request.getPriority() : 2);
        task.setTags(request.getTags());

        // Convert SubTaskRequests to SubTasks
        if (request.getSubTasks() != null) {
            List<SubTask> subTasks = request.getSubTasks().stream()
                .map(subTaskReq -> new SubTask(subTaskReq.getTitle(), subTaskReq.getDescription()))
                .collect(Collectors.toList());
            task.setSubTasks(subTasks);
        }

        Task savedTask = taskRepository.save(task);
        TaskResponse response = new TaskResponse(savedTask);

        // TODO: Send real-time update when WebSocket is configured
        // webSocketService.sendTaskUpdate(userId, "TASK_CREATED", response);

        return response;
    }

    // Get all tasks for a user
    public List<TaskResponse> getAllTasksByUser(String userId) {
        List<Task> tasks = taskRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Get tasks by status for a user
    public List<TaskResponse> getTasksByStatus(String userId, TaskStatus status) {
        List<Task> tasks = taskRepository.findByUserIdAndStatus(userId, status);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Get task by ID
    public Optional<TaskResponse> getTaskById(String taskId, String userId) {
        Optional<Task> task = taskRepository.findByIdAndUserId(taskId, userId);
        return task.map(TaskResponse::new);
    }

    // Update a task
    public TaskResponse updateTask(String taskId, UpdateTaskRequest request, String userId) {
        Optional<Task> existingTaskOpt = taskRepository.findByIdAndUserId(taskId, userId);
        
        if (existingTaskOpt.isEmpty()) {
            throw new RuntimeException("Task not found or access denied");
        }

        Task existingTask = existingTaskOpt.get();

        // Update fields if provided
        if (request.getTitle() != null) {
            existingTask.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existingTask.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            existingTask.setStatus(request.getStatus());
        }
        if (request.getDueDate() != null) {
            existingTask.setDueDate(request.getDueDate());
        }
        if (request.getPriority() != null) {
            existingTask.setPriority(request.getPriority());
        }
        if (request.getTags() != null) {
            existingTask.setTags(request.getTags());
        }

        // Update SubTasks if provided
        if (request.getSubTasks() != null) {
            List<SubTask> subTasks = request.getSubTasks().stream()
                .map(subTaskReq -> {
                    SubTask subTask = new SubTask(subTaskReq.getTitle(), subTaskReq.getDescription());
                    subTask.setCompleted(subTaskReq.isCompleted());
                    return subTask;
                })
                .collect(Collectors.toList());
            existingTask.setSubTasks(subTasks);
        }

        Task updatedTask = taskRepository.save(existingTask);
        TaskResponse response = new TaskResponse(updatedTask);

        // TODO: Send real-time update when WebSocket is configured
        // webSocketService.sendTaskUpdate(userId, "TASK_UPDATED", response);

        return response;
    }

    // Delete a task
    public boolean deleteTask(String taskId, String userId) {
        Optional<Task> task = taskRepository.findByIdAndUserId(taskId, userId);
        
        if (task.isEmpty()) {
            return false;
        }

        taskRepository.deleteById(taskId);

        // TODO: Send real-time update when WebSocket is configured
        // webSocketService.sendTaskUpdate(userId, "TASK_DELETED", new TaskResponse(task.get()));

        return true;
    }

    // Get overdue tasks
    public List<TaskResponse> getOverdueTasks(String userId) {
        List<Task> tasks = taskRepository.findOverdueTasksByUserId(userId, LocalDateTime.now());
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Get tasks due today
    public List<TaskResponse> getTasksDueToday(String userId) {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        List<Task> tasks = taskRepository.findTasksDueTodayByUserId(userId, startOfDay, endOfDay);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Search tasks
    public List<TaskResponse> searchTasks(String userId, String searchTerm) {
        List<Task> tasks = taskRepository.searchTasksByUserIdAndTitleOrDescription(userId, searchTerm);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Get tasks by priority
    public List<TaskResponse> getTasksByPriority(String userId, Integer priority) {
        List<Task> tasks = taskRepository.findByUserIdAndPriority(userId, priority);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Get tasks by tags
    public List<TaskResponse> getTasksByTags(String userId, List<String> tags) {
        List<Task> tasks = taskRepository.findByUserIdAndTagsIn(userId, tags);
        return tasks.stream()
            .map(TaskResponse::new)
            .collect(Collectors.toList());
    }

    // Update task status
    public TaskResponse updateTaskStatus(String taskId, TaskStatus status, String userId) {
        Optional<Task> existingTaskOpt = taskRepository.findByIdAndUserId(taskId, userId);
        
        if (existingTaskOpt.isEmpty()) {
            throw new RuntimeException("Task not found or access denied");
        }

        Task existingTask = existingTaskOpt.get();
        existingTask.setStatus(status);

        Task updatedTask = taskRepository.save(existingTask);
        TaskResponse response = new TaskResponse(updatedTask);

        // TODO: Send real-time update when WebSocket is configured
        // webSocketService.sendTaskUpdate(userId, "TASK_STATUS_UPDATED", response);

        return response;
    }

    // Get task statistics for a user
    public TaskStatistics getTaskStatistics(String userId) {
        long todoCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.TODO);
        long inProgressCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS);
        long completedCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.COMPLETED);
        long overdueCount = taskRepository.findOverdueTasksByUserId(userId, LocalDateTime.now()).size();

        return new TaskStatistics(todoCount, inProgressCount, completedCount, overdueCount);
    }

    // Inner class for task statistics
    public static class TaskStatistics {
        private long todoCount;
        private long inProgressCount;
        private long completedCount;
        private long overdueCount;

        public TaskStatistics(long todoCount, long inProgressCount, long completedCount, long overdueCount) {
            this.todoCount = todoCount;
            this.inProgressCount = inProgressCount;
            this.completedCount = completedCount;
            this.overdueCount = overdueCount;
        }

        // Getters
        public long getTodoCount() { return todoCount; }
        public long getInProgressCount() { return inProgressCount; }
        public long getCompletedCount() { return completedCount; }
        public long getOverdueCount() { return overdueCount; }
        public long getTotalCount() { return todoCount + inProgressCount + completedCount; }
    }
}
