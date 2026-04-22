package com.taskengine.dto;

import java.util.UUID;

public class TaskUpdatePayload {

    private UUID taskId;
    private String status;
    private Integer progress;
    private Object result;

    public UUID getTaskId() { return taskId; }
    public void setTaskId(UUID taskId) { this.taskId = taskId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }

    public Object getResult() { return result; }
    public void setResult(Object result) { this.result = result; }
}