package com.taskengine.service;

import com.taskengine.dto.response.SystemStatsResponse;
import com.taskengine.dto.response.WorkerHealth;
import com.taskengine.entity.TaskStatus;
import com.taskengine.repository.TaskRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ObservabilityService {

    private final TaskRepository taskRepository;
    private final StringRedisTemplate redisTemplate;

    public ObservabilityService(TaskRepository taskRepository, StringRedisTemplate redisTemplate) {
        this.taskRepository = taskRepository;
        this.redisTemplate = redisTemplate;
    }

    public SystemStatsResponse getSystemStats() {
        long pending = taskRepository.countByStatus(TaskStatus.PENDING);
        long inProgress = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
        long completed = taskRepository.countByStatus(TaskStatus.COMPLETED);
        long failed = taskRepository.countByStatus(TaskStatus.FAILED);

        List<WorkerHealth> workers = buildWorkerHealthList();

        return new SystemStatsResponse(pending, inProgress, completed, failed, workers);
    }

    private List<WorkerHealth> buildWorkerHealthList() {
        List<WorkerHealth> result = new ArrayList<>();

        Set<String> keys = redisTemplate.keys("worker:*:heartbeat");
        if (keys == null || keys.isEmpty()) {
            return result;
        }

        for (String key : keys) {
            String workerId = extractWorkerId(key);
            if (workerId == null) continue;

            String heartbeatValue = redisTemplate.opsForValue().get(key);
            Long lastHeartbeat = null;
            if (heartbeatValue != null) {
                try {
                    lastHeartbeat = Long.parseLong(heartbeatValue);
                } catch (NumberFormatException ignored) {}
            }

            result.add(new WorkerHealth(workerId, lastHeartbeat, 0, 0, 0));
        }

        return result;
    }

    private String extractWorkerId(String key) {
        // key format: worker:{workerId}:heartbeat
        String[] parts = key.split(":");
        if (parts.length < 3) return null;
        // workerId may contain colons; reconstruct between first and last segment
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < parts.length - 1; i++) {
            if (i > 1) sb.append(":");
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}