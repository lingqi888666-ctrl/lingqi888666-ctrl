package com.example.ecommerce.presentation.exception;

import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.presentation.dto.Responses.ApiError;
import com.example.ecommerce.presentation.dto.Responses.FieldError;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
  private final Clock clock;

  public GlobalExceptionHandler(Clock clock) {
    this.clock = clock;
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiError> business(BusinessException e, HttpServletRequest request) {
    int status =
        switch (e.code()) {
          case CUSTOMER_NOT_FOUND, PRODUCT_NOT_FOUND, BASKET_NOT_FOUND, ORDER_NOT_FOUND -> 404;
          case EMPTY_BASKET, BASKET_ALREADY_CHECKED_OUT -> 409;
          case INVALID_PROMOTION_CODE, INVALID_CARD_NUMBER, EXPIRED_CARD -> 422;
          default -> 400;
        };
    return error(status, e.code().name(), e.getMessage(), request, List.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> validation(
      MethodArgumentNotValidException e, HttpServletRequest request) {
    var fields =
        e.getBindingResult().getFieldErrors().stream()
            .map(f -> new FieldError(f.getField(), f.getDefaultMessage()))
            .toList();
    return error(400, "VALIDATION_ERROR", "Request validation failed.", request, fields);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> malformed(HttpServletRequest request) {
    return error(
        400, "MALFORMED_JSON", "JSON structure or field types are invalid.", request, List.of());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiError> mismatch(HttpServletRequest request) {
    return error(400, "VALIDATION_ERROR", "Resource ID must be a UUID.", request, List.of());
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ApiError> missing(HttpServletRequest request) {
    return error(404, "RESOURCE_NOT_FOUND", "Resource not found.", request, List.of());
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiError> method(HttpServletRequest request) {
    return error(405, "METHOD_NOT_ALLOWED", "HTTP method is not supported.", request, List.of());
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ApiError> media(HttpServletRequest request) {
    return error(415, "UNSUPPORTED_MEDIA_TYPE", "Use application/json.", request, List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> unexpected(Exception e, HttpServletRequest request) {
    // Exception messages can contain rejected payment values: log only the class name.
    LOG.error("event=UNEXPECTED_ERROR type={}", e.getClass().getSimpleName());
    return error(500, "INTERNAL_SERVER_ERROR", "An unexpected error occurred.", request, List.of());
  }

  private ResponseEntity<ApiError> error(
      int status,
      String code,
      String message,
      HttpServletRequest request,
      List<FieldError> fields) {
    LOG.warn("event=REQUEST_REJECTED errorCode={} status={}", code, status);
    return ResponseEntity.status(status)
        .body(
            new ApiError(
                clock.instant(),
                status,
                code,
                message,
                request.getRequestURI(),
                MDC.get("requestId"),
                fields));
  }
}
