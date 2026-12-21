package com.corazonmio.cantame.infrastructure.http;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.corazonmio.cantame.shared.exception.AppException;
import com.corazonmio.cantame.shared.response.ApiError;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("HTTP {} at {}", statusCode.value(), path(request), ex);
        }
        return build(statusCode.value(), ex.getMessage(), request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        List<String> messages = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage())
                .toList();
        return build(400, messages, request);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Object> handleApp(AppException ex, WebRequest request) {
        if (ex.getStatus().is5xxServerError()) {
            log.error("Domain exception at {}", path(request), ex);
        }
        return build(ex.getStatus().value(), ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnknown(Exception ex, WebRequest request) {
        log.error("Unhandled exception at {}", path(request), ex);
        return build(500, "Internal server error", request);
    }

    private ResponseEntity<Object> build(int status, Object message, WebRequest request) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status, message, path(request)));
    }

    private String path(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
