package com.example.swift_mx_mt.Object;

public class DocumentLineType1Choice {

    private String cd; // Type is ExternalDocumentLineType1Code, using String for simplicity
    private String prtry;

    public DocumentLineType1Choice() {
    }

    public DocumentLineType1Choice(String cd, String prtry) {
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
        return "DocumentLineType1Choice{" +
                "cd='" + cd + '\'' +
                ", prtry='" + prtry + '\'' +
                '}';
    }
}
