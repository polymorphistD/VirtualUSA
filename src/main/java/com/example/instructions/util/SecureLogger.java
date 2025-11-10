package com.example.instructions.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Utility class for secure logging that avoids logging sensitive data
 */
@Component
public class SecureLogger {
    
    /**
     * Masks account number for logging (shows only last 4 digits)
     * @param accountNumber The account number to mask
     * @return Masked account number safe for logging
     */
    public String maskAccountNumberForLogging(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            return "****";
        }
        if (accountNumber.length() <= 4) {
            return "****";
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
    
    /**
     * Logs a message without sensitive data
     * @param logger The logger to use
     * @param level The log level (DEBUG, INFO, ERROR, etc.)
     * @param message The message template
     * @param accountNumber The account number to mask in the log
     * @param additionalParams Additional parameters for the message
     */
    public void logSafely(Logger logger, String level, String message, String accountNumber, Object... additionalParams) {
        String maskedAccount = maskAccountNumberForLogging(accountNumber);
        String safeMessage = message.replace("{accountNumber}", maskedAccount);
        
        switch (level.toUpperCase()) {
            case "DEBUG":
                logger.debug(safeMessage, additionalParams);
                break;
            case "INFO":
                logger.info(safeMessage, additionalParams);
                break;
            case "WARN":
                logger.warn(safeMessage, additionalParams);
                break;
            case "ERROR":
                logger.error(safeMessage, additionalParams);
                break;
            default:
                logger.info(safeMessage, additionalParams);
        }
    }
    
    /**
     * Creates a safe string representation of a trade for logging
     * Excludes sensitive fields or masks them
     */
    public String createSafeLogMessage(String securityId, String maskedAccountNumber, String tradeType) {
        return String.format("Trade[securityId=%s, accountNumber=%s, tradeType=%s]", 
                securityId, maskedAccountNumber, tradeType);
    }
}

