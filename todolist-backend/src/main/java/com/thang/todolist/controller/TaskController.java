package com.thang.todolist.controller;

import com.thang.todolist.common.SystemConfig;
import com.thang.todolist.dto.request.CreateTaskRequest;
import com.thang.todolist.dto.request.TaskSearchRequest;
import com.thang.todolist.dto.request.UpdateTaskMetaRequest;
import com.thang.todolist.dto.request.UpdateTaskStatus;
import com.thang.todolist.dto.response.ApiResult;
import com.thang.todolist.dto.response.TaskResponse;
import com.thang.todolist.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping(SystemConfig.API_VERSION_URL + "/tasks")
@Slf4j
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<ApiResult<List<TaskResponse>>> getTasks(
            @Valid @ModelAttribute TaskSearchRequest request) {
        log.info("Search - keyword: {}, status: {}", request.getKeyword(), request.getStatus());
        return ResponseEntity.ok(ApiResult.page(taskService.searchTask(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResult<TaskResponse>> getTaskById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResult.success(taskService.getTaskById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResult<TaskResponse>> createTask(
            @Valid @RequestBody CreateTaskRequest createTaskRequest
    ) {

        var response = taskService.createNewTask(createTaskRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResult.success(response, "Task created successfully")
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResult<TaskResponse>> updateTaskMetadata(
            @Valid @RequestBody UpdateTaskMetaRequest updateTaskMetaRequest,
            @PathVariable UUID id
    ) {

        var response = taskService.updateTaskMeta(id, updateTaskMetaRequest);
        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResult.success(response, "Updated task meta data successfully")
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResult<TaskResponse>> updateTaskStatus(
            @Valid @RequestBody UpdateTaskStatus updateTaskStatus,
            @PathVariable UUID id
            ) {

        var response = taskService.updateTaskStatus(id, updateTaskStatus);
        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResult.success(response, "Updated task status successfully")
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResult<Void>> deleteTask(
            @PathVariable UUID id
    ) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResult.success(null, "Task deleted successfully"));
    }

}
