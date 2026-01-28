package com.example.swift_mx_mt.Object;

public class RegulatoryAuthority2 {
    private String Nm;
    private String Ctry;

    public RegulatoryAuthority2(String nm, String ctry) {
        Nm = nm;
        Ctry = ctry;
    }

    public RegulatoryAuthority2() {
    }

    public String getNm() {
        return Nm;
    }

    public void setNm(String nm) {
        Nm = nm;
    }

    public String getCtry() {
        return Ctry;
    }

    public void setCtry(String ctry) {
        Ctry = ctry;
    }

    @Override
    public String toString() {
        return "RegulatoryAuthority2{" +
                "Nm='" + Nm + '\'' +
                ", Ctry='" + Ctry + '\'' +
                '}';
    }
}
