package com.example.swifv2.obectList;
public class ReferredDocumentType3Choice {
    private String Cd;
    private String Prtry;

    public ReferredDocumentType3Choice() {
    }

    public ReferredDocumentType3Choice(String cd, String prtry) {
        Cd = cd;
        Prtry = prtry;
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
        return "ReferredDocumentType3Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
