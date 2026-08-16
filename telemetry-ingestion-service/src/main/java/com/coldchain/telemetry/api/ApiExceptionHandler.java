package com.coldchain.telemetry.api;

import com.coldchain.telemetry.error.KafkaPublishException;
import com.coldchain.telemetry.metrics.TelemetryMetrics;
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

    private final TelemetryMetrics metrics;

    public ApiExceptionHandler(TelemetryMetrics metrics) {
        this.metrics = metrics;
    }

    @ExceptionHandler(KafkaPublishException.class)
    ProblemDetail handleUnavailable(KafkaPublishException exception) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Telemetry temporarily unavailable", exception.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    ProblemDetail handleBadRequest(Exception exception) {
        metrics.rejected();
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Invalid telemetry reading", exception.getMessage());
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
