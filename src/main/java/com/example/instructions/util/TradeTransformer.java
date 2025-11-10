package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.InputTrade;
import com.example.instructions.model.PlatformTrade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class TradeTransformer {
    
    private static final Logger logger = LoggerFactory.getLogger(TradeTransformer.class);
    
    // Trade type normalization map
    private static final Map<String, String> TRADE_TYPE_MAP = new HashMap<>();
    
    static {
        TRADE_TYPE_MAP.put("BUY", "B");
        TRADE_TYPE_MAP.put("SELL", "S");
        TRADE_TYPE_MAP.put("Buy", "B");
        TRADE_TYPE_MAP.put("Sell", "S");
        TRADE_TYPE_MAP.put("buy", "B");
        TRADE_TYPE_MAP.put("sell", "S");
        TRADE_TYPE_MAP.put("B", "B");
        TRADE_TYPE_MAP.put("S", "S");
    }
    
    /**
     * Transforms InputTrade to CanonicalTrade
     * Applies transformations:
     * - account_number: Mask all but last 4 digits
     * - security_id: Convert to uppercase and validate format
     * - trade_type: Normalize to standard codes (Buy → B)
     */
    public CanonicalTrade toCanonical(InputTrade inputTrade) {
        if (inputTrade == null) {
            throw new IllegalArgumentException("InputTrade cannot be null");
        }
        
        CanonicalTrade canonical = new CanonicalTrade();
        
        // Mask account number (show only last 4 digits)
        canonical.setAccountNumber(maskAccountNumber(inputTrade.getAccountNumber()));
        
        // Convert security ID to uppercase and validate
        canonical.setSecurityId(normalizeSecurityId(inputTrade.getSecurityId()));
        
        // Normalize trade type
        canonical.setTradeType(normalizeTradeType(inputTrade.getTradeType()));
        
        // Copy other fields as-is
        canonical.setQuantity(inputTrade.getQuantity());
        canonical.setPrice(inputTrade.getPrice());
        canonical.setTradeDate(inputTrade.getTradeDate());
        canonical.setCurrency(inputTrade.getCurrency());
        
        logger.debug("Transformed InputTrade to CanonicalTrade: {}", canonical);
        
        return canonical;
    }
    
    /**
     * Transforms CanonicalTrade to PlatformTrade (platform-specific JSON)
     */
    public PlatformTrade toPlatform(CanonicalTrade canonicalTrade) {
        if (canonicalTrade == null) {
            throw new IllegalArgumentException("CanonicalTrade cannot be null");
        }
        
        PlatformTrade platform = new PlatformTrade();
        
        // Copy all fields from canonical
        platform.setAccountNumber(canonicalTrade.getAccountNumber());
        platform.setSecurityId(canonicalTrade.getSecurityId());
        platform.setTradeType(canonicalTrade.getTradeType());
        platform.setQuantity(canonicalTrade.getQuantity());
        platform.setPrice(canonicalTrade.getPrice());
        platform.setTradeDate(canonicalTrade.getTradeDate());
        platform.setCurrency(canonicalTrade.getCurrency());
        
        // Calculate total amount (quantity * price)
        if (canonicalTrade.getQuantity() != null && canonicalTrade.getPrice() != null) {
            BigDecimal totalAmount = canonicalTrade.getQuantity().multiply(canonicalTrade.getPrice());
            platform.setTotalAmount(totalAmount);
        }
        
        logger.debug("Transformed CanonicalTrade to PlatformTrade: {}", platform);
        
        return platform;
    }
    
    /**
     * Masks account number to show only last 4 digits
     * Example: "123456789012" → "******9012"
     */
    private String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            return accountNumber;
        }
        
        if (accountNumber.length() <= 4) {
            // If too short, return as-is
            return accountNumber;
        }
        
        int length = accountNumber.length();
        String lastFour = accountNumber.substring(length - 4);
        return "****" + lastFour; // Show last 4 digits
    }
    
    /**
     * Normalizes security ID to uppercase and validates format
     * Security ID should be alphanumeric and typically 6-12 characters
     */
    private String normalizeSecurityId(String securityId) {
        if (securityId == null || securityId.isEmpty()) {
            throw new IllegalArgumentException("Security ID cannot be null or empty");
        }
        
        String normalized = securityId.trim().toUpperCase();
        
        // Basic validation: alphanumeric and hyphens allowed
        if (!normalized.matches("^[A-Z0-9-]+$")) {
            throw new IllegalArgumentException("Invalid security ID format: " + securityId);
        }
        
        // Additional validation: length check
        if (normalized.length() < 2 || normalized.length() > 20) {
            throw new IllegalArgumentException("Security ID must be between 2 and 20 characters: " + securityId);
        }
        
        return normalized;
    }
    
    /**
     * Normalizes trade type to standard codes
     * Buy → B, Sell → S
     */
    private String normalizeTradeType(String tradeType) {
        if (tradeType == null || tradeType.isEmpty()) {
            throw new IllegalArgumentException("Trade type cannot be null or empty");
        }
        
        String normalized = tradeType.trim();
        String normalizedType = TRADE_TYPE_MAP.get(normalized);
        
        if (normalizedType == null) {
            throw new IllegalArgumentException("Invalid trade type: " + tradeType);
        }
        
        return normalizedType;
    }
}
