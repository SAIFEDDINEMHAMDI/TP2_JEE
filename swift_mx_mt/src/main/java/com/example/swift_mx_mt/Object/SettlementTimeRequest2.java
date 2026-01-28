package com.example.swift_mx_mt.Object;

import java.time.LocalTime;

public class SettlementTimeRequest2 {

    private LocalTime clsTm;
    private LocalTime tillTm;
    private LocalTime frTm;
    private LocalTime rjctTm;

    public SettlementTimeRequest2() {
    }

    public SettlementTimeRequest2(LocalTime clsTm, LocalTime tillTm, LocalTime frTm, LocalTime rjctTm) {
        this.clsTm = clsTm;
        this.tillTm = tillTm;
        this.frTm = frTm;
        this.rjctTm = rjctTm;
    }

    public LocalTime getClsTm() {
        return clsTm;
    }

    public void setClsTm(LocalTime clsTm) {
        this.clsTm = clsTm;
    }

    public LocalTime getTillTm() {
        return tillTm;
    }

    public void setTillTm(LocalTime tillTm) {
        this.tillTm = tillTm;
    }

    public LocalTime getFrTm() {
        return frTm;
    }

    public void setFrTm(LocalTime frTm) {
        this.frTm = frTm;
    }

    public LocalTime getRjctTm() {
        return rjctTm;
    }

    public void setRjctTm(LocalTime rjctTm) {
        this.rjctTm = rjctTm;
    }

    @Override
    public String toString() {
        return "SettlementTimeRequest2{" +
                "clsTm=" + clsTm +
                ", tillTm=" + tillTm +
                ", frTm=" + frTm +
                ", rjctTm=" + rjctTm +
                '}';
    }
}
