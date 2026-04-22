package com.taskengine.reaper;

import com.taskengine.entity.TaskStatus;
import com.taskengine.repository.TaskRepository;
import com.taskengine.service.LeaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class Reaper {

    private static final Logger log = LoggerFactory.getLogger(Reaper.class);

    private final TaskRepository taskRepository;
    private final LeaseService leaseService;

    public Reaper(TaskRepository taskRepository, LeaseService leaseService) {
        this.taskRepository = taskRepository;
        this.leaseService = leaseService;
    }

    @Scheduled(fixedDelay = 30000)
    public void run() {
        runOnce();
    }

    public void runOnce() {
        var threshold = Instant.now().minusSeconds(60);
        var staleTasks = taskRepository.findStaleInProgressTasks(TaskStatus.IN_PROGRESS, threshold);
        for (var task : staleTasks) {
            boolean hasLease = leaseService.hasActiveLease(task.getId());
            if (!hasLease) {
                taskRepository.updateToPending(task.getId(), task.getRetryCount(), Instant.now(), TaskStatus.PENDING);
                log.info("Reaper reset stale task {}", task.getId());
            }
        }
    }
}