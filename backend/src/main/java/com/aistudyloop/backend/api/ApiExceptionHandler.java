package com.aistudyloop.backend.api;

import com.aistudyloop.backend.application.AiException;
import com.aistudyloop.backend.domain.InvalidStudyRequestException;
import com.aistudyloop.backend.domain.InvalidStudyResponseException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Maps every failure to {@code {"error": "..."}}: 400 bad input, 413 too large, 502 AI failure or
 * invalid AI answer, 503 AI key missing. Messages never include upstream content.
 */
@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(InvalidStudyRequestException.class)
    ResponseEntity<Map<String, String>> badRequest(InvalidStudyRequestException error) { return response(HttpStatus.BAD_REQUEST, error.getMessage()); }

    @ExceptionHandler(RequestSizeLimit.PayloadTooLargeException.class)
    ResponseEntity<Map<String, String>> tooLarge(RequestSizeLimit.PayloadTooLargeException error) { return response(HttpStatus.PAYLOAD_TOO_LARGE, error.getMessage()); }

    @ExceptionHandler(InvalidStudyResponseException.class)
    ResponseEntity<Map<String, String>> invalidAiAnswer(InvalidStudyResponseException error) { return response(HttpStatus.BAD_GATEWAY, error.getMessage()); }

    @ExceptionHandler(AiException.class)
    ResponseEntity<Map<String, String>> ai(AiException error) {
        return response(error.isConfigured() ? HttpStatus.BAD_GATEWAY : HttpStatus.SERVICE_UNAVAILABLE, error.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> invalidJson() { return response(HttpStatus.BAD_REQUEST, "Invalid JSON"); }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<Map<String, String>> method() { return response(HttpStatus.METHOD_NOT_ALLOWED, "Use POST"); }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Map<String, String>> mediaType() { return response(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Use application/json"); }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<Map<String, String>> notFound() { return response(HttpStatus.NOT_FOUND, "Not found"); }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, String>> unexpected() { return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"); }

    private static ResponseEntity<Map<String, String>> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
