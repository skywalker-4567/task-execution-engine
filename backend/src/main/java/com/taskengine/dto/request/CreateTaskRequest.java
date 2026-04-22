package com.taskengine.dto.request;

import java.util.Map;

public class CreateTaskRequest {

    private Map<String, Object> payload;

    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }
}