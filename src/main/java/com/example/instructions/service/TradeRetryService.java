package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TradeRetryService {
    
    private static final Logger logger = LoggerFactory.getLogger(TradeRetryService.class);
    
    private final TradeStorageService tradeStorageService;
    private final KafkaPublisher kafkaPublisher;
    private final TradeTransformer tradeTransformer;
    
    public TradeRetryService(TradeStorageService tradeStorageService, 
                            KafkaPublisher kafkaPublisher,
                            TradeTransformer tradeTransformer) {
        this.tradeStorageService = tradeStorageService;
        this.kafkaPublisher = kafkaPublisher;
        this.tradeTransformer = tradeTransformer;
    }
    
    /**
     * Retries publishing a failed trade by trade ID
     * @param tradeId The unique trade ID stored in memory
     * @return true if retry was successful, false otherwise
     */
    public boolean retryTrade(String tradeId) {
        try {
            CanonicalTrade canonical = tradeStorageService.getTrade(tradeId);
            if (canonical == null) {
                logger.warn("Trade with ID: {} not found for retry", tradeId);
                return false;
            }
            
            // Transform to platform format and publish
            PlatformTrade platform = tradeTransformer.toPlatform(canonical);
            kafkaPublisher.publishTrade(platform);
            
            // Remove from storage after successful retry
            tradeStorageService.removeTrade(tradeId);
            
            logger.info("Successfully retried trade with ID: {}", tradeId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error retrying trade with ID: {}: {}", tradeId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Scheduled task to retry failed trades periodically
     * Runs every 5 minutes
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    public void retryFailedTrades() {
        int storageSize = tradeStorageService.getStorageSize();
        if (storageSize > 0) {
            logger.info("Found {} trades in storage, attempting retry", storageSize);
            // In a production system, you would have a way to track which trades failed
            // and retry only those. For now, this is a placeholder.
        }
    }
}

