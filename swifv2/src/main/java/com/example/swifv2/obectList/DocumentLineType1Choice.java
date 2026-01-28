package com.example.swifv2.obectList;
public class DocumentLineType1Choice {
    private String Cd;
    private String Prtry;

    public DocumentLineType1Choice() {
    }

    public DocumentLineType1Choice(String cd, String prtry) {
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
        return "DocumentLineType1Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }

}
