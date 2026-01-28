package com.example.swifv2.obectList;
public class CreditorReferenceType2 {
    private CreditorReferenceType1Choice CdOrPrtry;
    private String Issr;

    public CreditorReferenceType2() {
    }

    public CreditorReferenceType2(CreditorReferenceType1Choice cdOrPrtry, String issr) {
        CdOrPrtry = cdOrPrtry;
        Issr = issr;
    }

    public CreditorReferenceType1Choice getCdOrPrtry() {
        return CdOrPrtry;
    }

    public void setCdOrPrtry(CreditorReferenceType1Choice cdOrPrtry) {
        CdOrPrtry = cdOrPrtry;
    }

    public String getIssr() {
        return Issr;
    }

    public void setIssr(String issr) {
        Issr = issr;
    }

    @Override
    public String toString() {
        return "CreditorReferenceType2{" +
                "CdOrPrtry=" + CdOrPrtry +
                ", Issr='" + Issr + '\'' +
                '}';
    }
}
