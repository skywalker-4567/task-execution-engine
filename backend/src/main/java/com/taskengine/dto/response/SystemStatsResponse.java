package com.taskengine.dto.response;

import java.util.List;

public class SystemStatsResponse {

    private long pendingTasks;
    private long inProgressTasks;
    private long completedTasks;
    private long failedTasks;
    private List<WorkerHealth> workers;

    public SystemStatsResponse() {}

    public SystemStatsResponse(long pendingTasks, long inProgressTasks, long completedTasks, long failedTasks, List<WorkerHealth> workers) {
        this.pendingTasks = pendingTasks;
        this.inProgressTasks = inProgressTasks;
        this.completedTasks = completedTasks;
        this.failedTasks = failedTasks;
        this.workers = workers;
    }

    public long getPendingTasks() { return pendingTasks; }
    public void setPendingTasks(long pendingTasks) { this.pendingTasks = pendingTasks; }

    public long getInProgressTasks() { return inProgressTasks; }
    public void setInProgressTasks(long inProgressTasks) { this.inProgressTasks = inProgressTasks; }

    public long getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }

    public long getFailedTasks() { return failedTasks; }
    public void setFailedTasks(long failedTasks) { this.failedTasks = failedTasks; }

    public List<WorkerHealth> getWorkers() { return workers; }
    public void setWorkers(List<WorkerHealth> workers) { this.workers = workers; }
}