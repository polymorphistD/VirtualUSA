package com.example.instructions.service;

import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.SecureLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaPublisherTest {
    
    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;
    
    @Mock
    private SecureLogger secureLogger;
    
    @InjectMocks
    private KafkaPublisher kafkaPublisher;
    
    private PlatformTrade platformTrade;
    
    @BeforeEach
    void setUp() {
        platformTrade = createValidPlatformTrade();
        
        // Set topicName using reflection since it's @Value injected
        try {
            java.lang.reflect.Field topicNameField = KafkaPublisher.class.getDeclaredField("topicName");
            topicNameField.setAccessible(true);
            topicNameField.set(kafkaPublisher, "instructions.outbound");
        } catch (Exception e) {
            // If reflection fails, tests will use anyString() matchers
        }
        
        // Mock successful send result
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(
            mock(SendResult.class)
        );
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);
        
        // Use lenient stubbing for SecureLogger to avoid unnecessary stubbing errors in exception tests
        lenient().when(secureLogger.maskAccountNumberForLogging(anyString())).thenReturn("****9012");
        lenient().when(secureLogger.createSafeLogMessage(anyString(), anyString(), anyString()))
            .thenReturn("Trade[securityId=AAPL, accountNumber=****9012, tradeType=B]");
    }
    
    @Test
    void testPublishTrade_Success() {
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        
        assertDoesNotThrow(() -> kafkaPublisher.publishTrade(platformTrade));
        
        verify(kafkaTemplate, times(1)).send(
            topicCaptor.capture(),
            keyCaptor.capture(),
            messageCaptor.capture()
        );
        
        assertEquals("instructions.outbound", topicCaptor.getValue());
        assertEquals("AAPL", keyCaptor.getValue());
        assertNotNull(messageCaptor.getValue());
        assertTrue(messageCaptor.getValue().contains("AAPL"));
    }
    
    @Test
    void testPublishTrade_UsesSecurityIdAsKey() {
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        
        kafkaPublisher.publishTrade(platformTrade);
        
        verify(kafkaTemplate).send(anyString(), keyCaptor.capture(), anyString());
        assertEquals("AAPL", keyCaptor.getValue());
    }
    
    @Test
    void testPublishTrade_Exception() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
            .thenThrow(new RuntimeException("Kafka error"));
        
        assertThrows(RuntimeException.class, () -> {
            kafkaPublisher.publishTrade(platformTrade);
        });
    }
    
    private PlatformTrade createValidPlatformTrade() {
        PlatformTrade trade = new PlatformTrade();
        trade.setAccountNumber("****9012");
        trade.setSecurityId("AAPL");
        trade.setTradeType("B");
        trade.setQuantity(new BigDecimal("100"));
        trade.setPrice(new BigDecimal("150.50"));
        trade.setTotalAmount(new BigDecimal("15050.00"));
        trade.setTradeDate(LocalDate.of(2024, 1, 15));
        trade.setCurrency("USD");
        return trade;
    }
}

