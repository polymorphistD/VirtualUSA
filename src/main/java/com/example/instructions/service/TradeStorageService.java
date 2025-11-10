package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TradeStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(TradeStorageService.class);
    
    // In-memory storage for canonical trades
    // Key: tradeId (UUID), Value: CanonicalTrade with metadata
    private final Map<String, StoredTrade> tradeStorage = new ConcurrentHashMap<>();
    
    // Maximum number of trades to store (prevent memory issues)
    private static final int MAX_STORAGE_SIZE = 10000;
    
    // Maximum age of stored trades (in days) - for cleanup
    private static final int MAX_AGE_DAYS = 30;
    
    /**
     * Stores a canonical trade in memory for auditing and retry purposes
     * @param canonicalTrade The canonical trade to store
     * @return The unique trade ID assigned to this trade
     */
    public String storeTrade(CanonicalTrade canonicalTrade) {
        String tradeId = UUID.randomUUID().toString();
        
        // Check if storage is getting too large
        if (tradeStorage.size() >= MAX_STORAGE_SIZE) {
            logger.warn("Trade storage is at capacity ({}), removing oldest entries", MAX_STORAGE_SIZE);
            cleanupOldEntries();
        }
        
        StoredTrade storedTrade = new StoredTrade(tradeId, canonicalTrade, LocalDateTime.now());
        tradeStorage.put(tradeId, storedTrade);
        
        logger.debug("Stored trade with ID: {} for auditing", tradeId);
        
        return tradeId;
    }
    
    /**
     * Retrieves a stored canonical trade by ID
     * @param tradeId The unique trade ID
     * @return The stored canonical trade, or null if not found
     */
    public CanonicalTrade getTrade(String tradeId) {
        StoredTrade storedTrade = tradeStorage.get(tradeId);
        if (storedTrade != null) {
            logger.debug("Retrieved trade with ID: {}", tradeId);
            return storedTrade.getCanonicalTrade();
        }
        logger.warn("Trade with ID: {} not found in storage", tradeId);
        return null;
    }
    
    /**
     * Removes a trade from storage after successful processing
     * @param tradeId The unique trade ID
     */
    public void removeTrade(String tradeId) {
        StoredTrade removed = tradeStorage.remove(tradeId);
        if (removed != null) {
            logger.debug("Removed trade with ID: {} from storage", tradeId);
        }
    }
    
    /**
     * Gets the total number of trades currently stored
     * @return The number of stored trades
     */
    public int getStorageSize() {
        return tradeStorage.size();
    }
    
    /**
     * Cleans up old entries from storage
     * Removes trades older than MAX_AGE_DAYS
     */
    public void cleanupOldEntries() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(MAX_AGE_DAYS);
        int initialSize = tradeStorage.size();
        
        tradeStorage.entrySet().removeIf(entry -> 
            entry.getValue().getStoredAt().isBefore(cutoffDate)
        );
        
        int removedCount = initialSize - tradeStorage.size();
        if (removedCount > 0) {
            logger.info("Cleaned up {} old trades from storage", removedCount);
        }
    }
    
    /**
     * Inner class to store trade with metadata
     */
    private static class StoredTrade {
        private final String tradeId;
        private final CanonicalTrade canonicalTrade;
        private final LocalDateTime storedAt;
        
        public StoredTrade(String tradeId, CanonicalTrade canonicalTrade, LocalDateTime storedAt) {
            this.tradeId = tradeId;
            this.canonicalTrade = canonicalTrade;
            this.storedAt = storedAt;
        }
        
        public String getTradeId() {
            return tradeId;
        }
        
        public CanonicalTrade getCanonicalTrade() {
            return canonicalTrade;
        }
        
        public LocalDateTime getStoredAt() {
            return storedAt;
        }
    }
}

