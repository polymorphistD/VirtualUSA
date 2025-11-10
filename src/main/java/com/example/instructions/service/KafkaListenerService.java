package com.example.instructions.service;

import com.example.instructions.model.InputTrade;
import com.example.instructions.util.SecureLogger;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class KafkaListenerService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaListenerService.class);
    
    private final TradeService tradeService;
    private final ObjectMapper objectMapper;
    private final SecureLogger secureLogger;
    
    public KafkaListenerService(TradeService tradeService, ObjectMapper objectMapper, SecureLogger secureLogger) {
        this.tradeService = tradeService;
        this.objectMapper = objectMapper;
        this.secureLogger = secureLogger;
        // Configure secure deserialization
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, true);
    }
    
    /**
     * Listens to instructions.inbound topic and processes trade instructions
     * Messages are expected to be JSON strings representing InputTrade objects
     */
    @KafkaListener(topics = "instructions.inbound", groupId = "instructions-capture-group")
    public void consumeTradeInstruction(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        try {
            logger.info("Received message from topic: {}, partition: {}, offset: {}", topic, partition, offset);
            
            // Secure deserialization - limit message size to prevent DoS
            if (message.length() > 10000) { // 10KB limit
                throw new IllegalArgumentException("Message too large: " + message.length() + " bytes");
            }
            
            // Parse JSON message to InputTrade with secure deserialization
            InputTrade inputTrade = objectMapper.readValue(message, InputTrade.class);
            
            // Use secure logging (don't log account numbers)
            String safeMessage = secureLogger.createSafeLogMessage(
                    inputTrade.getSecurityId(),
                    secureLogger.maskAccountNumberForLogging(inputTrade.getAccountNumber()),
                    inputTrade.getTradeType()
            );
            logger.debug("Parsed trade instruction: {}", safeMessage);
            
            // Process the trade (transform and publish)
            tradeService.processTradeFromKafka(inputTrade);
            
            // Acknowledge message after successful processing
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
            logger.info("Successfully processed trade instruction from Kafka: {}", inputTrade.getSecurityId());
            
        } catch (Exception e) {
            logger.error("Error processing message from Kafka topic {}: {}", topic, e.getMessage(), e);
            // In production, you might want to send to a dead-letter topic or retry
            // For now, we'll log the error and continue
            // The message will be retried if acknowledgment is not called
        }
    }
}
