package com.example.swift_mx_mt.Object;

import java.util.List;

public class RegulatoryReporting3 {
    private String DbtCdtRptgInd;
    private RegulatoryAuthority2 Authrty;
    private List<StructuredRegulatoryReporting3> Dtls;

    public RegulatoryReporting3() {
    }

    public RegulatoryReporting3(String dbtCdtRptgInd, RegulatoryAuthority2 authrty, List<StructuredRegulatoryReporting3> dtls) {
        DbtCdtRptgInd = dbtCdtRptgInd;
        Authrty = authrty;
        Dtls = dtls;
    }

    public String getDbtCdtRptgInd() {
        return DbtCdtRptgInd;
    }

    public void setDbtCdtRptgInd(String dbtCdtRptgInd) {
        DbtCdtRptgInd = dbtCdtRptgInd;
    }

    public RegulatoryAuthority2 getAuthrty() {
        return Authrty;
    }

    public void setAuthrty(RegulatoryAuthority2 authrty) {
        Authrty = authrty;
    }

    public List<StructuredRegulatoryReporting3> getDtls() {
        return Dtls;
    }

    public void setDtls(List<StructuredRegulatoryReporting3> dtls) {
        Dtls = dtls;
    }

    @Override
    public String toString() {
        return "RegulatoryReporting3{" +
                "DbtCdtRptgInd='" + DbtCdtRptgInd + '\'' +
                ", Authrty=" + Authrty +
                ", Dtls=" + Dtls +
                '}';
    }
}
