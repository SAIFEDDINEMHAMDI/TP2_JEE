package com.example.swift_mx_mt.Object;

import java.util.Date;
import java.util.List;

public class StructuredRegulatoryReporting3 {

    private String tp;
    private Date dt;
    private String ctryCd;
    private CBPR_Amount amt;
    private List<String> inf;
    private String Cd;

    public String getTp() {
        return tp;
    }

    public void setTp(String tp) {
        this.tp = tp;
    }

    public Date getDt() {
        return dt;
    }

    public void setDt(Date dt) {
        this.dt = dt;
    }

    public String getCtryCd() {
        return ctryCd;
    }

    public void setCtryCd(String ctryCd) {
        this.ctryCd = ctryCd;
    }

    public CBPR_Amount getAmt() {
        return amt;
    }

    public void setAmt(CBPR_Amount amt) {
        this.amt = amt;
    }

    public List<String> getInf() {
        return inf;
    }

    public void setInf(List<String> inf) {
        this.inf = inf;
    }

    public String getCd() {
        return Cd;
    }

    public void setCd(String cd) {
        Cd = cd;
    }
}
