package com.taskengine.repository;

import com.taskengine.entity.Task;
import com.taskengine.enums.TaskPriority;
import com.taskengine.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.security.Timestamp;
import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByStatus(TaskStatus status);
    List<Task> findTop5ByStatus(TaskStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Task t SET t.status = :newStatus, t.workerId = :workerId, t.executionId = :executionId, t.updatedAt = :updatedAt WHERE t.id = :taskId AND t.status = :expectedStatus")
    int updateToInProgress(
            @Param("taskId") UUID taskId,
            @Param("workerId") String workerId,
            @Param("executionId") UUID executionId,
            @Param("updatedAt") Timestamp updatedAt,
            @Param("newStatus") TaskStatus newStatus,
            @Param("expectedStatus") TaskStatus expectedStatus
    );
    @Modifying
    @Transactional
    @Query("UPDATE Task t SET t.resultInline = :result, t.status = :newStatus, t.updatedAt = :updatedAt WHERE t.id = :taskId AND t.executionId = :executionId AND t.status = :expectedStatus")
    int updateToCompleted(
            @Param("taskId") UUID taskId,
            @Param("executionId") UUID executionId,
            @Param("result") String result,
            @Param("updatedAt") Timestamp updatedAt,
            @Param("newStatus") TaskStatus newStatus,
            @Param("expectedStatus") TaskStatus expectedStatus
    );

    @Modifying
    @Transactional
    @Query("UPDATE Task t SET t.status = :newStatus, t.retryCount = :retryCount, t.updatedAt = :updatedAt WHERE t.id = :taskId")
    void updateToFailed(
            @Param("taskId") UUID taskId,
            @Param("retryCount") int retryCount,
            @Param("updatedAt") Timestamp updatedAt,
            @Param("newStatus") TaskStatus newStatus
    );

    @Modifying
    @Transactional
    @Query("UPDATE Task t SET t.status = :newStatus, t.retryCount = :retryCount, t.updatedAt = :updatedAt WHERE t.id = :taskId")
    void updateToPending(
            @Param("taskId") UUID taskId,
            @Param("retryCount") int retryCount,
            @Param("updatedAt") Timestamp updatedAt,
            @Param("newStatus") TaskStatus newStatus
    );

    @Modifying
    @Transactional
    @Query("UPDATE Task t SET t.updatedAt = :updatedAt WHERE t.id = :taskId")
    void updateProgress(
            @Param("taskId") UUID taskId,
            @Param("progress") int progress,
            @Param("updatedAt") Timestamp updatedAt
    );
    @Query("SELECT t FROM Task t WHERE t.status = :status AND t.updatedAt < :threshold")
    List<Task> findStaleInProgressTasks(
            @Param("status") TaskStatus status,
            @Param("threshold") Timestamp threshold
    );

    @Query("SELECT t FROM Task t WHERE t.status = :status ORDER BY " +
            "CASE t.priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 END, " +
            "t.createdAt ASC")
    List<Task> findTop5ByStatusOrderByPriority(@Param("status") TaskStatus status);

    long countByStatus(TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.status = :status AND t.priority != :priority " +
            "ORDER BY CASE t.priority WHEN 'MEDIUM' THEN 1 WHEN 'LOW' THEN 2 END, t.createdAt ASC")
    List<Task> findTop5ByStatusAndPriorityNotOrderByPriorityAndCreatedAt(
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority);
}