package com.example.swifv2.obectList;
public class Purpose2Choice {
    private String Cd;
    private String Prtry;

    public Purpose2Choice() {
    }

    public Purpose2Choice(String cd, String prtry) {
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
        return "Purpose2Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
