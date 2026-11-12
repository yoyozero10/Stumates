package com.aistudyloop.backend;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Map;
import org.springframework.core.MethodParameter;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiErrors extends RequestBodyAdviceAdapter {
    @Override
    public boolean supports(MethodParameter parameter, Type type, Class<? extends HttpMessageConverter<?>> converter) {
        return parameter.getContainingClass() == StudyController.class;
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage message, MethodParameter parameter, Type type,
            Class<? extends HttpMessageConverter<?>> converter) throws IOException {
        var bytes = message.getBody().readNBytes(7_500_001);
        if (bytes.length > 7_500_000) throw new ApiFailure(HttpStatus.PAYLOAD_TOO_LARGE, "Request too large");
        return new HttpInputMessage() {
            public InputStream getBody() { return new ByteArrayInputStream(bytes); }
            public HttpHeaders getHeaders() { return message.getHeaders(); }
        };
    }

    @ExceptionHandler(ApiFailure.class)
    ResponseEntity<Map<String, String>> api(ApiFailure error) { return response(error.status, error.getMessage()); }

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

class ApiFailure extends RuntimeException {
    final HttpStatus status;
    ApiFailure(HttpStatus status, String message) { super(message); this.status = status; }
}
