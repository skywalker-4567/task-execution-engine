package com.taskengine.dto.response;

public class WorkerHealth {

    private String workerId;
    private Long lastHeartbeat;
    private int activeTasks;
    private int totalProcessed;
    private int totalFailed;

    public WorkerHealth() {}

    public WorkerHealth(String workerId, Long lastHeartbeat, int activeTasks, int totalProcessed, int totalFailed) {
        this.workerId = workerId;
        this.lastHeartbeat = lastHeartbeat;
        this.activeTasks = activeTasks;
        this.totalProcessed = totalProcessed;
        this.totalFailed = totalFailed;
    }

    public String getWorkerId() { return workerId; }
    public void setWorkerId(String workerId) { this.workerId = workerId; }

    public Long getLastHeartbeat() { return lastHeartbeat; }
    public void setLastHeartbeat(Long lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }

    public int getActiveTasks() { return activeTasks; }
    public void setActiveTasks(int activeTasks) { this.activeTasks = activeTasks; }

    public int getTotalProcessed() { return totalProcessed; }
    public void setTotalProcessed(int totalProcessed) { this.totalProcessed = totalProcessed; }

    public int getTotalFailed() { return totalFailed; }
    public void setTotalFailed(int totalFailed) { this.totalFailed = totalFailed; }
}