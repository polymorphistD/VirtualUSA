package com.example.instructions.controller;

import com.example.instructions.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/trades")
@Tag(name = "Trade Controller", description = "API for uploading and processing trade instructions. " +
        "Supports CSV and JSON file formats. Files are validated, transformed, and published to Kafka.")
public class TradeController {
    
    private final TradeService tradeService;
    
    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }
    
    @PostMapping("/upload/csv")
    @Operation(
            summary = "Upload CSV file",
            description = "Upload a CSV file containing trade instructions. " +
                    "The file should contain columns: account_number, security_id, trade_type, " +
                    "quantity, price, trade_date, currency. " +
                    "Trades will be validated, transformed to canonical format, and published to Kafka."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "CSV file processed successfully",
                    content = @Content(schema = @Schema(implementation = String.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request - file is empty or invalid format",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error - processing failed",
                    content = @Content
            )
    })
    public ResponseEntity<String> uploadCsvFile(
            @Parameter(
                    description = "CSV file containing trade instructions",
                    required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }
            
            if (!file.getOriginalFilename().endsWith(".csv")) {
                return ResponseEntity.badRequest().body("File must be a CSV file");
            }
            
            tradeService.processCsvFile(file);
            return ResponseEntity.ok("CSV file processed successfully");
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing CSV file: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload/json")
    @Operation(
            summary = "Upload JSON file",
            description = "Upload a JSON file containing trade instructions. " +
                    "The file can contain a single trade object or an array of trade objects. " +
                    "Each trade should have: accountNumber, securityId, tradeType, " +
                    "quantity, price, tradeDate, currency. " +
                    "Trades will be validated, transformed to canonical format, and published to Kafka."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "JSON file processed successfully",
                    content = @Content(schema = @Schema(implementation = String.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request - file is empty or invalid format",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error - processing failed",
                    content = @Content
            )
    })
    public ResponseEntity<String> uploadJsonFile(
            @Parameter(
                    description = "JSON file containing trade instructions (single object or array)",
                    required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }
            
            if (!file.getOriginalFilename().endsWith(".json")) {
                return ResponseEntity.badRequest().body("File must be a JSON file");
            }
            
            tradeService.processJsonFile(file);
            return ResponseEntity.ok("JSON file processed successfully");
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing JSON file: " + e.getMessage());
        }
    }
}
