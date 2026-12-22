package com.org.software.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        Instant timestamp,
        String traceId,
        T data,
        PageMeta pagination,
        List<String> errors
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, Instant.now(), newTraceId(), data, null, null);
    }

    public static <T> ApiResponse<T> created(T data) {
        return ok(data);
    }

    public static <T> ApiResponse<List<T>> page(Page<?> page, List<T> data) {
        PageMeta meta = new PageMeta(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
        return new ApiResponse<>(true, Instant.now(), newTraceId(), data, meta, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, Instant.now(), newTraceId(), null, null, List.of(message));
    }

    public static <T> ApiResponse<T> error(List<String> errors) {
        return new ApiResponse<>(false, Instant.now(), newTraceId(), null, null, errors);
    }

    private static String newTraceId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
