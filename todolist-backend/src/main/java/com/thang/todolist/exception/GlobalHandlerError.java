package com.thang.todolist.exception;

import com.thang.todolist.dto.response.ApiResult;
import com.thang.todolist.exception.code.CommonErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
@Slf4j
public class GlobalHandlerError {

    /** Business rule violations thrown by services. */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResult<?>> handleAppException(AppException e) {
        return respond(e.getHttpStatus(), e.getErrorCodeStr(), e.getMessage(), null);
    }

    /** Bean Validation failures (@Valid) — returns a field → message map. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResult<?>> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> fields.putIfAbsent(f.getField(), f.isBindingFailure()
                        ? "Invalid value '" + f.getRejectedValue() + "'"
                        : f.getDefaultMessage()));
        return badRequest(fields);
    }

    /** Malformed JSON body — invalid enum values land here, before validation runs. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResult<?>> handleUnreadableBody(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof InvalidFormatException ife) {
            return badRequest(Map.of(fieldName(ife), invalidValueMessage(ife.getValue(), ife.getTargetType())));
        }
        return badRequest(null);
    }

    /** Bad query/path parameter type — e.g. ?status=XYZ or a malformed UUID. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResult<?>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return badRequest(Map.of(e.getName(), invalidValueMessage(e.getValue(), e.getRequiredType())));
    }

    /** Unknown URL — without this, a typo in the path would surface as a 500. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResult<?>> handleNoResource(NoResourceFoundException e) {
        var code = CommonErrorCode.RESOURCE_NOT_FOUND;
        return respond(code.getHttpStatus(), code.getCode(), code.format(e.getResourcePath()), null);
    }

    /** Wrong HTTP method on an existing URL, e.g. POST to /tasks/{id}. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResult<?>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        var code = CommonErrorCode.METHOD_NOT_ALLOWED;
        return respond(code.getHttpStatus(), code.getCode(), code.getMessage(), null);
    }

    /** Anything unexpected — log the stack trace, never expose internals to the client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<?>> handleUnexpected(Exception e) {
        String traceId = UUID.randomUUID().toString();
        log.error("Unexpected error [{}]", traceId, e);
        var code = CommonErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(code.getHttpStatus())
                .body(ApiResult.error(code.getCode(), code.getMessage(), traceId, null));
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private ResponseEntity<ApiResult<?>> badRequest(Object details) {
        var code = CommonErrorCode.INVALID_REQUEST;
        return respond(code.getHttpStatus(), code.getCode(), code.getMessage(), details);
    }

    private ResponseEntity<ApiResult<?>> respond(HttpStatus status, String code, String message, Object details) {
        String traceId = UUID.randomUUID().toString();
        log.warn("[{}] {} - {} {}", traceId, code, message, details != null ? details : "");
        return ResponseEntity.status(status)
                .body(ApiResult.error(code, message, traceId, details));
    }

    private static String invalidValueMessage(Object value, Class<?> type) {
        String expected = type == null ? "a valid value"
                : type.isEnum() ? "one of " + Arrays.toString(type.getEnumConstants())
                : "a valid " + type.getSimpleName();
        return "Invalid value '" + value + "'. Expected " + expected;
    }

    private static String fieldName(InvalidFormatException ife) {
        return ife.getPath().isEmpty() ? "value"
                : ife.getPath().get(ife.getPath().size() - 1).getPropertyName();
    }
}
