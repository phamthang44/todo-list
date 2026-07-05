package com.thang.todolist.service.impl;

import com.thang.todolist.common.TaskStatus;
import com.thang.todolist.dto.request.CreateTaskRequest;
import com.thang.todolist.dto.request.TaskSearchRequest;
import com.thang.todolist.dto.request.UpdateTaskMetaRequest;
import com.thang.todolist.dto.request.UpdateTaskStatus;
import com.thang.todolist.dto.response.TaskResponse;
import com.thang.todolist.entity.Task;
import com.thang.todolist.exception.AppException;
import com.thang.todolist.exception.code.CommonErrorCode;
import com.thang.todolist.repository.TaskRepository;
import com.thang.todolist.repository.specification.TaskSpecs;
import com.thang.todolist.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;


    @Override
    @Transactional
    public TaskResponse createNewTask(CreateTaskRequest request) {
        Task task = Task.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(TaskStatus.TODO)
                .build();

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse updateTaskMeta(UUID id, UpdateTaskMetaRequest request) {
        Task task = getTask(id);

        task.setName(request.getName());
        task.setDescription(request.getDescription());

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse updateTaskStatus(UUID id, UpdateTaskStatus request) {
        Task task = getTask(id);
        task.setStatus(request.getStatus());
        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(UUID id) {
        return toResponse(getTask(id));
    }

    @Override
    @Transactional
    public void deleteTask(UUID id) {
        taskRepository.delete(getTask(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskResponse> searchTask(TaskSearchRequest request) {
        Page<Task> tasks = taskRepository.findAll(
                TaskSpecs.keywordLike(request.getKeyword()).and(TaskSpecs.hasStatus(request.getStatus())),
                PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC, "createdAt")));
        return tasks.map(this::toResponse);
    }

    private Task getTask(UUID id) {
        return taskRepository.findById(id).orElseThrow(
                () -> new AppException(CommonErrorCode.RESOURCE_NOT_FOUND, id.toString())
        );
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .name(task.getName())
                .description(task.getDescription())
                .status(task.getStatus() != null ? task.getStatus().name() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
