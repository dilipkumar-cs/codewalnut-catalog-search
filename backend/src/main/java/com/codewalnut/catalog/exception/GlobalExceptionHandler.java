package com.codewalnut.catalog.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Global exception handling for every controller. All errors use the RFC 9457
 * {@code application/problem+json} format:
 *
 * <pre>{@code
 * {
 *   "type": "about:blank", "title": "Invalid request parameters", "status": 400,
 *   "detail": "One or more request parameters are invalid.", "instance": "/api/products/search",
 *   "timestamp": "2026-12-19T10:15:30Z",
 *   "errors": [ { "field": "size", "message": "must be between 1 and 100" } ]
 * }
 * }</pre>
 *
 * <p>Extending {@link ResponseEntityExceptionHandler} gives correct status codes for Spring
 * MVC's own exceptions (405, 406, 415 and so on). The overrides below add field-level details
 * for validation errors. Anything unexpected is logged on the server and returned as a generic
 * 500, so internal details never reach the client.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final String VALIDATION_TITLE = "Invalid request parameters";
    static final String VALIDATION_DETAIL = "One or more request parameters are invalid.";

    /** Bean Validation failures and type conversion failures on {@code @ModelAttribute} DTOs. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ApiFieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::toApiFieldError)
                .sorted(Comparator.comparing(ApiFieldError::field))
                .toList();
        return handleExceptionInternal(ex, validationProblem(errors), headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Type conversion failures on {@code @RequestParam} or {@code @PathVariable} arguments. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String field = ex instanceof MethodArgumentTypeMismatchException m ? m.getName() : ex.getPropertyName();
        ApiFieldError error = new ApiFieldError(String.valueOf(field), typeMismatchMessage(ex.getRequiredType()));
        return handleExceptionInternal(ex, validationProblem(List.of(error)), headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Last resort: log the full error, return a generic message. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        problem.setTitle("Internal server error");
        enrich(problem, request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    /**
     * Adds {@code instance} (request path) and {@code timestamp} to every problem response,
     * including the ones Spring MVC builds itself (405, 415, ...).
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, statusCode, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem
                && request instanceof ServletWebRequest servletRequest) {
            enrich(problem, servletRequest.getRequest().getRequestURI());
        }
        return response;
    }

    private static void enrich(ProblemDetail problem, String path) {
        if (problem.getInstance() == null) {
            problem.setInstance(URI.create(path));
        }
        if (problem.getProperties() == null || !problem.getProperties().containsKey("timestamp")) {
            problem.setProperty("timestamp", Instant.now());
        }
    }

    private static ProblemDetail validationProblem(List<ApiFieldError> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, VALIDATION_DETAIL);
        problem.setTitle(VALIDATION_TITLE);
        problem.setProperty("errors", errors);
        return problem;
    }

    private static ApiFieldError toApiFieldError(FieldError error) {
        // A binding (conversion) failure, such as size=abc: replace Spring's long internal message.
        String message = error.isBindingFailure()
                ? "must be a valid integer"
                : String.valueOf(error.getDefaultMessage());
        return new ApiFieldError(error.getField(), message);
    }

    private static String typeMismatchMessage(@Nullable Class<?> requiredType) {
        if (requiredType == null) {
            return "has an invalid value";
        }
        boolean integral = requiredType == int.class || requiredType == Integer.class
                || requiredType == long.class || requiredType == Long.class;
        return integral ? "must be a valid integer" : "must be a valid " + requiredType.getSimpleName();
    }
}
