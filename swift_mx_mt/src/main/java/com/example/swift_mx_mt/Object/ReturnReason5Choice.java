package com.example.swift_mx_mt.Object;

public  class ReturnReason5Choice {
    private String cd;
    private String prtry;

    public ReturnReason5Choice() {
        this.cd = null;
        this.prtry = null;
    }

    public ReturnReason5Choice(String cd) {
        this.cd = cd;
        this.prtry = null;
    }

    public ReturnReason5Choice(String cd, String prtry) {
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
        return "ReturnReason5Choice{" +
               "cd='" + cd + '\'' +
               ", prtry='" + prtry + '\'' +
               '}';
    }
}
