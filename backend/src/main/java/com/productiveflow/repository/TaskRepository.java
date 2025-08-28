package com.productiveflow.repository;

import com.productiveflow.model.Task;
import com.productiveflow.model.TaskStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    // Find tasks by user ID
    List<Task> findByUserId(String userId);

    // Find tasks by user ID and status
    List<Task> findByUserIdAndStatus(String userId, TaskStatus status);

    // Find tasks by user ID ordered by creation date
    List<Task> findByUserIdOrderByCreatedAtDesc(String userId);

    // Find tasks by user ID ordered by due date
    List<Task> findByUserIdOrderByDueDateAsc(String userId);

    // Find tasks by user ID and priority
    List<Task> findByUserIdAndPriority(String userId, Integer priority);

    // Find overdue tasks for a user
    @Query("{ 'userId': ?0, 'dueDate': { $lt: ?1 }, 'status': { $ne: 'COMPLETED' } }")
    List<Task> findOverdueTasksByUserId(String userId, LocalDateTime currentDateTime);

    // Find tasks due today for a user
    @Query("{ 'userId': ?0, 'dueDate': { $gte: ?1, $lt: ?2 }, 'status': { $ne: 'COMPLETED' } }")
    List<Task> findTasksDueTodayByUserId(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    // Find tasks by user ID and tags
    @Query("{ 'userId': ?0, 'tags': { $in: ?1 } }")
    List<Task> findByUserIdAndTagsIn(String userId, List<String> tags);

    // Search tasks by title or description
    @Query("{ 'userId': ?0, $or: [ { 'title': { $regex: ?1, $options: 'i' } }, { 'description': { $regex: ?1, $options: 'i' } } ] }")
    List<Task> searchTasksByUserIdAndTitleOrDescription(String userId, String searchTerm);

    // Find task by ID and user ID (for security)
    Optional<Task> findByIdAndUserId(String taskId, String userId);

    // Count tasks by user ID and status
    long countByUserIdAndStatus(String userId, TaskStatus status);

    // Delete tasks by user ID
    void deleteByUserId(String userId);

    // Find tasks created within a date range
    @Query("{ 'userId': ?0, 'createdAt': { $gte: ?1, $lte: ?2 } }")
    List<Task> findTasksByUserIdAndCreatedDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate);

    // Find tasks updated after a specific date (for sync purposes)
    @Query("{ 'userId': ?0, 'updatedAt': { $gte: ?1 } }")
    List<Task> findTasksByUserIdUpdatedAfter(String userId, LocalDateTime lastSyncTime);
}
