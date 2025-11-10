package com.example.instructions.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Canonical trade format after transformation - normalized and validated")
public class CanonicalTrade {
    @Schema(description = "Masked account number (shows only last 4 digits)", example = "****9012")
    private String accountNumber;  // Masked (last 4 digits only)
    
    @Schema(description = "Security identifier in uppercase", example = "AAPL")
    private String securityId;      // Uppercase, validated
    
    @Schema(description = "Normalized trade type (B for Buy, S for Sell)", example = "B", allowableValues = {"B", "S"})
    private String tradeType;       // Normalized (B, S, etc.)
    @Schema(description = "Quantity of shares", example = "100")
    private BigDecimal quantity;
    
    @Schema(description = "Price per share", example = "150.50")
    private BigDecimal price;
    
    @Schema(description = "Trade date", example = "2024-01-15")
    private LocalDate tradeDate;
    
    @Schema(description = "Currency code", example = "USD")
    private String currency;
    
    // Default constructor
    public CanonicalTrade() {}
    
    // Constructor
    public CanonicalTrade(String accountNumber, String securityId, String tradeType, 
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
    
    @Override
    public String toString() {
        return "CanonicalTrade{" +
                "accountNumber='" + accountNumber + '\'' +
                ", securityId='" + securityId + '\'' +
                ", tradeType='" + tradeType + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", tradeDate=" + tradeDate +
                ", currency='" + currency + '\'' +
                '}';
    }
}
