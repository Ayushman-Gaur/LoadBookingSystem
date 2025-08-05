package com.loadBooking.loadbooking.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex){
    log.error("Resource not found: {}", ex.getMessage());
    ErrorResponse error= new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            "Resource Not Found",
            ex.getMessage(),
            LocalDateTime.now()
    );
    return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(InvalidStatusTransitionException.class)
  public ResponseEntity<ErrorResponse> handleInvalidStatusTransition(InvalidStatusTransitionException ex){
    log.error("Invalid status transition: {}", ex.getMessage());
    ErrorResponse error= new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Invalid Status Transition",
            ex.getMessage(),
            LocalDateTime.now()
    );
    return new ResponseEntity<>(error,HttpStatus.BAD_REQUEST);
  }
  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponse>handleValidationErrors(ValidationException ex){
    log.error("Validation errors: {}", ex.getMessage());
    ErrorResponse error= new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Errors",
            ex.getMessage(),
            LocalDateTime.now()
    );
    return new ResponseEntity<>(error,HttpStatus.BAD_REQUEST);
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ValidationErrorResponse>handleValidationErrors(MethodArgumentNotValidException ex){
    log.error("Validation errors occurred");
    Map<String,String> errors= new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach((error)->{
      String fieldName= error.getField();
      String errorMessage= error.getDefaultMessage();
      errors.put(fieldName,errorMessage);
    });

    ValidationErrorResponse errorResponse= new ValidationErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            "Invalid Input parameters",
            errors,
            LocalDateTime.now()
    );
    return new ResponseEntity<>(errorResponse,HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler()
  public ResponseEntity<ErrorResponse> handleGeneral(Exception ex){
    log.error("General errors: {}", ex);
    ErrorResponse error= new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            ex.toString(),
            LocalDateTime.now()
    );
    return new ResponseEntity<>(error,HttpStatus.INTERNAL_SERVER_ERROR);
  }

  public record ErrorResponse(
    int status,
    String error,
    String message,
    LocalDateTime timestamp
  ){}

  public record ValidationErrorResponse(
          int status,
          String error,
          String message,
          Map<String,String> validationErrors,
          LocalDateTime timestamp
  ){}

}
