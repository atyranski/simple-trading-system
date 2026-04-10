package com.atyranski.trading.infrastructure.input.web.exception;

import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import com.atyranski.trading.domain.exception.ValidationException;
import com.atyranski.trading.infrastructure.input.web.model.constant.CustomHttpHeader;
import com.atyranski.trading.infrastructure.input.web.model.dto.ApiErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 4xx
    @ExceptionHandler({ValidationException.class})
    public ResponseEntity<ApiErrorDto<String>> handleValidationException(Exception exception, HttpServletRequest request) {
        log.debug("Validation exception occurred: {}", exception.getMessage());
        final HttpStatus status = HttpStatus.BAD_REQUEST;
        final ApiErrorDto<String> errorDto = ApiErrorDto.<String>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .content(exception.getMessage())
                .requestPath(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(errorDto);
    }

    @ExceptionHandler({AuthenticationException.class})
    public ResponseEntity<ApiErrorDto<String>> handleUnauthorizedException(Exception exception, HttpServletRequest request) {
        log.debug("Unauthorized access attempt: {}", exception.getMessage());
        final HttpStatus status = HttpStatus.UNAUTHORIZED;
        final ApiErrorDto<String> errorDto = ApiErrorDto.<String>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .content("Access Denied")
                .requestPath(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(errorDto);
    }

    @ExceptionHandler({ResourceNotFoundException.class})
    public ResponseEntity<ApiErrorDto<String>> handleNotFound(Exception exception, HttpServletRequest request) {
        log.debug("Resource not found: {}", exception.getMessage());
        final HttpStatus status = HttpStatus.NOT_FOUND;
        final ApiErrorDto<String> errorDto = ApiErrorDto.<String>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .content(exception.getMessage())
                .requestPath(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(errorDto);
    }

    @ExceptionHandler({ApiRateExceededException.class})
    public ResponseEntity<ApiErrorDto<String>> handleTooManyRequests(
            ApiRateExceededException exception,
            HttpServletRequest request
    ) {
        log.debug("API Rate Limit exceeded: {}", exception.getMessage());
        final HttpStatus status = HttpStatus.TOO_MANY_REQUESTS;
        final HttpHeaders headers = new HttpHeaders();
        headers.add(
                CustomHttpHeader.X_RATE_LIMIT_RETRY_AFTER_SECONDS.getValue(),
                String.valueOf(exception.getWaitSeconds())
        );
        final ApiErrorDto<String> errorDto = ApiErrorDto.<String>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .content(exception.getMessage())
                .requestPath(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).headers(headers).body(errorDto);
    }

    // 5xx
    @ExceptionHandler({Exception.class})
    public ResponseEntity<ApiErrorDto<String>> handleInternalServerError(Exception exception, HttpServletRequest request) {
        log.error("Unexpected internal error occurred.", exception);
        final HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        final ApiErrorDto<String> errorDto = ApiErrorDto.<String>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .content(exception.getMessage())
                .requestPath(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(errorDto);
    }
}
