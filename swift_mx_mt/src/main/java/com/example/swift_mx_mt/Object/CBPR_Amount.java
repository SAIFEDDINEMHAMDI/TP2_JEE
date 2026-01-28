package com.example.swift_mx_mt.Object;

import java.math.BigDecimal;

public class CBPR_Amount {
    private BigDecimal amt;
    private String ccy; // Max length: 3

    public String getCcy() {
        return ccy;
    }

    public void setCcy(String ccy) {
        this.ccy = ccy;
    }


    public CBPR_Amount() {
    }

    public CBPR_Amount(BigDecimal amt, String ccy) {
        this.amt = amt;
        this.ccy = ccy;
    }

    public BigDecimal getAmt() {
        return amt;
    }

    public void setAmt(BigDecimal amt) {
        this.amt = amt;
    }

    @Override
    public String toString() {
        return "CBPR_Amount{" +
                "amt=" + amt +
                ", ccy='" + ccy + '\'' +
                '}';
    }
}
