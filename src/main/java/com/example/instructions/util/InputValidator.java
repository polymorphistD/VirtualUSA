package com.example.instructions.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class InputValidator {
    
    // Patterns for validation
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[0-9]{6,20}$");
    private static final Pattern SECURITY_ID_PATTERN = Pattern.compile("^[A-Z0-9-]{2,20}$");
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^[A-Z]{3}$"); // ISO 4217 format (e.g., USD, EUR)
    
    /**
     * Validates account number format
     * @param accountNumber The account number to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return false;
        }
        return ACCOUNT_NUMBER_PATTERN.matcher(accountNumber.trim()).matches();
    }
    
    /**
     * Validates security ID format
     * @param securityId The security ID to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidSecurityId(String securityId) {
        if (securityId == null || securityId.trim().isEmpty()) {
            return false;
        }
        String normalized = securityId.trim().toUpperCase();
        return SECURITY_ID_PATTERN.matcher(normalized).matches();
    }
    
    /**
     * Validates currency code (ISO 4217 format)
     * @param currency The currency code to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidCurrency(String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return false;
        }
        return CURRENCY_PATTERN.matcher(currency.trim().toUpperCase()).matches();
    }
    
    /**
     * Validates trade type
     * @param tradeType The trade type to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidTradeType(String tradeType) {
        if (tradeType == null || tradeType.trim().isEmpty()) {
            return false;
        }
        String normalized = tradeType.trim();
        return normalized.equalsIgnoreCase("BUY") || 
               normalized.equalsIgnoreCase("SELL") ||
               normalized.equalsIgnoreCase("B") ||
               normalized.equalsIgnoreCase("S") ||
               normalized.equalsIgnoreCase("Buy") ||
               normalized.equalsIgnoreCase("Sell");
    }
    
    /**
     * Validates quantity (must be positive)
     * @param quantity The quantity to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidQuantity(java.math.BigDecimal quantity) {
        if (quantity == null) {
            return false;
        }
        return quantity.compareTo(java.math.BigDecimal.ZERO) > 0;
    }
    
    /**
     * Validates price (must be positive)
     * @param price The price to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidPrice(java.math.BigDecimal price) {
        if (price == null) {
            return false;
        }
        return price.compareTo(java.math.BigDecimal.ZERO) > 0;
    }
    
    /**
     * Sanitizes string input to prevent injection attacks
     * Removes potentially dangerous characters
     * @param input The input string to sanitize
     * @return Sanitized string
     */
    public String sanitizeString(String input) {
        if (input == null) {
            return null;
        }
        // Remove control characters and trim
        String sanitized = input.trim()
                .replaceAll("[\u0000-\u001F\u007F-\u009F]", "") // Remove control characters
                .replaceAll("[<>\"'&]", ""); // Remove potentially dangerous characters
        
        return sanitized;
    }
    
    /**
     * Validates file name to prevent path traversal attacks
     * @param fileName The file name to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }
        // Prevent path traversal
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return false;
        }
        // Check file extension
        return fileName.endsWith(".csv") || fileName.endsWith(".json");
    }
}

