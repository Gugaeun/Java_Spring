package com.moneyflow.global.exception;

import org.springframework.http.HttpStatus;

/**
 * 의도된 비즈니스 오류. HTTP 상태와 errorCode를 함께 전달하며,
 * GlobalExceptionHandler가 ApiResponse.fail 형식으로 변환한다.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public ApiException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    public static ApiException notFound(String errorCode, String message) {
        return new ApiException(HttpStatus.NOT_FOUND, errorCode, message);
    }
}
