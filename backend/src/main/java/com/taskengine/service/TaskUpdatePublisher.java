package com.taskengine.service;

import com.taskengine.dto.TaskUpdatePayload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TaskUpdatePublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public TaskUpdatePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendProgressUpdate(UUID taskId, int progress) {
        TaskUpdatePayload payload = new TaskUpdatePayload();
        payload.setTaskId(taskId);
        payload.setStatus("IN_PROGRESS");
        payload.setProgress(progress);
        payload.setResult(null);
        messagingTemplate.convertAndSend("/task-updates", payload);
    }

    public void sendCompletionUpdate(UUID taskId, Object result) {
        TaskUpdatePayload payload = new TaskUpdatePayload();
        payload.setTaskId(taskId);
        payload.setStatus("COMPLETED");
        payload.setProgress(null);
        payload.setResult(result);
        messagingTemplate.convertAndSend("/task-updates", payload);
    }
}