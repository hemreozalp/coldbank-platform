package com.coldchain.shipment.api;

import com.coldchain.shipment.error.ConflictException;
import com.coldchain.shipment.error.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found", exception.getMessage());
    }

    @ExceptionHandler({ConflictException.class, DataIntegrityViolationException.class})
    ProblemDetail handleConflict(Exception exception) {
        String detail = exception instanceof ConflictException
                ? exception.getMessage()
                : "The operation conflicts with an existing shipment";
        return problem(HttpStatus.CONFLICT, "Shipment conflict", detail);
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    ProblemDetail handleBadRequest(Exception exception) {
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
        if (exception instanceof MethodArgumentNotValidException validationException) {
            Map<String, String> errors = new LinkedHashMap<>();
            validationException.getBindingResult().getFieldErrors()
                    .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
            detail.setProperty("errors", errors);
        }
        return detail;
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://coldbank.local/problems/" + status.value()));
        return problem;
    }
}

