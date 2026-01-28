package com.example.swift_mx_mt.Object;

public class OrganisationIdentificationSchemeName1Choice {
    private String Cd;
    private String Prtry;

    public OrganisationIdentificationSchemeName1Choice() {
    }

    public OrganisationIdentificationSchemeName1Choice(String cd, String prtry) {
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
        return "OrganisationIdentificationSchemeName1Choice{" +
                "Cd='" + Cd + '\'' +
                ", Prtry='" + Prtry + '\'' +
                '}';
    }
}
