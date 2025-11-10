package com.example.instructions.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {
    
    private InputValidator inputValidator;
    
    @BeforeEach
    void setUp() {
        inputValidator = new InputValidator();
    }
    
    @Test
    void testIsValidAccountNumber_Valid() {
        assertTrue(inputValidator.isValidAccountNumber("123456789012"));
        assertTrue(inputValidator.isValidAccountNumber("123456"));
        assertTrue(inputValidator.isValidAccountNumber("12345678901234567890"));
    }
    
    @Test
    void testIsValidAccountNumber_Invalid() {
        assertFalse(inputValidator.isValidAccountNumber(null));
        assertFalse(inputValidator.isValidAccountNumber(""));
        assertFalse(inputValidator.isValidAccountNumber("12345")); // Too short
        assertFalse(inputValidator.isValidAccountNumber("123456789012345678901")); // Too long
        assertFalse(inputValidator.isValidAccountNumber("abc123456789")); // Contains letters
    }
    
    @Test
    void testIsValidSecurityId_Valid() {
        assertTrue(inputValidator.isValidSecurityId("AAPL"));
        assertTrue(inputValidator.isValidSecurityId("MSFT-123"));
        assertTrue(inputValidator.isValidSecurityId("IBM"));
    }
    
    @Test
    void testIsValidSecurityId_Invalid() {
        assertFalse(inputValidator.isValidSecurityId(null));
        assertFalse(inputValidator.isValidSecurityId(""));
        assertFalse(inputValidator.isValidSecurityId("a")); // Too short
    }
    
    @Test
    void testIsValidCurrency_Valid() {
        assertTrue(inputValidator.isValidCurrency("USD"));
        assertTrue(inputValidator.isValidCurrency("EUR"));
        assertTrue(inputValidator.isValidCurrency("GBP"));
    }
    
    @Test
    void testIsValidCurrency_Invalid() {
        assertFalse(inputValidator.isValidCurrency(null));
        assertFalse(inputValidator.isValidCurrency(""));
        assertFalse(inputValidator.isValidCurrency("US")); // Too short
        assertFalse(inputValidator.isValidCurrency("USDD")); // Too long
        // Note: "usd" is actually valid because isValidCurrency uppercases it to "USD"
        assertTrue(inputValidator.isValidCurrency("usd")); // Lowercase gets uppercased to valid "USD"
    }
    
    @Test
    void testIsValidTradeType_Valid() {
        assertTrue(inputValidator.isValidTradeType("BUY"));
        assertTrue(inputValidator.isValidTradeType("SELL"));
        assertTrue(inputValidator.isValidTradeType("Buy"));
        assertTrue(inputValidator.isValidTradeType("Sell"));
        assertTrue(inputValidator.isValidTradeType("B"));
        assertTrue(inputValidator.isValidTradeType("S"));
    }
    
    @Test
    void testIsValidTradeType_Invalid() {
        assertFalse(inputValidator.isValidTradeType(null));
        assertFalse(inputValidator.isValidTradeType(""));
        assertFalse(inputValidator.isValidTradeType("PURCHASE"));
        assertFalse(inputValidator.isValidTradeType("SALE"));
    }
    
    @Test
    void testIsValidQuantity_Valid() {
        assertTrue(inputValidator.isValidQuantity(new BigDecimal("100.50")));
        assertTrue(inputValidator.isValidQuantity(new BigDecimal("1")));
    }
    
    @Test
    void testIsValidQuantity_Invalid() {
        assertFalse(inputValidator.isValidQuantity(null));
        assertFalse(inputValidator.isValidQuantity(new BigDecimal("0")));
        assertFalse(inputValidator.isValidQuantity(new BigDecimal("-10")));
    }
    
    @Test
    void testIsValidPrice_Valid() {
        assertTrue(inputValidator.isValidPrice(new BigDecimal("150.75")));
        assertTrue(inputValidator.isValidPrice(new BigDecimal("0.01")));
    }
    
    @Test
    void testIsValidPrice_Invalid() {
        assertFalse(inputValidator.isValidPrice(null));
        assertFalse(inputValidator.isValidPrice(new BigDecimal("0")));
        assertFalse(inputValidator.isValidPrice(new BigDecimal("-50")));
    }
    
    @Test
    void testSanitizeString() {
        assertEquals("test", inputValidator.sanitizeString("test"));
        assertEquals("test", inputValidator.sanitizeString("  test  "));
        assertEquals("test", inputValidator.sanitizeString("test\r\n"));
        assertEquals("test", inputValidator.sanitizeString("test<>"));
        assertNull(inputValidator.sanitizeString(null));
    }
    
    @Test
    void testIsValidFileName_Valid() {
        assertTrue(inputValidator.isValidFileName("trades.csv"));
        assertTrue(inputValidator.isValidFileName("trades.json"));
    }
    
    @Test
    void testIsValidFileName_Invalid() {
        assertFalse(inputValidator.isValidFileName(null));
        assertFalse(inputValidator.isValidFileName(""));
        assertFalse(inputValidator.isValidFileName("../trades.csv")); // Path traversal
        assertFalse(inputValidator.isValidFileName("trades.txt")); // Wrong extension
    }
}

