package com.example.instructions.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Platform-specific trade format - final output format published to Kafka")
public class PlatformTrade {
    @Schema(description = "Masked account number", example = "****9012")
    private String accountNumber;
    
    @Schema(description = "Security identifier", example = "AAPL")
    private String securityId;
    
    @Schema(description = "Trade type", example = "B", allowableValues = {"B", "S"})
    private String tradeType;
    
    @Schema(description = "Quantity of shares", example = "100")
    private BigDecimal quantity;
    
    @Schema(description = "Price per share", example = "150.50")
    private BigDecimal price;
    
    @Schema(description = "Trade date", example = "2024-01-15")
    private LocalDate tradeDate;
    
    @Schema(description = "Currency code", example = "USD")
    private String currency;
    
    @Schema(description = "Total amount (quantity * price)", example = "15050.00")
    private BigDecimal totalAmount;
    
    // Default constructor
    public PlatformTrade() {}
    
    // Constructor
    public PlatformTrade(String accountNumber, String securityId, String tradeType,
                        BigDecimal quantity, BigDecimal price, LocalDate tradeDate,
                        String currency, BigDecimal totalAmount) {
        this.accountNumber = accountNumber;
        this.securityId = securityId;
        this.tradeType = tradeType;
        this.quantity = quantity;
        this.price = price;
        this.tradeDate = tradeDate;
        this.currency = currency;
        this.totalAmount = totalAmount;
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
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    @Override
    public String toString() {
        return "PlatformTrade{" +
                "accountNumber='" + accountNumber + '\'' +
                ", securityId='" + securityId + '\'' +
                ", tradeType='" + tradeType + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", tradeDate=" + tradeDate +
                ", currency='" + currency + '\'' +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
