package com.example.swift_mx_mt.Object;

public class ClearingSystemIdentification2Choice {
    public String Cd;
    public String Prtry;

    // Existing parameterized constructor
    public ClearingSystemIdentification2Choice(String cd, String prtry) {
        Cd = cd;
        Prtry = prtry;
    }

    // NEW: Add a no-argument constructor
    public ClearingSystemIdentification2Choice() {
        // No-arg constructor
    }

    public String getCd() {
        return Cd;
    }

    public void setCd(String cd) {
        Cd = cd;
    }

    public String getPrtry() {
        return Prtry;
    }

    public void setPrtry(String prtry) {
        Prtry = prtry;
    }

    @Override
    public String toString() {
        return "ClearingSystemIdentification2Choice{" +
                "Cd=" + Cd +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
