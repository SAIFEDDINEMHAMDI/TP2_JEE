package com.example.swifv2.obectList;
public class TaxParty1 {
    private String TaxId;
    private String RegnId;
    private String TaxTp;

    public TaxParty1() {
    }

    public TaxParty1(String taxId, String regnId, String taxTp) {
        TaxId = taxId;
        RegnId = regnId;
        TaxTp = taxTp;
    }

    public String getTaxId() {
        return TaxId;
    }

    public void setTaxId(String taxId) {
        TaxId = taxId;
    }

    public String getRegnId() {
        return RegnId;
    }

    public void setRegnId(String regnId) {
        RegnId = regnId;
    }

    public String getTaxTp() {
        return TaxTp;
    }

    public void setTaxTp(String taxTp) {
        TaxTp = taxTp;
    }

    @Override
    public String toString() {
        return "TaxParty1{" +
                "TaxId='" + TaxId + '\'' +
                ", RegnId='" + RegnId + '\'' +
                ", TaxTp='" + TaxTp + '\'' +
                '}';
    }
}
