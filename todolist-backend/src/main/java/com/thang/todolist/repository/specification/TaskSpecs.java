package com.thang.todolist.repository.specification;

import com.thang.todolist.common.TaskStatus;
import com.thang.todolist.entity.Task;
import org.springframework.data.jpa.domain.Specification;

public final class TaskSpecs {
    private TaskSpecs() {}

    public static Specification<Task> keywordLike(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };
    }

    public static Specification<Task> hasStatus(TaskStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }
}
