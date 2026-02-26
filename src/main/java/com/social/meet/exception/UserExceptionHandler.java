package com.social.meet.exception;

import com.social.meet.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@ControllerAdvice
@Slf4j
public class UserExceptionHandler {

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleUserExists(
      UserExistsException exception, HttpServletRequest request) {

    log.error("User conflict [{}]: {}", request.getRequestURI(), exception.getMessage());
    return ResponseEntity.status(CONFLICT)
        .body(buildErrorResponse(CONFLICT, exception, request));
  }

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleFraudUser(
      FraudUserException exception, HttpServletRequest request) {

    log.error("Fraud user blocked [{}]: {}", request.getRequestURI(), exception.getMessage());
    return ResponseEntity.status(FORBIDDEN)
        .body(buildErrorResponse(FORBIDDEN, exception, request));
  }

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleInvalidUserData(
      InvalidUserDataException exception, HttpServletRequest request) {

    log.error("Invalid user data [{}]: {}", request.getRequestURI(), exception.getMessage());
    return ResponseEntity.status(BAD_REQUEST)
        .body(buildErrorResponse(BAD_REQUEST, exception, request));
  }

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleValidationErrors(
      MethodArgumentNotValidException exception, HttpServletRequest request) {

    String message = exception.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining(", "));

    log.error("Validation failed [{}]: {}", request.getRequestURI(), message);
    return ResponseEntity.status(BAD_REQUEST)
        .body(buildErrorResponse(BAD_REQUEST, message, request));
  }

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleUserNotFound(
      UserNotFoundException exception, HttpServletRequest request) {

    log.error("User not found [{}]: {}", request.getRequestURI(), exception.getMessage());
    return ResponseEntity.status(NOT_FOUND)
        .body(buildErrorResponse(NOT_FOUND, exception, request));
  }

  @ExceptionHandler
  public ResponseEntity<ErrorResponse> handleGenericError(
      Exception exception, HttpServletRequest request) {

    log.error("Unexpected error [{}]: {}", request.getRequestURI(), exception.getMessage(), exception);
    return ResponseEntity.status(INTERNAL_SERVER_ERROR)
        .body(buildErrorResponse(INTERNAL_SERVER_ERROR, "An unexpected error occurred", request));
  }

  private ErrorResponse buildErrorResponse(
      HttpStatus httpStatus, Exception exception, HttpServletRequest request) {
    return ErrorResponse.builder()
        .status(httpStatus.value())
        .error(httpStatus.getReasonPhrase())
        .message(exception.getMessage())
        .path(request.getRequestURI())
        .build();
  }

  private ErrorResponse buildErrorResponse(
      HttpStatus httpStatus, String message, HttpServletRequest request) {
    return ErrorResponse.builder()
        .status(httpStatus.value())
        .error(httpStatus.getReasonPhrase())
        .message(message)
        .path(request.getRequestURI())
        .build();
  }
}
