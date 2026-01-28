package com.example.swift_mx_mt.Object;


import java.util.UUID;

public class PaymentIdentification7 {

    private String instrId;
    private String endToEndId;
    private String txId;
    private UUID uetr;
    private String clrSysRef;

    public PaymentIdentification7() {
    }

    public PaymentIdentification7(String instrId, String endToEndId, String txId, UUID uetr, String clrSysRef) {
        this.instrId = instrId;
        this.endToEndId = endToEndId;
        this.txId = txId;
        this.uetr = uetr;
        this.clrSysRef = clrSysRef;
    }

    public String getInstrId() {
        return instrId;
    }

    public void setInstrId(String instrId) {
        this.instrId = instrId;
    }

    public String getEndToEndId() {
        return endToEndId;
    }

    public void setEndToEndId(String endToEndId) {
        this.endToEndId = endToEndId;
    }

    public String getTxId() {
        return txId;
    }

    public void setTxId(String txId) {
        this.txId = txId;
    }

    public UUID getUetr() {
        return uetr;
    }

    public void setUetr(UUID uetr) {
        this.uetr = uetr;
    }

    public String getClrSysRef() {
        return clrSysRef;
    }

    public void setClrSysRef(String clrSysRef) {
        this.clrSysRef = clrSysRef;
    }

    @Override
    public String toString() {
        return "PaymentIdentification7{" +
                "instrId='" + instrId + '\'' +
                ", endToEndId='" + endToEndId + '\'' +
                ", txId='" + txId + '\'' +
                ", uetr=" + uetr +
                ", clrSysRef='" + clrSysRef + '\'' +
                '}';
    }
}
