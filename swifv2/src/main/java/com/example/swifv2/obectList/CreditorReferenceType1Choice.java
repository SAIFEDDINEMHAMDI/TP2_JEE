package com.example.swifv2.obectList;
public class CreditorReferenceType1Choice {
    private String Cd;
    private String Prtry;

    public CreditorReferenceType1Choice() {
    }

    public CreditorReferenceType1Choice(String cd, String prtry) {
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
        return "CreditorReferenceType1Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
