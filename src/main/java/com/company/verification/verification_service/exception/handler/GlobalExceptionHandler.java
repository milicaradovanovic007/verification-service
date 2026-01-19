package com.company.verification.verification_service.exception.handler;

import com.company.verification.verification_service.common.response.ErrorResponse;
import com.company.verification.verification_service.common.response.ValidationErrorResponse;
import com.company.verification.verification_service.common.response.ViolationResponse;
import com.company.verification.verification_service.exception.NotFoundException;
import com.company.verification.verification_service.exception.ThirdPartyUnavailableException;
import com.company.verification.verification_service.exception.ValidationException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
    public static final String INVALID_REQUEST_BODY_FORMAT_MESSAGE =
            "The request body is not in the correct format or contains invalid data.";

    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ResponseEntity<Object> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        log.warn(ex.getMessage(), ex);

        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.BAD_REQUEST.name(),
                        HttpStatus.BAD_REQUEST.value(),
                        INVALID_REQUEST_BODY_FORMAT_MESSAGE);
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {
        log.warn("Validation failed", ex);

        List<ViolationResponse> violations =
                ex.getBindingResult().getFieldErrors().stream()
                        .map(fe -> new ViolationResponse(fe.getField(), fe.getDefaultMessage()))
                        .toList();

        ValidationErrorResponse body =
                new ValidationErrorResponse(
                        HttpStatus.BAD_REQUEST.name(), HttpStatus.BAD_REQUEST.value(), violations);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException exception) {
        log.warn(exception.getMessage(), exception);
        ErrorResponse errorResponse =
                new ErrorResponse(
                        HttpStatus.BAD_REQUEST.name(), HttpStatus.BAD_REQUEST.value(), exception.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllUnhandledExceptions(Exception ex) {
        log.error("Unhandled exception caught", ex);

        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.name(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "An unexpected error occurred.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex) {
        log.warn("HTTP method not allowed exception caught", ex);
        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.METHOD_NOT_ALLOWED.name(),
                        HttpStatus.METHOD_NOT_ALLOWED.value(),
                        ex.getMessage());

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .header("Allow", String.join(", ", Objects.requireNonNull(ex.getSupportedMethods())))
                .body(apiError);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ValidationErrorResponse> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex) {

        log.warn("Parameter validation failed", ex);

        List<ViolationResponse> violations = new ArrayList<>();

        ex.getParameterValidationResults()
                .forEach(
                        parameterValidationResult -> {
                            if (parameterValidationResult instanceof ParameterErrors parameterErrors) {
                                parameterErrors
                                        .getFieldErrors()
                                        .forEach(
                                                error -> {
                                                    var field = error.getField();
                                                    var message = error.getDefaultMessage();
                                                    violations.add(new ViolationResponse(field, message));
                                                });
                            }
                        });

        var body =
                new ValidationErrorResponse(
                        HttpStatus.BAD_REQUEST.name(), HttpStatus.BAD_REQUEST.value(), violations);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler({ConstraintViolationException.class, MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ValidationErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex) {
        log.warn("Constraint violation exception caught", ex);

        var violations =
                ex.getConstraintViolations().stream()
                        .map(
                                cv -> {
                                    var fullPath = normalizeField(cv.getPropertyPath().toString());
                                    return new ViolationResponse(fullPath, cv.getMessage());
                                })
                        .toList();

        var body =
                new ValidationErrorResponse(
                        HttpStatus.BAD_REQUEST.name(), HttpStatus.BAD_REQUEST.value(), violations);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler({NotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundException(Exception ex) {
        log.warn("Not found exception caught", ex);

        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.NOT_FOUND.name(), HttpStatus.NOT_FOUND.value(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex) {
        log.warn("Validation exception caught", ex);

        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.BAD_REQUEST.name(), HttpStatus.BAD_REQUEST.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex) {
        log.error("State persistence failed", ex);
        ErrorResponse apiError =
                new ErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.name(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
    }

    @ExceptionHandler(ThirdPartyUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleThirdPartyUnavailable(
            ThirdPartyUnavailableException ex) {

        log.warn("Third-party provider {} unavailable", ex.getSource(), ex);

        var message = "Provider " + ex.getSource() + " is currently unavailable. Please try again later.";
        var body = new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.name(),
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                message
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(body);
    }

    private String normalizeField(String path) {
        int lastDot = path.lastIndexOf('.');
        return lastDot >= 0 ? path.substring(lastDot + 1) : path;
    }
}
