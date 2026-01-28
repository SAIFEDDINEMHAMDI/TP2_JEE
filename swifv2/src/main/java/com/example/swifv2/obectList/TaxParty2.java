package com.example.swifv2.obectList;
public class TaxParty2 {
    private String TaxId;
    private String RegnId;
    private String TaxTp;
    private TaxAuthorisation1 Authstn;

    public TaxParty2() {
    }

    public TaxParty2(String taxId, String regnId, String taxTp, TaxAuthorisation1 authstn) {
        TaxId = taxId;
        RegnId = regnId;
        TaxTp = taxTp;
        Authstn = authstn;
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

    public TaxAuthorisation1 getAuthstn() {
        return Authstn;
    }

    public void setAuthstn(TaxAuthorisation1 authstn) {
        Authstn = authstn;
    }

    @Override
    public String toString() {
        return "TaxParty2{" +
                "TaxId='" + TaxId + '\'' +
                ", RegnId='" + RegnId + '\'' +
                ", TaxTp='" + TaxTp + '\'' +
                ", Authstn=" + Authstn +
                '}';
    }
}
