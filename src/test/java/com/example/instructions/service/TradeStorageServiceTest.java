package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TradeStorageServiceTest {
    
    private TradeStorageService storageService;
    
    @BeforeEach
    void setUp() {
        storageService = new TradeStorageService();
    }
    
    @Test
    void testStoreTrade() {
        CanonicalTrade trade = createValidCanonicalTrade();
        
        String tradeId = storageService.storeTrade(trade);
        
        assertNotNull(tradeId);
        assertFalse(tradeId.isEmpty());
        assertEquals(1, storageService.getStorageSize());
    }
    
    @Test
    void testGetTrade() {
        CanonicalTrade trade = createValidCanonicalTrade();
        String tradeId = storageService.storeTrade(trade);
        
        CanonicalTrade retrieved = storageService.getTrade(tradeId);
        
        assertNotNull(retrieved);
        assertEquals(trade.getSecurityId(), retrieved.getSecurityId());
        assertEquals(trade.getAccountNumber(), retrieved.getAccountNumber());
    }
    
    @Test
    void testGetTrade_NotFound() {
        CanonicalTrade retrieved = storageService.getTrade("non-existent-id");
        
        assertNull(retrieved);
    }
    
    @Test
    void testRemoveTrade() {
        CanonicalTrade trade = createValidCanonicalTrade();
        String tradeId = storageService.storeTrade(trade);
        
        assertEquals(1, storageService.getStorageSize());
        
        storageService.removeTrade(tradeId);
        
        assertEquals(0, storageService.getStorageSize());
        assertNull(storageService.getTrade(tradeId));
    }
    
    @Test
    void testGetStorageSize() {
        assertEquals(0, storageService.getStorageSize());
        
        storageService.storeTrade(createValidCanonicalTrade());
        storageService.storeTrade(createValidCanonicalTrade());
        
        assertEquals(2, storageService.getStorageSize());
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

