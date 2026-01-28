package com.example.swifv2.obectList;
public class DocumentAdjustment1 {
    private String CdtDbtInd;
    private String Rsn;
    private String AddtlInf;

    public DocumentAdjustment1() {
    }

    public DocumentAdjustment1(String cdtDbtInd, String rsn, String addtlInf) {
        CdtDbtInd = cdtDbtInd;
        Rsn = rsn;
        AddtlInf = addtlInf;
    }

    public String getCdtDbtInd() {
        return CdtDbtInd;
    }

    public void setCdtDbtInd(String cdtDbtInd) {
        CdtDbtInd = cdtDbtInd;
    }

    public String getRsn() {
        return Rsn;
    }

    public void setRsn(String rsn) {
        Rsn = rsn;
    }

    public String getAddtlInf() {
        return AddtlInf;
    }

    public void setAddtlInf(String addtlInf) {
        AddtlInf = addtlInf;
    }

    @Override
    public String toString() {
        return "DocumentAdjustment1{" +
                "CdtDbtInd='" + CdtDbtInd + '\'' +
                ", Rsn='" + Rsn + '\'' +
                ", AddtlInf='" + AddtlInf + '\'' +
                '}';
    }
}
