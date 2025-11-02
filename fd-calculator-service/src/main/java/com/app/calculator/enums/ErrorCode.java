package com.app.calculator.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration of error codes for FD Calculator validation
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    
    // Principal Amount Errors
    INVALID_PRINCIPAL("ERR_001", "Invalid principal amount. Must be greater than zero."),
    PRINCIPAL_BELOW_MINIMUM("ERR_002", "Principal amount is below the minimum required."),
    PRINCIPAL_ABOVE_MAXIMUM("ERR_003", "Principal amount exceeds the maximum allowed."),
    
    // Tenure Errors
    INVALID_TENURE("ERR_004", "Invalid tenure. Must be greater than zero."),
    TENURE_BELOW_MINIMUM("ERR_005", "Tenure is below the minimum required."),
    TENURE_ABOVE_MAXIMUM("ERR_006", "Tenure exceeds the maximum allowed."),
    
    // Customer Classification Errors
    CATEGORY_REQUIRED("ERR_007", "At least one customer classification is required."),
    TOO_MANY_CATEGORIES("ERR_008", "Maximum of 2 customer classifications allowed."),
    INVALID_CATEGORY("ERR_009", "Invalid customer classification provided."),
    DUPLICATE_CATEGORIES("ERR_010", "Duplicate customer classifications are not allowed."),
    
    // Interest Rate Errors
    INVALID_INTEREST_RATE("ERR_011", "Invalid interest rate. Must be greater than zero."),
    RATE_EXCEEDS_MAXIMUM("ERR_012", "Interest rate exceeds the maximum allowed."),
    
    // Product Errors
    PRODUCT_NOT_FOUND("ERR_013", "Product not found with the given ID."),
    PRODUCT_INACTIVE("ERR_014", "Product is not active or available."),
    NO_APPLICABLE_RATE("ERR_015", "No applicable interest rate found for the given criteria."),
    
    // TDS Errors
    INVALID_TDS_RATE("ERR_016", "Invalid TDS rate. Must be between 0 and 100."),
    
    // General Errors
    INVALID_REQUEST("ERR_017", "Invalid request parameters."),
    CALCULATION_ERROR("ERR_018", "Error occurred during calculation."),
    SERVICE_UNAVAILABLE("ERR_019", "External service is currently unavailable.");
    
    private final String code;
    private final String message;
    
    /**
     * Get error code with custom message
     */
    public String getMessageWithDetails(String details) {
        return message + " " + details;
    }
}