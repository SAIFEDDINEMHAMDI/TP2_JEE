package com.example.swift_mx_mt.Object;

import java.time.LocalDateTime;

public class SettlementDateTimeIndication1 {

    private LocalDateTime dbtDtTm;
    private LocalDateTime cdtDtTm;

    public SettlementDateTimeIndication1() {
    }

    public SettlementDateTimeIndication1(LocalDateTime dbtDtTm, LocalDateTime cdtDtTm) {
        this.dbtDtTm = dbtDtTm;
        this.cdtDtTm = cdtDtTm;
    }

    public LocalDateTime getDbtDtTm() {
        return dbtDtTm;
    }

    public void setDbtDtTm(LocalDateTime dbtDtTm) {
        this.dbtDtTm = dbtDtTm;
    }

    public LocalDateTime getCdtDtTm() {
        return cdtDtTm;
    }

    public void setCdtDtTm(LocalDateTime cdtDtTm) {
        this.cdtDtTm = cdtDtTm;
    }

    @Override
    public String toString() {
        return "SettlementDateTimeIndication1{" +
                "dbtDtTm=" + dbtDtTm +
                ", cdtDtTm=" + cdtDtTm +
                '}';
    }
}
