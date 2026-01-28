package com.example.swift_mx_mt.Object;
import java.math.BigDecimal;

public class ActiveOrHistoricCurrencyAndAmount {
    private String currency; // Assuming this is an enum
    private BigDecimal amount;

    public ActiveOrHistoricCurrencyAndAmount() {
        // Default constructor
    }

    public ActiveOrHistoricCurrencyAndAmount(String currency, BigDecimal amount) {
        this.currency = currency;
        this.amount = amount;
    }

    // Getters and Setters
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "ActiveOrHistoricCurrencyAndAmount{" +
               "currency=" + currency +
               ", amount=" + amount +
               '}';
    }
}
