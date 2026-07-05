package com.thang.todolist.dto.request;

import com.thang.todolist.common.TaskStatus;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;

@Getter
public class UpdateTaskStatus {

    @NotNull(message = "Status parameter is required!")
    TaskStatus status;

}
