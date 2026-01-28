package com.example.swifv2.obectList;
public class DocumentLineType1 {
    private DocumentLineType1Choice CdOrPrtry;
    private String Issr;

    public DocumentLineType1() {
    }

    public DocumentLineType1(DocumentLineType1Choice cdOrPrtry, String issr) {
        CdOrPrtry = cdOrPrtry;
        Issr = issr;
    }

    public DocumentLineType1Choice getCdOrPrtry() {
        return CdOrPrtry;
    }

    public void setCdOrPrtry(DocumentLineType1Choice cdOrPrtry) {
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
        return "DocumentLineType1{" +
                "CdOrPrtry=" + CdOrPrtry +
                ", Issr='" + Issr + '\'' +
                '}';
    }
}
