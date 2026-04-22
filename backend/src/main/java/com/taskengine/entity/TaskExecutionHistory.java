package com.taskengine.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "task_execution_history")
public class TaskExecutionHistory {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "worker_id", nullable = false)
    private String workerId;

    @Column(name = "execution_id", nullable = false)
    private UUID executionId;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    public TaskExecutionHistory() {}

    public TaskExecutionHistory(UUID taskId, String workerId, UUID executionId,
                                String status, Instant startTime, Instant endTime, long durationMs) {
        this.taskId = taskId;
        this.workerId = workerId;
        this.executionId = executionId;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMs = durationMs;
    }

    public UUID getId() { return id; }
    public UUID getTaskId() { return taskId; }
    public String getWorkerId() { return workerId; }
    public UUID getExecutionId() { return executionId; }
    public String getStatus() { return status; }
    public Instant getStartTime() { return startTime; }
    public Instant getEndTime() { return endTime; }
    public long getDurationMs() { return durationMs; }
}