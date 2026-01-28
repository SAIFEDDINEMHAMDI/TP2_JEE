package com.example.swifv2.obectList;
import java.util.Date;
import java.util.List;

public class StructuredRegulatoryReporting3 {
    private String Tp;
    private Date Dt;
    private String Ctry;
    private String Cd;
    private CBPR_Amount Amt;
    private List<String> Inf;

    public StructuredRegulatoryReporting3() {
    }

    public StructuredRegulatoryReporting3(String tp, Date dt, String ctry, String cd, CBPR_Amount amt, List<String> inf) {
        Tp = tp;
        Dt = dt;
        Ctry = ctry;
        Cd = cd;
        Amt = amt;
        Inf = inf;
    }

    public String getTp() {
        return Tp;
    }

    public void setTp(String tp) {
        Tp = tp;
    }

    public Date getDt() {
        return Dt;
    }

    public void setDt(Date dt) {
        Dt = dt;
    }

    public String getCtry() {
        return Ctry;
    }

    public void setCtry(String ctry) {
        Ctry = ctry;
    }

    public String getCd() {
        return Cd;
    }

    public void setCd(String cd) {
        Cd = cd;
    }

    public CBPR_Amount getAmt() {
        return Amt;
    }

    public void setAmt(CBPR_Amount amt) {
        Amt = amt;
    }

    public List<String> getInf() {
        return Inf;
    }

    public void setInf(List<String> inf) {
        Inf = inf;
    }

    @Override
    public String toString() {
        return "StructuredRegulatoryReporting3{" +
                "Tp='" + Tp + '\'' +
                ", Dt=" + Dt +
                ", Ctry='" + Ctry + '\'' +
                ", Cd='" + Cd + '\'' +
                ", Amt=" + Amt +
                ", Inf=" + Inf +
                '}';
    }
}
