package com.example.instructions.controller;

import com.example.instructions.service.TradeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TradeController.class)
class TradeControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TradeService tradeService;
    
    @Test
    void testUploadCsvFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "trades.csv",
            "text/csv",
            "account_number,security_id,trade_type,quantity,price,trade_date,currency\n123456789012,AAPL,Buy,100,150.50,2024-01-15,USD".getBytes()
        );
        
        doNothing().when(tradeService).processCsvFile(any());
        
        mockMvc.perform(multipart("/api/trades/upload/csv")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("CSV file processed successfully"));
    }
    
    @Test
    void testUploadCsvFile_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "empty.csv",
            "text/csv",
            new byte[0]
        );
        
        mockMvc.perform(multipart("/api/trades/upload/csv")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("File is empty"));
    }
    
    @Test
    void testUploadCsvFile_InvalidExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "trades.txt",
            "text/plain",
            "test content".getBytes()
        );
        
        mockMvc.perform(multipart("/api/trades/upload/csv")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("File must be a CSV file"));
    }
    
    @Test
    void testUploadJsonFile_Success() throws Exception {
        String jsonContent = "[{\"accountNumber\":\"123456789012\",\"securityId\":\"AAPL\",\"tradeType\":\"Buy\",\"quantity\":100,\"price\":150.50,\"tradeDate\":\"2024-01-15\",\"currency\":\"USD\"}]";
        
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "trades.json",
            MediaType.APPLICATION_JSON_VALUE,
            jsonContent.getBytes()
        );
        
        doNothing().when(tradeService).processJsonFile(any());
        
        mockMvc.perform(multipart("/api/trades/upload/json")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("JSON file processed successfully"));
    }
    
    @Test
    void testUploadJsonFile_InvalidExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "trades.xml",
            MediaType.APPLICATION_XML_VALUE,
            "<trades></trades>".getBytes()
        );
        
        mockMvc.perform(multipart("/api/trades/upload/json")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("File must be a JSON file"));
    }
    
    @Test
    void testUploadCsvFile_ServiceException() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "trades.csv",
            "text/csv",
            "test content".getBytes()
        );
        
        doThrow(new RuntimeException("Processing error")).when(tradeService).processCsvFile(any());
        
        mockMvc.perform(multipart("/api/trades/upload/csv")
                .file(file))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error processing CSV file")));
    }
}

