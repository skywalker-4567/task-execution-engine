package com.taskengine.service;

import com.taskengine.entity.TaskDependency;
import com.taskengine.entity.TaskStatus;
import com.taskengine.repository.TaskDependencyRepository;
import com.taskengine.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class DAGService {

    private final TaskDependencyRepository taskDependencyRepository;
    private final TaskRepository taskRepository;

    public DAGService(TaskDependencyRepository taskDependencyRepository,
                      TaskRepository taskRepository) {
        this.taskDependencyRepository = taskDependencyRepository;
        this.taskRepository = taskRepository;
    }

    public boolean isTaskReady(UUID taskId) {
        List<TaskDependency> dependencies = taskDependencyRepository.findByTaskId(taskId);

        if (dependencies.isEmpty()) {
            return true;
        }

        return dependencies.stream()
                .map(dep -> taskRepository.findById(dep.getDependsOnTaskId()))
                .allMatch(opt -> opt.isPresent() && opt.get().getStatus() == TaskStatus.COMPLETED);
    }
}