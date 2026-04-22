package com.taskengine.repository;

import com.engine.task.entity.TaskExecutionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TaskExecutionHistoryRepository extends JpaRepository<TaskExecutionHistory, UUID> {}