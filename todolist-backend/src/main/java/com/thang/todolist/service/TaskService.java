package com.thang.todolist.service;

import com.thang.todolist.dto.request.CreateTaskRequest;
import com.thang.todolist.dto.request.TaskSearchRequest;
import com.thang.todolist.dto.request.UpdateTaskMetaRequest;
import com.thang.todolist.dto.request.UpdateTaskStatus;
import com.thang.todolist.dto.response.TaskResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface TaskService {

    TaskResponse createNewTask(CreateTaskRequest request);
    TaskResponse updateTaskMeta(UUID id, UpdateTaskMetaRequest request);
    TaskResponse updateTaskStatus(UUID id, UpdateTaskStatus request);
    TaskResponse getTaskById(UUID id);
    void deleteTask(UUID id);
    Page<TaskResponse> searchTask(TaskSearchRequest request);
}
