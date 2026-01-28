package com.example.swifv2.obectList;
public class DiscountAmountType1Choice {
    private String Cd;
    private String Prtry;

    public DiscountAmountType1Choice() {
    }

    public DiscountAmountType1Choice(String cd, String prtry) {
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
        return "DiscountAmountType1Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
