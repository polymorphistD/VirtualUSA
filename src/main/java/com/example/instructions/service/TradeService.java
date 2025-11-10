package com.example.instructions.service;

import com.example.instructions.model.InputTrade;
import com.example.instructions.service.KafkaPublisher;
import com.example.instructions.util.InputValidator;
import com.example.instructions.util.SecureLogger;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class TradeService {
    
    private static final Logger logger = LoggerFactory.getLogger(TradeService.class);
    
    private final TradeTransformer tradeTransformer;
    private final KafkaPublisher kafkaPublisher;
    private final TradeStorageService tradeStorageService;
    private final InputValidator inputValidator;
    private final SecureLogger secureLogger;
    private final ObjectMapper objectMapper;
    
    public TradeService(TradeTransformer tradeTransformer, KafkaPublisher kafkaPublisher, 
                       TradeStorageService tradeStorageService, InputValidator inputValidator,
                       SecureLogger secureLogger) {
        this.tradeTransformer = tradeTransformer;
        this.kafkaPublisher = kafkaPublisher;
        this.tradeStorageService = tradeStorageService;
        this.inputValidator = inputValidator;
        this.secureLogger = secureLogger;
        this.objectMapper = new ObjectMapper();
    }
    
    public void processCsvFile(MultipartFile file) {
        try {
            // Validate file name for security
            String fileName = file.getOriginalFilename();
            if (!inputValidator.isValidFileName(fileName)) {
                throw new IllegalArgumentException("Invalid file name: " + fileName);
            }
            
            logger.info("Processing CSV file: {}", fileName);
            
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim());
            
            List<InputTrade> trades = new ArrayList<>();
            
            for (CSVRecord record : csvParser) {
                try {
                    InputTrade trade = parseCsvRecord(record);
                    trades.add(trade);
                } catch (Exception e) {
                    logger.error("Error parsing CSV record: {}", e.getMessage());
                    // Continue processing other records
                }
            }
            
            csvParser.close();
            
            // Process each trade
            for (InputTrade trade : trades) {
                try {
                    // Transform, store, and publish to Kafka
                    processTrade(trade);
                } catch (Exception e) {
                    logger.error("Error processing trade: {}", e.getMessage());
                    // Trade remains in storage for potential retry
                }
            }
            
            logger.info("Successfully processed {} trades from CSV file", trades.size());
            
        } catch (Exception e) {
            logger.error("Error processing CSV file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process CSV file", e);
        }
    }
    
    public void processJsonFile(MultipartFile file) {
        try {
            // Validate file name for security
            String fileName = file.getOriginalFilename();
            if (!inputValidator.isValidFileName(fileName)) {
                throw new IllegalArgumentException("Invalid file name: " + fileName);
            }
            
            logger.info("Processing JSON file: {}", fileName);
            
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            
            // Validate content size to prevent DoS
            if (content.length() > 1000000) { // 1MB limit
                throw new IllegalArgumentException("File too large: " + content.length() + " bytes");
            }
            
            // Try to parse as array first
            List<InputTrade> trades;
            try {
                trades = objectMapper.readValue(content, new TypeReference<List<InputTrade>>() {});
                // Validate and sanitize each trade
                for (InputTrade trade : trades) {
                    validateInputTrade(trade);
                }
            } catch (Exception e) {
                // If not an array, try single object
                InputTrade singleTrade = objectMapper.readValue(content, InputTrade.class);
                validateInputTrade(singleTrade);
                trades = List.of(singleTrade);
            }
            
            // Process each trade
            for (InputTrade trade : trades) {
                try {
                    // Transform, store, and publish to Kafka
                    processTrade(trade);
                } catch (Exception e) {
                    logger.error("Error processing trade: {}", e.getMessage());
                    // Trade remains in storage for potential retry
                }
            }
            
            logger.info("Successfully processed {} trades from JSON file", trades.size());
            
        } catch (Exception e) {
            logger.error("Error processing JSON file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process JSON file", e);
        }
    }
    
    private InputTrade parseCsvRecord(CSVRecord record) {
        InputTrade trade = new InputTrade();
        
        // Parse and sanitize CSV fields
        String accountNumber = inputValidator.sanitizeString(record.get("account_number"));
        String securityId = inputValidator.sanitizeString(record.get("security_id"));
        String tradeType = inputValidator.sanitizeString(record.get("trade_type"));
        String currency = inputValidator.sanitizeString(record.get("currency"));
        
        // Validate inputs
        if (!inputValidator.isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Invalid account number format");
        }
        if (!inputValidator.isValidSecurityId(securityId)) {
            throw new IllegalArgumentException("Invalid security ID format");
        }
        if (!inputValidator.isValidTradeType(tradeType)) {
            throw new IllegalArgumentException("Invalid trade type");
        }
        if (!inputValidator.isValidCurrency(currency)) {
            throw new IllegalArgumentException("Invalid currency code");
        }
        
        trade.setAccountNumber(accountNumber);
        trade.setSecurityId(securityId);
        trade.setTradeType(tradeType);
        
        java.math.BigDecimal quantity = parseBigDecimal(record.get("quantity"));
        java.math.BigDecimal price = parseBigDecimal(record.get("price"));
        
        if (!inputValidator.isValidQuantity(quantity)) {
            throw new IllegalArgumentException("Invalid quantity: must be positive");
        }
        if (!inputValidator.isValidPrice(price)) {
            throw new IllegalArgumentException("Invalid price: must be positive");
        }
        
        trade.setQuantity(quantity);
        trade.setPrice(price);
        trade.setTradeDate(parseDate(record.get("trade_date")));
        trade.setCurrency(currency);
        
        return trade;
    }
    
    private java.math.BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new java.math.BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format: " + value);
        }
    }
    
    private java.time.LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            // Try ISO format first (YYYY-MM-DD)
            return java.time.LocalDate.parse(value.trim());
        } catch (Exception e) {
            // Try other common formats if needed
            throw new IllegalArgumentException("Invalid date format: " + value);
        }
    }
    
    /**
     * Process a single trade: transform to canonical, then to platform, and publish to Kafka
     * Used internally by file upload processing
     */
    private void processTrade(InputTrade inputTrade) {
        processTradeFromKafka(inputTrade);
    }
    
    /**
     * Process a trade from Kafka: transform to canonical, then to platform, and publish to Kafka
     * This method can be called from KafkaListenerService
     */
    public void processTradeFromKafka(InputTrade inputTrade) {
        try {
            // Validate input trade
            validateInputTrade(inputTrade);
            
            // Transform InputTrade -> CanonicalTrade -> PlatformTrade
            var canonical = tradeTransformer.toCanonical(inputTrade);
            
            // Store canonical trade in memory for auditing and retry
            String tradeId = tradeStorageService.storeTrade(canonical);
            
            var platform = tradeTransformer.toPlatform(canonical);
            
            // Publish to Kafka
            kafkaPublisher.publishTrade(platform);
            
            // Remove from storage after successful publishing
            tradeStorageService.removeTrade(tradeId);
            
            // Use secure logging (don't log account numbers)
            String safeMessage = secureLogger.createSafeLogMessage(
                    inputTrade.getSecurityId(),
                    secureLogger.maskAccountNumberForLogging(inputTrade.getAccountNumber()),
                    inputTrade.getTradeType()
            );
            logger.debug("Successfully processed and published trade: {} - {}", tradeId, safeMessage);
            
        } catch (Exception e) {
            // Use secure logging for errors too
            String safeMessage = "Error processing trade";
            if (inputTrade != null) {
                safeMessage = secureLogger.createSafeLogMessage(
                        inputTrade.getSecurityId() != null ? inputTrade.getSecurityId() : "unknown",
                        inputTrade.getAccountNumber() != null ? 
                            secureLogger.maskAccountNumberForLogging(inputTrade.getAccountNumber()) : "unknown",
                        inputTrade.getTradeType() != null ? inputTrade.getTradeType() : "unknown"
                );
            }
            logger.error("Error processing trade: {} - {}", safeMessage, e.getMessage());
            // Trade remains in storage for potential retry
            throw e;
        }
    }
    
    /**
     * Validates an InputTrade object
     * @param inputTrade The trade to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateInputTrade(InputTrade inputTrade) {
        if (inputTrade == null) {
            throw new IllegalArgumentException("InputTrade cannot be null");
        }
        
        // Validate and sanitize all fields
        if (!inputValidator.isValidAccountNumber(inputTrade.getAccountNumber())) {
            throw new IllegalArgumentException("Invalid account number format");
        }
        if (!inputValidator.isValidSecurityId(inputTrade.getSecurityId())) {
            throw new IllegalArgumentException("Invalid security ID format");
        }
        if (!inputValidator.isValidTradeType(inputTrade.getTradeType())) {
            throw new IllegalArgumentException("Invalid trade type");
        }
        if (!inputValidator.isValidQuantity(inputTrade.getQuantity())) {
            throw new IllegalArgumentException("Invalid quantity: must be positive");
        }
        if (!inputValidator.isValidPrice(inputTrade.getPrice())) {
            throw new IllegalArgumentException("Invalid price: must be positive");
        }
        if (!inputValidator.isValidCurrency(inputTrade.getCurrency())) {
            throw new IllegalArgumentException("Invalid currency code");
        }
        if (inputTrade.getTradeDate() == null) {
            throw new IllegalArgumentException("Trade date cannot be null");
        }
    }
}
