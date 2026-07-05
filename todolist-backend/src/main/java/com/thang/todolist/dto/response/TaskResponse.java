package com.thang.todolist.dto.response;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponse {

    private UUID id;
    private String name;
    private String description;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;

}
