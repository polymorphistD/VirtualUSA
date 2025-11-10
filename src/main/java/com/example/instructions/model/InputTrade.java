package com.example.instructions.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Input trade instruction from CSV or JSON file")
public class InputTrade {
    @Schema(description = "Account number (6-20 digits)", example = "123456789012", required = true)
    private String accountNumber;
    
    @Schema(description = "Security identifier (e.g., stock ticker)", example = "AAPL", required = true)
    private String securityId;
    
    @Schema(description = "Trade type: Buy or Sell", example = "Buy", allowableValues = {"Buy", "Sell", "B", "S"}, required = true)
    private String tradeType;
    
    @Schema(description = "Quantity of shares (must be positive)", example = "100", required = true)
    private BigDecimal quantity;
    
    @Schema(description = "Price per share (must be positive)", example = "150.50", required = true)
    private BigDecimal price;
    
    @Schema(description = "Trade date in ISO format (YYYY-MM-DD)", example = "2024-01-15", required = true)
    private LocalDate tradeDate;
    
    @Schema(description = "Currency code (ISO 4217 format)", example = "USD", allowableValues = {"USD", "EUR", "GBP"}, required = true)
    private String currency;
    
    // Default constructor
    public InputTrade() {}
    
    // Constructor
    public InputTrade(String accountNumber, String securityId, String tradeType,
                     BigDecimal quantity, BigDecimal price, LocalDate tradeDate, String currency) {
        this.accountNumber = accountNumber;
        this.securityId = securityId;
        this.tradeType = tradeType;
        this.quantity = quantity;
        this.price = price;
        this.tradeDate = tradeDate;
        this.currency = currency;
    }
    
    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getSecurityId() {
        return securityId;
    }
    
    public void setSecurityId(String securityId) {
        this.securityId = securityId;
    }
    
    public String getTradeType() {
        return tradeType;
    }
    
    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }
    
    public BigDecimal getQuantity() {
        return quantity;
    }
    
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public LocalDate getTradeDate() {
        return tradeDate;
    }
    
    public void setTradeDate(LocalDate tradeDate) {
        this.tradeDate = tradeDate;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
}

