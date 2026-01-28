package com.example.swift_mx_mt.Object;

import java.time.LocalDate;

public class DocumentLineIdentification1 {

    private DocumentLineType1 tp;
    private String nb;
    private LocalDate rltdDt;

    public DocumentLineIdentification1() {
    }

    public DocumentLineIdentification1(DocumentLineType1 tp, String nb, LocalDate rltdDt) {
        this.tp = tp;
        this.nb = nb;
        this.rltdDt = rltdDt;
    }

    public DocumentLineType1 getTp() {
        return tp;
    }

    public void setTp(DocumentLineType1 tp) {
        this.tp = tp;
    }

    public String getNb() {
        return nb;
    }

    public void setNb(String nb) {
        this.nb = nb;
    }

    public LocalDate getRltdDt() {
        return rltdDt;
    }

    public void setRltdDt(LocalDate rltdDt) {
        this.rltdDt = rltdDt;
    }

    @Override
    public String toString() {
        return "DocumentLineIdentification1{" +
                "tp=" + tp +
                ", nb='" + nb + '\'' +
                ", rltdDt=" + rltdDt +
                '}';
    }
}
