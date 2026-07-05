package com.thang.todolist.entity;

import com.thang.todolist.common.TaskStatus;
import jakarta.persistence.*;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "tasks")
public class Task extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private TaskStatus status;

}
