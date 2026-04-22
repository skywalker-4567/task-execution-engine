package com.taskengine.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class TaskEventProducer {

    private static final Logger log   = LoggerFactory.getLogger(TaskEventProducer.class);
    private static final String TOPIC = "task.events";
    private static final String DLQ   = "task.dlq";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TaskEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(TaskEventType type, UUID taskId, String workerId) {
        TaskEvent event = new TaskEvent(
                UUID.randomUUID(),
                type,
                taskId,
                workerId,
                Instant.now()
        );
        kafkaTemplate.send(TOPIC, taskId.toString(), event);
        log.info("[KAFKA] Event published | topic={} type={} taskId={} workerId={}",
                TOPIC, type, taskId, workerId);
    }

    public void publishToDlq(UUID taskId, String payload, String failureReason) {
        DlqEvent event = new DlqEvent(
                taskId,
                payload,
                failureReason,
                Instant.now()
        );
        kafkaTemplate.send(DLQ, taskId.toString(), event);
        log.warn("[KAFKA] Task sent to DLQ | topic={} taskId={} reason={}",
                DLQ, taskId, failureReason);
    }

    public enum TaskEventType {
        TASK_CREATED,
        TASK_STARTED,
        TASK_COMPLETED,
        TASK_FAILED
    }

    public record TaskEvent(
            UUID eventId,
            TaskEventType type,
            UUID taskId,
            String workerId,
            Instant timestamp
    ) {}

    public record DlqEvent(
            UUID taskId,
            String payload,
            String failureReason,
            Instant timestamp
    ) {}
}