package com.example.swift_mx_mt.models.conv;

public class CurrencyAmountObject {
    private String currency;
    private String formattedAmount; // Renommé de 'mtAmount' pour être plus générique

    public CurrencyAmountObject(String currency, String formattedAmount) {
        this.currency = currency;
        this.formattedAmount = formattedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getFormattedAmount() {
        return formattedAmount;
    }

    public void setFormattedAmount(String formattedAmount) {
        this.formattedAmount = formattedAmount;
    }

    @Override
    public String toString() {
        return "CurrencyAmountObject{" +
                "currency='" + currency + '\'' +
                ", formattedAmount='" + formattedAmount + '\'' +
                '}';
    }
}
