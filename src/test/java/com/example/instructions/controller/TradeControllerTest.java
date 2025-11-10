package com.example.instructions.controller;

import com.example.instructions.service.TradeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeControllerTest {
    
    @Mock
    private TradeService tradeService;
    
    @InjectMocks
    private TradeController tradeController;
    
    @BeforeEach
    void setUp() {
        // Setup default mock behaviors
    }
    
    @Test
    void testUploadCsvFile_Success() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("trades.csv");
        
        doNothing().when(tradeService).processCsvFile(file);
        
        ResponseEntity<String> response = tradeController.uploadCsvFile(file);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("CSV file processed successfully", response.getBody());
        verify(tradeService, times(1)).processCsvFile(file);
    }
    
    @Test
    void testUploadCsvFile_EmptyFile() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);
        
        ResponseEntity<String> response = tradeController.uploadCsvFile(file);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("File is empty", response.getBody());
        verify(tradeService, never()).processCsvFile(any());
    }
    
    @Test
    void testUploadCsvFile_InvalidExtension() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("trades.txt");
        
        ResponseEntity<String> response = tradeController.uploadCsvFile(file);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("File must be a CSV file", response.getBody());
        verify(tradeService, never()).processCsvFile(any());
    }
    
    @Test
    void testUploadCsvFile_ServiceException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("trades.csv");
        
        doThrow(new RuntimeException("Processing error")).when(tradeService).processCsvFile(file);
        
        ResponseEntity<String> response = tradeController.uploadCsvFile(file);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Error processing CSV file"));
    }
    
    @Test
    void testUploadJsonFile_Success() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("trades.json");
        
        doNothing().when(tradeService).processJsonFile(file);
        
        ResponseEntity<String> response = tradeController.uploadJsonFile(file);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("JSON file processed successfully", response.getBody());
        verify(tradeService, times(1)).processJsonFile(file);
    }
    
    @Test
    void testUploadJsonFile_EmptyFile() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);
        
        ResponseEntity<String> response = tradeController.uploadJsonFile(file);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("File is empty", response.getBody());
        verify(tradeService, never()).processJsonFile(any());
    }
    
    @Test
    void testUploadJsonFile_InvalidExtension() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("trades.xml");
        
        ResponseEntity<String> response = tradeController.uploadJsonFile(file);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("File must be a JSON file", response.getBody());
        verify(tradeService, never()).processJsonFile(any());
    }
}

