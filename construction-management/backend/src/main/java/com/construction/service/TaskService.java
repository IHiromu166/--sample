package com.construction.service;

import com.construction.dto.TaskRequest;
import com.construction.entity.Task;
import com.construction.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;

    public List<Task> getTasksByProjectId(Long projectId) {
        return taskMapper.findByProjectId(projectId);
    }

    public List<Task> getRootTasksByProjectId(Long projectId) {
        return taskMapper.findRootTasksByProjectId(projectId);
    }

    public Task getTaskById(Long id) {
        return taskMapper.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
    }

    @Transactional
    public Task createTask(TaskRequest request) {
        Task task = Task.builder()
                .projectId(request.getProjectId())
                .parentTaskId(request.getParentTaskId())
                .taskName(request.getTaskName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .progressRate(request.getProgressRate())
                .assignedTo(request.getAssignedTo())
                .contractor(request.getContractor())
                .isMilestone(request.getIsMilestone())
                .displayOrder(request.getDisplayOrder())
                .build();

        taskMapper.insert(task);
        return task;
    }

    @Transactional
    public Task updateTask(Long id, TaskRequest request) {
        Task existingTask = getTaskById(id);

        existingTask.setTaskName(request.getTaskName());
        existingTask.setDescription(request.getDescription());
        existingTask.setStartDate(request.getStartDate());
        existingTask.setEndDate(request.getEndDate());
        existingTask.setProgressRate(request.getProgressRate());
        existingTask.setAssignedTo(request.getAssignedTo());
        existingTask.setContractor(request.getContractor());
        existingTask.setIsMilestone(request.getIsMilestone());
        existingTask.setDisplayOrder(request.getDisplayOrder());

        taskMapper.update(existingTask);
        return existingTask;
    }

    @Transactional
    public void updateTaskProgress(Long id, Integer progressRate) {
        getTaskById(id);
        taskMapper.updateProgress(id, progressRate);
    }

    @Transactional
    public void deleteTask(Long id) {
        getTaskById(id);
        taskMapper.delete(id);
    }
}
