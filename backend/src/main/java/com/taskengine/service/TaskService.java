package com.taskengine.service;

import com.taskengine.dto.request.CreateTaskRequest;
import com.taskengine.dto.response.TaskResponse;
import com.taskengine.entity.Task;
import com.taskengine.entity.TaskStatus;
import com.taskengine.enums.TaskPriority;
import com.taskengine.repository.TaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper;

    public TaskService(TaskRepository taskRepository, ObjectMapper objectMapper) {
        this.taskRepository = taskRepository;
        this.objectMapper = objectMapper;
    }

    public TaskResponse createTask(CreateTaskRequest request) {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setStatus(TaskStatus.PENDING);
        task.setPriority(TaskPriority.MEDIUM);
        task.setRetryCount(0);
        task.setWorkerId(null);
        task.setExecutionId(null);
        task.setResultInline(null);
        task.setResultRef(null);

        try {
            task.setPayload(objectMapper.writeValueAsString(request.getPayload()));
        } catch (Exception e) {
            task.setPayload(null);
        }

        Timestamp now = Timestamp.from(Instant.now());
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        taskRepository.save(task);

        log.info("[TASK] Created | taskId={} priority={} status={}",
                task.getId(), task.getPriority(), task.getStatus());

        return mapToResponse(task);
    }

    public TaskResponse getTaskById(UUID taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) return null;
        return mapToResponse(task);
    }

    public List<TaskResponse> getTasksByStatus(String status) {
        TaskStatus taskStatus = TaskStatus.valueOf(status);
        List<Task> tasks = taskRepository.findByStatus(taskStatus);
        return tasks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TaskResponse mapToResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setTaskId(task.getId());
        response.setStatus(task.getStatus().name());
        response.setResult(task.getResultInline());
        return response;
    }
    public TaskResponse cancelTask(UUID taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) return null;

        if (task.getStatus() == TaskStatus.PENDING) {
            taskRepository.updateToFailed(
                    taskId,
                    task.getRetryCount(),
                    Timestamp.from(Instant.now()),
                    TaskStatus.FAILED
            );
            task.setStatus(TaskStatus.FAILED);
        } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
            cancelledTasks.add(taskId);
        }

        return new TaskResponse(task.getId(), task.getStatus(), task.getResultInline());
    }
    private final Set<UUID> cancelledTasks = ConcurrentHashMap.newKeySet();

    public boolean isCancelled(UUID taskId) {
        return cancelledTasks.contains(taskId);
    }
}