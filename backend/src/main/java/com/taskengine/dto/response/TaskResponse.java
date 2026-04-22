package com.taskengine.dto.response;

import java.util.UUID;

public class TaskResponse {

    private UUID taskId;
    private String status;
    private Object result;

    public UUID getTaskId() { return taskId; }
    public void setTaskId(UUID taskId) { this.taskId = taskId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Object getResult() { return result; }
    public void setResult(Object result) { this.result = result; }
}