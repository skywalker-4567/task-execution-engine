package com.taskengine.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class TaskMetrics {

    private final Counter tasksCreated;
    private final Counter tasksCompleted;
    private final Counter tasksFailed;
    private final AtomicInteger activeTasks = new AtomicInteger(0);

    public TaskMetrics(MeterRegistry registry) {
        this.tasksCreated = Counter.builder("tasks.created")
                .description("Total tasks created")
                .register(registry);

        this.tasksCompleted = Counter.builder("tasks.completed")
                .description("Total tasks completed")
                .register(registry);

        this.tasksFailed = Counter.builder("tasks.failed")
                .description("Total tasks failed")
                .register(registry);

        Gauge.builder("tasks.active", activeTasks, AtomicInteger::get)
                .description("Currently active tasks")
                .register(registry);
    }

    public void incrementCreated()   { tasksCreated.increment(); }
    public void incrementCompleted() { tasksCompleted.increment(); }
    public void incrementFailed()    { tasksFailed.increment(); }
    public void incrementActive()    { activeTasks.incrementAndGet(); }
    public void decrementActive()    { activeTasks.decrementAndGet(); }
}