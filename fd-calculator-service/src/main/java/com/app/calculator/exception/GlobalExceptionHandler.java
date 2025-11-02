package com.app.calculator.exception;

import com.app.calculator.enums.ErrorCode;
import com.app.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.stream.Collectors;

/**
 * Global exception handler for FD Calculator API
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle CalculatorException (business logic errors)
     */
    @ExceptionHandler(CalculatorException.class)
    public ResponseEntity<ApiResponse<String>> handleCalculatorException(CalculatorException ex) {
        log.error("Calculator exception: {} - {}", ex.getErrorCode().getCode(), ex.getMessage());
        
        String errorMessage = String.format("[%s] %s", 
            ex.getErrorCode().getCode(), 
            ex.getMessage());
        
        HttpStatus status = determineHttpStatus(ex.getErrorCode());
     
        return ResponseEntity
            .status(status.value())  // Use .value() to get int status code
            .body(ApiResponse.error(errorMessage, ex.getDetails()));
    }
    
    /**
     * Handle validation errors from @Valid annotation
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<String>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        log.error("Validation error: {}", ex.getMessage());
        
        // Collect all validation errors into a single string
        String validationErrors = ex.getBindingResult().getAllErrors().stream()
            .map(error -> {
                String fieldName = ((FieldError) error).getField();
                String message = error.getDefaultMessage();
                return fieldName + ": " + message;
            })
            .collect(Collectors.joining("; "));
        
        return ResponseEntity.badRequest().body(
            ApiResponse.error("Validation failed", validationErrors)
        );
    }
    
    /**
     * Handle HTTP client errors (e.g., 404 from external services)
     */
    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ApiResponse<String>> handleHttpClientError(HttpClientErrorException ex) {
        log.error("HTTP client error: {} - {}", ex.getStatusCode(), ex.getMessage());
        
        String errorCode;
        String message;
        
        if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
            errorCode = ErrorCode.PRODUCT_NOT_FOUND.getCode();
            message = "The requested product or resource was not found";
        } else {
            errorCode = ErrorCode.SERVICE_UNAVAILABLE.getCode();
            message = "External service error";
        }
        
        String fullMessage = String.format("[%s] %s", errorCode, message);
        
        return ResponseEntity
            .status(ex.getStatusCode().value())
            .body(ApiResponse.error(fullMessage, ex.getMessage()));
    }
    
    /**
     * Handle resource access errors (e.g., service down)
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ApiResponse<String>> handleResourceAccessException(
            ResourceAccessException ex) {
        
        log.error("Resource access error: {}", ex.getMessage());
        
        String errorMessage = String.format("[%s] %s", 
            ErrorCode.SERVICE_UNAVAILABLE.getCode(),
            ErrorCode.SERVICE_UNAVAILABLE.getMessage());
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            ApiResponse.error(errorMessage, "Unable to connect to external service. Please try again later.")
        );
    }
    
    /**
     * Handle generic runtime exceptions
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception: {}", ex.getMessage(), ex);
        
        String errorMessage = String.format("[%s] %s", 
            ErrorCode.CALCULATION_ERROR.getCode(),
            ErrorCode.CALCULATION_ERROR.getMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ApiResponse.error(errorMessage, ex.getMessage())
        );
    }
    
    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception ex) {
        log.error("Unexpected exception: {}", ex.getMessage(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ApiResponse.error("[ERR_999] An unexpected error occurred", ex.getMessage())
        );
    }
    
    /**
     * Determine HTTP status based on error code
     */
    private HttpStatus determineHttpStatus(ErrorCode errorCode) {
        return switch (errorCode) {
            case INVALID_PRINCIPAL, INVALID_TENURE, INVALID_CATEGORY, 
                 TOO_MANY_CATEGORIES, CATEGORY_REQUIRED, INVALID_INTEREST_RATE,
                 INVALID_TDS_RATE, INVALID_REQUEST, DUPLICATE_CATEGORIES,
                 PRINCIPAL_BELOW_MINIMUM, PRINCIPAL_ABOVE_MAXIMUM,
                 TENURE_BELOW_MINIMUM, TENURE_ABOVE_MAXIMUM,
                 RATE_EXCEEDS_MAXIMUM -> HttpStatus.BAD_REQUEST;
            
            case PRODUCT_NOT_FOUND, NO_APPLICABLE_RATE -> HttpStatus.NOT_FOUND;
            
            case PRODUCT_INACTIVE -> HttpStatus.FORBIDDEN;
            
            case SERVICE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}