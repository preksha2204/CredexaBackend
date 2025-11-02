package com.app.calculator.service;

import com.app.calculator.dto.ProductBasedCalculationRequest;
import com.app.calculator.dto.StandaloneCalculationRequest;
import com.app.calculator.dto.external.ProductDto;
import com.app.calculator.enums.ErrorCode;
import com.app.calculator.enums.TenureUnit;
import com.app.calculator.exception.CalculatorException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class CalculatorValidationService {
    
    private final ProductIntegrationService productIntegrationService;
    
    private static final BigDecimal DEFAULT_MIN_PRINCIPAL = new BigDecimal("1000");
    private static final BigDecimal DEFAULT_MAX_PRINCIPAL = new BigDecimal("10000000");
    private static final int DEFAULT_MIN_TENURE_MONTHS = 1;
    private static final int DEFAULT_MAX_TENURE_MONTHS = 120;
    private static final int MAX_CATEGORIES = 2;
    
    private static final Set<String> VALID_CLASSIFICATIONS = new HashSet<>(Arrays.asList(
        "SENIOR_CITIZEN",
        "EMPLOYEE",
        "SILVER",
        "GOLD",
        "PLATINUM",
        "PREMIUM"
    ));
    
    public void validateStandaloneRequest(StandaloneCalculationRequest request) {
        log.debug("Validating standalone calculation request");
        
        validatePrincipalAmount(request.getPrincipalAmount(), 
            DEFAULT_MIN_PRINCIPAL, DEFAULT_MAX_PRINCIPAL);
        
        validateTenure(request.getTenure(), request.getTenureUnit(), 
            DEFAULT_MIN_TENURE_MONTHS, DEFAULT_MAX_TENURE_MONTHS);
        
        validateInterestRate(request.getInterestRate());
        
        if (request.getTdsRate() != null) {
            validateTdsRate(request.getTdsRate());
        }
        
        if (request.getCustomerClassifications() != null && 
            !request.getCustomerClassifications().isEmpty()) {
            validateCustomerClassifications(request.getCustomerClassifications());
        }
    }
    
    public void validateProductBasedRequest(ProductBasedCalculationRequest request) {
        log.debug("Validating product-based calculation request for product ID: {}", 
                 request.getProductId());
        
        if (request.getProductId() == null || request.getProductId() <= 0) {
            throw new CalculatorException(ErrorCode.INVALID_REQUEST, 
                "Product ID is required and must be positive");
        }
        
        ProductDto product;
        try {
            product = productIntegrationService.getProduct(request.getProductId());
        } catch (Exception e) {
            log.error("Failed to fetch product for validation: {}", e.getMessage());
            throw new CalculatorException(ErrorCode.PRODUCT_NOT_FOUND, 
                "Unable to validate against product limits");
        }
        
        if (!"ACTIVE".equals(product.getStatus())) {
            throw new CalculatorException(ErrorCode.PRODUCT_INACTIVE, 
                String.format("Product '%s' is not currently active", product.getProductName()));
        }
        
        validatePrincipalAmount(request.getPrincipalAmount(), 
            product.getMinAmount(), product.getMaxAmount());
        
        validateTenure(request.getTenure(), request.getTenureUnit(), 
            product.getMinTermMonths(), product.getMaxTermMonths());
        
        if (request.getCustomerClassifications() != null && 
            !request.getCustomerClassifications().isEmpty()) {
            validateCustomerClassifications(request.getCustomerClassifications());
        }
    }
    
    private void validatePrincipalAmount(BigDecimal principal, 
                                         BigDecimal minAmount, 
                                         BigDecimal maxAmount) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CalculatorException(ErrorCode.INVALID_PRINCIPAL);
        }
        
        if (principal.compareTo(minAmount) < 0) {
            throw new CalculatorException(ErrorCode.PRINCIPAL_BELOW_MINIMUM, 
                String.format("Minimum principal amount is ₹%s", minAmount));
        }
        
        if (principal.compareTo(maxAmount) > 0) {
            throw new CalculatorException(ErrorCode.PRINCIPAL_ABOVE_MAXIMUM, 
                String.format("Maximum principal amount is ₹%s", maxAmount));
        }
    }
    
    private void validateTenure(Integer tenure, TenureUnit tenureUnit, 
                                int minTermMonths, int maxTermMonths) {
        if (tenure == null || tenure <= 0) {
            throw new CalculatorException(ErrorCode.INVALID_TENURE);
        }
        
        if (tenureUnit == null) {
            throw new CalculatorException(ErrorCode.INVALID_TENURE, 
                "Tenure unit is required");
        }
        
        int tenureInMonths = tenureUnit.toMonths(tenure);
        
        if (tenureInMonths < minTermMonths) {
            throw new CalculatorException(ErrorCode.TENURE_BELOW_MINIMUM, 
                String.format("Minimum tenure is %d months", minTermMonths));
        }
        
        if (tenureInMonths > maxTermMonths) {
            throw new CalculatorException(ErrorCode.TENURE_ABOVE_MAXIMUM, 
                String.format("Maximum tenure is %d months", maxTermMonths));
        }
    }
    
    private void validateInterestRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CalculatorException(ErrorCode.INVALID_INTEREST_RATE);
        }
        
        if (rate.compareTo(new BigDecimal("25")) > 0) {
            throw new CalculatorException(ErrorCode.RATE_EXCEEDS_MAXIMUM, 
                "Interest rate cannot exceed 25%");
        }
    }
    
    private void validateTdsRate(BigDecimal tdsRate) {
        if (tdsRate.compareTo(BigDecimal.ZERO) < 0 || 
            tdsRate.compareTo(new BigDecimal("100")) > 0) {
            throw new CalculatorException(ErrorCode.INVALID_TDS_RATE);
        }
    }
    
    private void validateCustomerClassifications(List<String> classifications) {
        if (classifications == null || classifications.isEmpty()) {
            return;
        }
        
        Set<String> uniqueClassifications = new HashSet<>(classifications);
        if (uniqueClassifications.size() != classifications.size()) {
            throw new CalculatorException(ErrorCode.DUPLICATE_CATEGORIES);
        }
        
        if (classifications.size() > MAX_CATEGORIES) {
            throw new CalculatorException(ErrorCode.TOO_MANY_CATEGORIES, 
                String.format("Maximum %d classifications allowed", MAX_CATEGORIES));
        }
        
        for (String classification : classifications) {
            if (!VALID_CLASSIFICATIONS.contains(classification.toUpperCase())) {
                throw new CalculatorException(ErrorCode.INVALID_CATEGORY, 
                    String.format("'%s' is not a valid classification. Valid values are: %s", 
                    classification, VALID_CLASSIFICATIONS));
            }
        }
    }
}