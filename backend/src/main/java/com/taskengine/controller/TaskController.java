package com.taskengine.controller;

import com.taskengine.dto.request.CreateTaskRequest;
import com.taskengine.dto.response.TaskResponse;
import com.taskengine.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public TaskResponse createTask(@RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTaskById(@PathVariable UUID taskId) {
        return taskService.getTaskById(taskId);
    }

    @GetMapping
    public List<TaskResponse> getTasksByStatus(@RequestParam String status) {
        return taskService.getTasksByStatus(status);
    }
    @PostMapping("/{taskId}/cancel")
    public ResponseEntity<TaskResponse> cancelTask(@PathVariable UUID taskId) {
        TaskResponse response = taskService.cancelTask(taskId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}