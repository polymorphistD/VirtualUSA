package com.example.instructions.service;

import com.example.instructions.model.InputTrade;
import com.example.instructions.util.InputValidator;
import com.example.instructions.util.SecureLogger;
import com.example.instructions.util.TradeTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {
    
    @Mock
    private TradeTransformer tradeTransformer;
    
    @Mock
    private KafkaPublisher kafkaPublisher;
    
    @Mock
    private TradeStorageService tradeStorageService;
    
    @Mock
    private InputValidator inputValidator;
    
    @Mock
    private SecureLogger secureLogger;
    
    @InjectMocks
    private TradeService tradeService;
    
    @BeforeEach
    void setUp() {
        // Setup default mock behaviors with lenient stubbing to avoid unnecessary stubbing errors
        lenient().when(inputValidator.isValidFileName(anyString())).thenReturn(true);
        lenient().when(tradeStorageService.storeTrade(any())).thenReturn("test-trade-id");
    }
    
    @Test
    void testProcessTradeFromKafka_ValidTrade() {
        InputTrade inputTrade = createValidInputTrade();
        
        when(inputValidator.isValidAccountNumber(anyString())).thenReturn(true);
        when(inputValidator.isValidSecurityId(anyString())).thenReturn(true);
        when(inputValidator.isValidTradeType(anyString())).thenReturn(true);
        when(inputValidator.isValidQuantity(any())).thenReturn(true);
        when(inputValidator.isValidPrice(any())).thenReturn(true);
        when(inputValidator.isValidCurrency(anyString())).thenReturn(true);
        
        tradeService.processTradeFromKafka(inputTrade);
        
        verify(tradeTransformer, times(1)).toCanonical(inputTrade);
        verify(tradeStorageService, times(1)).storeTrade(any());
        verify(kafkaPublisher, times(1)).publishTrade(any());
        verify(tradeStorageService, times(1)).removeTrade(anyString());
    }
    
    @Test
    void testProcessTradeFromKafka_InvalidAccountNumber() {
        InputTrade inputTrade = createValidInputTrade();
        
        when(inputValidator.isValidAccountNumber(anyString())).thenReturn(false);
        
        assertThrows(IllegalArgumentException.class, () -> {
            tradeService.processTradeFromKafka(inputTrade);
        });
        
        verify(kafkaPublisher, never()).publishTrade(any());
    }
    
    @Test
    void testProcessTradeFromKafka_InvalidSecurityId() {
        InputTrade inputTrade = createValidInputTrade();
        
        when(inputValidator.isValidAccountNumber(anyString())).thenReturn(true);
        when(inputValidator.isValidSecurityId(anyString())).thenReturn(false);
        
        assertThrows(IllegalArgumentException.class, () -> {
            tradeService.processTradeFromKafka(inputTrade);
        });
        
        verify(kafkaPublisher, never()).publishTrade(any());
    }
    
    @Test
    void testProcessCsvFile_ValidFile() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("trades.csv");
        // isEmpty() is not used in TradeService, so use lenient to avoid unnecessary stubbing error
        lenient().when(file.isEmpty()).thenReturn(false);
        
        String csvContent = "account_number,security_id,trade_type,quantity,price,trade_date,currency\n" +
            "123456789012,AAPL,Buy,100,150.50,2024-01-15,USD";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes());
        when(file.getInputStream()).thenReturn(inputStream);
        
        // Use lenient stubbing to avoid unnecessary stubbing errors
        lenient().when(inputValidator.isValidFileName(anyString())).thenReturn(true);
        lenient().when(inputValidator.sanitizeString(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(inputValidator.isValidAccountNumber(anyString())).thenReturn(true);
        lenient().when(inputValidator.isValidSecurityId(anyString())).thenReturn(true);
        lenient().when(inputValidator.isValidTradeType(anyString())).thenReturn(true);
        lenient().when(inputValidator.isValidCurrency(anyString())).thenReturn(true);
        lenient().when(inputValidator.isValidQuantity(any())).thenReturn(true);
        lenient().when(inputValidator.isValidPrice(any())).thenReturn(true);
        
        assertDoesNotThrow(() -> tradeService.processCsvFile(file));
    }
    
    @Test
    void testProcessCsvFile_InvalidFileName() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("../trades.csv");
        
        when(inputValidator.isValidFileName(anyString())).thenReturn(false);
        
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tradeService.processCsvFile(file);
        });
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertTrue(exception.getMessage().contains("Failed to process CSV file"));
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
}

