package com.example.swift_mx_mt.Object;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReferredDocumentInformation7 {

    private ReferredDocumentType4 tp;
    private String nb;
    private LocalDate rltdDt;
    private List<DocumentLineInformation1> lineDtls;

    public ReferredDocumentInformation7() {
        this.lineDtls = new ArrayList<>();
    }

    public ReferredDocumentInformation7(ReferredDocumentType4 tp, String nb, LocalDate rltdDt, List<DocumentLineInformation1> lineDtls) {
        this.tp = tp;
        this.nb = nb;
        this.rltdDt = rltdDt;
        this.lineDtls = lineDtls;
    }

    public ReferredDocumentType4 getTp() {
        return tp;
    }

    public void setTp(ReferredDocumentType4 tp) {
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

    public List<DocumentLineInformation1> getLineDtls() {
        return lineDtls;
    }

    public void setLineDtls(List<DocumentLineInformation1> lineDtls) {
        this.lineDtls = lineDtls;
    }

    public void addLineDtls(DocumentLineInformation1 documentLineInformation1) {
        this.lineDtls.add(documentLineInformation1);
    }

    @Override
    public String toString() {
        return "ReferredDocumentInformation7{" +
                "tp=" + tp +
                ", nb='" + nb + '\'' +
                ", rltdDt=" + rltdDt +
                ", lineDtls=" + lineDtls +
                '}';
    }
}
