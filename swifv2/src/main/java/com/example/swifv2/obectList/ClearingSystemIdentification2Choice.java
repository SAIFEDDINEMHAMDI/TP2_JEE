package com.example.swifv2.obectList;
public class ClearingSystemIdentification2Choice {
    private String Cd;
    private String Prtry;

    public ClearingSystemIdentification2Choice() {
    }

    public ClearingSystemIdentification2Choice(String cd, String prtry) {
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
        return "ClearingSystemIdentification2Choice{" +
                "Cd=" + Cd +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
