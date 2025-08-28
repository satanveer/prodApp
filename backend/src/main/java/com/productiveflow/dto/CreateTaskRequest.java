package com.productiveflow.dto;

import com.productiveflow.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class CreateTaskRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be less than 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;

    @NotNull(message = "Status is required")
    private TaskStatus status;

    private LocalDateTime dueDate;

    private Integer priority; // 1 (High), 2 (Medium), 3 (Low)

    private List<String> tags;

    private List<SubTaskRequest> subTasks;

    // Constructors
    public CreateTaskRequest() {}

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<SubTaskRequest> getSubTasks() {
        return subTasks;
    }

    public void setSubTasks(List<SubTaskRequest> subTasks) {
        this.subTasks = subTasks;
    }

    public static class SubTaskRequest {
        @NotBlank(message = "SubTask title is required")
        @Size(max = 200, message = "SubTask title must be less than 200 characters")
        private String title;

        @Size(max = 500, message = "SubTask description must be less than 500 characters")
        private String description;

        public SubTaskRequest() {}

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
