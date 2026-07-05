package com.thang.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateTaskMetaRequest {

    @NotBlank(message = "Require name parameter")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;

    @NotBlank(message = "Require description parameter")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;
}
