package com.example.swift_mx_mt.Object;

public class StatusReason6Choice {

    private String cd; // Code
    private String prtry; // Proprietary

    // Default Constructor
    public StatusReason6Choice() {
    }

    // Parameterized Constructor
    public StatusReason6Choice(String cd, String prtry) {
        this.cd = cd;
        this.prtry = prtry;
    }

    // Getters and Setters
    public String getCd() {
        return cd;
    }

    public void setCd(String cd) {
        this.cd = cd;
    }

    public String getPrtry() {
        return prtry;
    }

    public void setPrtry(String prtry) {
        this.prtry = prtry;
    }

    // Method to check if the code is present
    public boolean hasCode() {
        return cd != null && !cd.isEmpty();
    }

    // Method to check if the proprietary reason is present
    public boolean hasProprietary() {
        return prtry != null && !prtry.isEmpty();
    }
}
