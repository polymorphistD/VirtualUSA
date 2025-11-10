package com.example.instructions.service;

import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.SecureLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaPublisher.class);
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final SecureLogger secureLogger;
    
    @Value("${spring.kafka.producer.topic:instructions.outbound}")
    private String topicName;
    
    public KafkaPublisher(KafkaTemplate<String, String> kafkaTemplate, SecureLogger secureLogger) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
        // Register Java 8 date/time module for LocalDate support
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.secureLogger = secureLogger;
    }
    
    /**
     * Publishes a PlatformTrade to Kafka topic instructions.outbound
     * Uses asynchronous publishing for better performance
     */
    public void publishTrade(PlatformTrade trade) {
        try {
            // Convert PlatformTrade to JSON string
            String jsonMessage = objectMapper.writeValueAsString(trade);
            
            // Use security ID as key for partitioning
            String key = trade.getSecurityId();
            
            // Asynchronous publish
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topicName, key, jsonMessage);
            
            future.whenComplete((result, exception) -> {
                if (exception == null) {
                    // Use secure logging (don't log account numbers)
                    String safeMessage = secureLogger.createSafeLogMessage(
                            trade.getSecurityId(),
                            secureLogger.maskAccountNumberForLogging(trade.getAccountNumber()),
                            trade.getTradeType()
                    );
                    logger.info("Successfully published trade to Kafka topic {}: {}", topicName, safeMessage);
                } else {
                    // Use secure logging for errors too
                    String safeMessage = secureLogger.createSafeLogMessage(
                            trade.getSecurityId(),
                            secureLogger.maskAccountNumberForLogging(trade.getAccountNumber()),
                            trade.getTradeType()
                    );
                    logger.error("Failed to publish trade to Kafka topic {}: {} - {}", 
                            topicName, safeMessage, exception.getMessage());
                }
            });
            
        } catch (Exception e) {
            logger.error("Error publishing trade to Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish trade to Kafka", e);
        }
    }
}
