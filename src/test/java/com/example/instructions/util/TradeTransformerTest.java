package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.InputTrade;
import com.example.instructions.model.PlatformTrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TradeTransformerTest {
    
    private TradeTransformer tradeTransformer;
    
    @BeforeEach
    void setUp() {
        tradeTransformer = new TradeTransformer();
    }
    
    @Test
    void testToCanonical_ValidInput() {
        InputTrade input = createValidInputTrade();
        
        CanonicalTrade canonical = tradeTransformer.toCanonical(input);
        
        assertNotNull(canonical);
        assertEquals("****9012", canonical.getAccountNumber()); // Masked
        assertEquals("AAPL", canonical.getSecurityId()); // Uppercase
        assertEquals("B", canonical.getTradeType()); // Normalized
        assertEquals(new BigDecimal("100"), canonical.getQuantity());
        assertEquals(new BigDecimal("150.50"), canonical.getPrice());
        assertEquals(LocalDate.of(2024, 1, 15), canonical.getTradeDate());
        assertEquals("USD", canonical.getCurrency());
    }
    
    @Test
    void testToCanonical_MasksAccountNumber() {
        InputTrade input = createValidInputTrade();
        input.setAccountNumber("123456789012");
        
        CanonicalTrade canonical = tradeTransformer.toCanonical(input);
        
        assertEquals("****9012", canonical.getAccountNumber());
        assertTrue(canonical.getAccountNumber().startsWith("****"));
    }
    
    @Test
    void testToCanonical_NormalizesSecurityId() {
        InputTrade input = createValidInputTrade();
        input.setSecurityId("aapl");
        
        CanonicalTrade canonical = tradeTransformer.toCanonical(input);
        
        assertEquals("AAPL", canonical.getSecurityId());
    }
    
    @Test
    void testToCanonical_NormalizesTradeType() {
        InputTrade input = createValidInputTrade();
        input.setTradeType("Buy");
        
        CanonicalTrade canonical = tradeTransformer.toCanonical(input);
        
        assertEquals("B", canonical.getTradeType());
    }
    
    @Test
    void testToCanonical_NullInput() {
        assertThrows(IllegalArgumentException.class, () -> {
            tradeTransformer.toCanonical(null);
        });
    }
    
    @Test
    void testToPlatform_ValidCanonical() {
        CanonicalTrade canonical = createValidCanonicalTrade();
        
        PlatformTrade platform = tradeTransformer.toPlatform(canonical);
        
        assertNotNull(platform);
        assertEquals("****9012", platform.getAccountNumber());
        assertEquals("AAPL", platform.getSecurityId());
        assertEquals("B", platform.getTradeType());
        assertEquals(new BigDecimal("100"), platform.getQuantity());
        assertEquals(new BigDecimal("150.50"), platform.getPrice());
        assertEquals(new BigDecimal("15050.00"), platform.getTotalAmount()); // 100 * 150.50
        assertEquals(LocalDate.of(2024, 1, 15), platform.getTradeDate());
        assertEquals("USD", platform.getCurrency());
    }
    
    @Test
    void testToPlatform_CalculatesTotalAmount() {
        CanonicalTrade canonical = createValidCanonicalTrade();
        canonical.setQuantity(new BigDecimal("10"));
        canonical.setPrice(new BigDecimal("25.50"));
        
        PlatformTrade platform = tradeTransformer.toPlatform(canonical);
        
        assertEquals(new BigDecimal("255.00"), platform.getTotalAmount());
    }
    
    @Test
    void testToPlatform_NullInput() {
        assertThrows(IllegalArgumentException.class, () -> {
            tradeTransformer.toPlatform(null);
        });
    }
    
    private InputTrade createValidInputTrade() {
        InputTrade trade = new InputTrade();
        trade.setAccountNumber("123456789012");
        trade.setSecurityId("AAPL");
        trade.setTradeType("Buy");
        trade.setQuantity(new BigDecimal("100"));
        trade.setPrice(new BigDecimal("150.50"));
        trade.setTradeDate(LocalDate.of(2024, 1, 15));
        trade.setCurrency("USD");
        return trade;
    }
    
    private CanonicalTrade createValidCanonicalTrade() {
        CanonicalTrade trade = new CanonicalTrade();
        trade.setAccountNumber("****9012");
        trade.setSecurityId("AAPL");
        trade.setTradeType("B");
        trade.setQuantity(new BigDecimal("100"));
        trade.setPrice(new BigDecimal("150.50"));
        trade.setTradeDate(LocalDate.of(2024, 1, 15));
        trade.setCurrency("USD");
        return trade;
    }
}

