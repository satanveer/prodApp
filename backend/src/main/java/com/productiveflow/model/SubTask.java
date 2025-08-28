package com.productiveflow.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class SubTask {

    @NotBlank(message = "SubTask title is required")
    @Size(max = 200, message = "SubTask title must be less than 200 characters")
    private String title;

    @Size(max = 500, message = "SubTask description must be less than 500 characters")
    private String description;

    private boolean completed;

    private LocalDateTime completedAt;

    private LocalDateTime createdAt;

    // Constructors
    public SubTask() {
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    public SubTask(String title) {
        this();
        this.title = title;
    }

    public SubTask(String title, String description) {
        this(title);
        this.description = description;
    }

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

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (completed && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        } else if (!completed) {
            this.completedAt = null;
        }
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public void markCompleted() {
        setCompleted(true);
    }

    public void markIncomplete() {
        setCompleted(false);
    }

    @Override
    public String toString() {
        return "SubTask{" +
                "title='" + title + '\'' +
                ", completed=" + completed +
                ", completedAt=" + completedAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SubTask subTask = (SubTask) o;

        if (completed != subTask.completed) return false;
        if (!title.equals(subTask.title)) return false;
        return description != null ? description.equals(subTask.description) : subTask.description == null;
    }

    @Override
    public int hashCode() {
        int result = title.hashCode();
        result = 31 * result + (description != null ? description.hashCode() : 0);
        result = 31 * result + (completed ? 1 : 0);
        return result;
    }
}
