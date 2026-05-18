package com.electroshop.util;

import com.electroshop.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;

public final class ResponseUtil {
    private ResponseUtil() {
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.success(message, data));
    }
}
