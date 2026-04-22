package com.taskengine.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TaskEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TaskEventConsumer.class);

    @KafkaListener(topics = "task.events", groupId = "task-engine-group")
    public void consume(com.engine.task.kafka.TaskEventProducer.TaskEvent event) {
        log.info("[KAFKA] Event received | eventId={} type={} taskId={} workerId={} timestamp={}",
                event.eventId(),
                event.type(),
                event.taskId(),
                event.workerId(),
                event.timestamp()
        );
    }
}