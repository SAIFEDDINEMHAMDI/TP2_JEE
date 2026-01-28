package com.example.swift_mx_mt.Object;

public class ReferredDocumentType3Choice {

    private String cd; // Type is DocumentType6Code, using String for simplicity
    private String prtry;

    public ReferredDocumentType3Choice() {
    }

    public ReferredDocumentType3Choice(String cd, String prtry) {
        this.cd = cd;
        this.prtry = prtry;
    }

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

    @Override
    public String toString() {
        return "ReferredDocumentType3Choice{" +
                "cd='" + cd + '\'' +
                ", prtry='" + prtry + '\'' +
                '}';
    }
}
