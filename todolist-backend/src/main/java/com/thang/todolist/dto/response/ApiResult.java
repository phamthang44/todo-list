package com.thang.todolist.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Standard response envelope. Either a success ({@link #data} + optional
 * {@link #pagination}) or an error ({@link #error}, built by the global
 * exception handler). Null fields are omitted from JSON.
 *
 * @param <T> type of the success payload
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {

    private T data;
    private String message;

    private PageMeta pagination;

    private ErrorDetail error;

    /** Offset pagination info attached to list responses. */
    @Getter
    @Builder
    public static class PageMeta {
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
    }

    /**
     * Error payload. {@link #code} is the stable contract the frontend localizes by;
     * {@link #message} is the English default for logs/fallback.
     */
    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetail {
        private String code;
        private String message;
        private String traceId;
        private Object details;
    }

    /** Plain success carrying a payload (or null for empty success). */
    public static <T> ApiResult<T> success(T data) {
        return ApiResult.<T>builder()
                .data(data)
                .build();
    }

    public static <T> ApiResult<T> success(T data, String message) {
        return ApiResult.<T>builder()
                .data(data)
                .message(message)
                .build();
    }

    /**
     * Paginated success from a Spring Data {@link Page}. If entities need mapping
     * to a DTO, map the page first: {@code ApiResult.page(taskPage.map(this::toResponse))}.
     */
    public static <T> ApiResult<List<T>> page(Page<T> page) {
        return ApiResult.<List<T>>builder()
                .data(page.getContent())
                .pagination(PageMeta.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .totalElements(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .build();
    }

    /** Error response; {@code details} is optional (e.g. a field→message validation map). */
    public static ApiResult<?> error(String code, String message, String traceId, Object details) {
        return ApiResult.builder()
                .error(ErrorDetail.builder()
                        .code(code)
                        .message(message)
                        .traceId(traceId)
                        .details(details)
                        .build())
                .build();
    }
}
