package com.taskengine.worker;

import com.taskengine.entity.Task;
import com.taskengine.entity.TaskExecutionHistory;
import com.taskengine.enums.TaskPriority;
import com.taskengine.entity.TaskStatus;
import com.taskengine.repository.TaskExecutionHistoryRepository;
import com.taskengine.repository.TaskRepository;
import com.taskengine.service.LeaseService;
import com.taskengine.service.TaskUpdatePublisher;
import com.taskengine.service.WorkerControlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class Worker {

    private static final Logger log = LoggerFactory.getLogger(Worker.class);

    private static final int MAX_RETRIES = 3;
    private static final int HIGH_PRIORITY_LIMIT = 3;
    private static final int MAX_IN_PROGRESS = 10;
    private static final double FAILURE_PROBABILITY = 0.2;
    private static final int TASK_TIMEOUT_SECONDS = 60;

    private final TaskRepository taskRepository;
    private final LeaseService leaseService;
    private final TaskUpdatePublisher taskUpdatePublisher;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final WorkerControlService workerControlService;
    private final TaskExecutionHistoryRepository historyRepository;

    private final String workerId;

    private final AtomicInteger activeTasks = new AtomicInteger(0);
    private final AtomicInteger totalProcessed = new AtomicInteger(0);
    private final AtomicInteger totalFailed = new AtomicInteger(0);

    private int consecutiveHighCount = 0;

    private final Map<UUID, ScheduledFuture<?>> heartbeatMap = new ConcurrentHashMap<>();
    private final Map<UUID, Instant> executionStartTimes = new ConcurrentHashMap<>();
    private final Set<UUID> cancelledTasks = ConcurrentHashMap.newKeySet();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);

    public Worker(TaskRepository taskRepository,
                  LeaseService leaseService,
                  TaskUpdatePublisher taskUpdatePublisher,
                  StringRedisTemplate redisTemplate,
                  ObjectMapper objectMapper,
                  WorkerControlService workerControlService,
                  TaskExecutionHistoryRepository historyRepository) {
        this.taskRepository = taskRepository;
        this.leaseService = leaseService;
        this.taskUpdatePublisher = taskUpdatePublisher;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.workerControlService = workerControlService;
        this.historyRepository = historyRepository;
        this.workerId = UUID.randomUUID().toString();
        log.info("Worker started with id={}", workerId);
    }

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        if (workerControlService.isPaused()) return;

        long inProgressCount = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
        if (inProgressCount >= MAX_IN_PROGRESS) return;

        List<Task> tasks;
        if (consecutiveHighCount >= HIGH_PRIORITY_LIMIT) {
            tasks = taskRepository.findTop5ByStatusAndPriorityNotOrderByPriorityAndCreatedAt(
                    TaskStatus.PENDING, TaskPriority.HIGH);
            consecutiveHighCount = 0;
        } else {
            tasks = taskRepository.findTop5ByStatusOrderByPriority(TaskStatus.PENDING);
        }

        for (Task task : tasks) {
            UUID taskId = task.getId();
            UUID executionId = UUID.randomUUID();

            boolean leaseAcquired = leaseService.acquireLease(taskId, workerId);
            if (!leaseAcquired) continue;

            int updated = taskRepository.updateToInProgress(
                    taskId, workerId, executionId,
                    Instant.now(), TaskStatus.IN_PROGRESS, TaskStatus.PENDING);

            if (updated == 0) {
                leaseService.releaseLease(taskId);
                continue;
            }

            try {
                Map<?, ?> payload = objectMapper.readValue(task.getPayload(), Map.class);
                Object type = payload.get("type");
                if ("HIGH".equals(String.valueOf(type))) consecutiveHighCount++;
            } catch (Exception ignored) {}

            activeTasks.incrementAndGet();
            pushStats();

            Instant startTime = Instant.now();
            executionStartTimes.put(taskId, startTime);
            executeAsync(task, executionId, startTime);
        }
    }

    private void executeAsync(Task task, UUID executionId, Instant startTime) {
        UUID taskId = task.getId();

        ScheduledFuture<?> heartbeat = scheduler.scheduleAtFixedRate(() -> {
            leaseService.extendLease(taskId, workerId);
            storeHeartbeat();
        }, 5, 5, TimeUnit.SECONDS);

        heartbeatMap.put(taskId, heartbeat);

        scheduler.submit(() -> {
            try {
                simulateExecution(task, executionId, startTime);
            } catch (Exception e) {
                handleFailure(task, executionId, startTime, e);
            }
        });
    }

    private void simulateExecution(Task task, UUID executionId, Instant startTime) {
        UUID taskId = task.getId();

        for (int progress = 10; progress <= 100; progress += 10) {
            if (cancelledTasks.contains(taskId)) {
                stopHeartbeat(taskId);
                leaseService.releaseLease(taskId);
                executionStartTimes.remove(taskId);
                Instant endTime = Instant.now();
                taskRepository.updateToFailed(taskId, task.getRetryCount(), endTime, TaskStatus.FAILED);
                saveHistory(taskId, executionId, "FAILED", startTime, endTime);
                activeTasks.decrementAndGet();
                totalFailed.incrementAndGet();
                pushStats();
                return;
            }

            Instant start = executionStartTimes.get(taskId);
            if (start != null && Instant.now().isAfter(start.plusSeconds(TASK_TIMEOUT_SECONDS))) {
                stopHeartbeat(taskId);
                leaseService.releaseLease(taskId);
                executionStartTimes.remove(taskId);
                Instant endTime = Instant.now();
                taskRepository.updateToFailed(taskId, task.getRetryCount(), endTime, TaskStatus.FAILED);
                saveHistory(taskId, executionId, "FAILED", startTime, endTime);
                activeTasks.decrementAndGet();
                totalFailed.incrementAndGet();
                pushStats();
                return;
            }

            if (Math.random() < FAILURE_PROBABILITY) {
                throw new RuntimeException("Simulated failure at progress=" + progress);
            }

            taskRepository.updateProgress(taskId, progress, Instant.now());
            taskUpdatePublisher.publishProgress(taskId, progress);

            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }

        stopHeartbeat(taskId);
        Instant endTime = Instant.now();
        String result = "{\"status\":\"done\"}";

        int updated = taskRepository.updateToCompleted(
                taskId, executionId, result, endTime, TaskStatus.COMPLETED, TaskStatus.IN_PROGRESS);

        executionStartTimes.remove(taskId);

        if (updated > 0) {
            leaseService.releaseLease(taskId);
            taskUpdatePublisher.publishCompletion(taskId, result);
            saveHistory(taskId, executionId, "COMPLETED", startTime, endTime);
            activeTasks.decrementAndGet();
            totalProcessed.incrementAndGet();
            pushStats();
        }
    }

    private void handleFailure(Task task, UUID executionId, Instant startTime, Exception e) {
        UUID taskId = task.getId();
        stopHeartbeat(taskId);
        leaseService.releaseLease(taskId);
        executionStartTimes.remove(taskId);

        Instant endTime = Instant.now();
        int retryCount = task.getRetryCount() + 1;

        saveHistory(taskId, executionId, "FAILED", startTime, endTime);
        activeTasks.decrementAndGet();
        totalFailed.incrementAndGet();
        pushStats();

        if (retryCount > MAX_RETRIES) {
            taskRepository.updateToFailed(taskId, retryCount, endTime, TaskStatus.FAILED);
            log.warn("Task {} permanently failed after {} retries", taskId, retryCount);
        } else {
            long backoff = (long) Math.pow(2, retryCount) * 1000L;
            scheduler.schedule(() ->
                            taskRepository.updateToPending(taskId, retryCount, Instant.now(), TaskStatus.PENDING),
                    backoff, TimeUnit.MILLISECONDS);
        }
    }

    private void saveHistory(UUID taskId, UUID executionId, String status, Instant startTime, Instant endTime) {
        try {
            long durationMs = endTime.toEpochMilli() - startTime.toEpochMilli();
            historyRepository.save(new TaskExecutionHistory(
                    taskId, workerId, executionId, status, startTime, endTime, durationMs));
        } catch (Exception ex) {
            log.warn("Failed to save execution history for task {}", taskId, ex);
        }
    }

    private void stopHeartbeat(UUID taskId) {
        ScheduledFuture<?> hb = heartbeatMap.remove(taskId);
        if (hb != null) hb.cancel(false);
    }

    @Scheduled(fixedDelay = 5000)
    public void storeHeartbeat() {
        redisTemplate.opsForValue().set("worker:" + workerId + ":heartbeat",
                String.valueOf(Instant.now().toEpochMilli()));
    }

    private void pushStats() {
        try {
            redisTemplate.opsForValue().set("worker:" + workerId + ":stats",
                    objectMapper.writeValueAsString(Map.of(
                            "activeTasks", activeTasks.get(),
                            "totalProcessed", totalProcessed.get(),
                            "totalFailed", totalFailed.get())));
        } catch (Exception e) {
            log.warn("Failed to push worker stats", e);
        }
    }

    public boolean isCancelled(UUID taskId) { return cancelledTasks.contains(taskId); }
    public void cancelTask(UUID taskId) { cancelledTasks.add(taskId); }
    public String getWorkerId() { return workerId; }
}