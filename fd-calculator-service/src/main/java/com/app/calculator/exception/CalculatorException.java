package com.app.calculator.exception;

import com.app.calculator.enums.ErrorCode;
import lombok.Getter;

/**
 * Custom exception for FD Calculator validation and business logic errors
 */
@Getter
public class CalculatorException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final String details;
    
    public CalculatorException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.details = null;
    }
    
    public CalculatorException(ErrorCode errorCode, String details) {
        super(errorCode.getMessageWithDetails(details));
        this.errorCode = errorCode;
        this.details = details;
    }
    
    public CalculatorException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.details = null;
    }
    
    public CalculatorException(ErrorCode errorCode, String details, Throwable cause) {
        super(errorCode.getMessageWithDetails(details), cause);
        this.errorCode = errorCode;
        this.details = details;
    }
    
    public String getErrorCodeValue() {
        return errorCode.getCode();
    }
}