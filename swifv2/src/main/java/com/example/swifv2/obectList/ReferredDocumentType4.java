package com.example.swifv2.obectList;

public class ReferredDocumentType4 {
    private ReferredDocumentType3Choice CdOrPrtry;
    private String Issr;

    public ReferredDocumentType4() {
    }

    public ReferredDocumentType4(ReferredDocumentType3Choice cdOrPrtry, String issr) {
        CdOrPrtry = cdOrPrtry;
        Issr = issr;
    }

    public ReferredDocumentType3Choice getCdOrPrtry() {
        return CdOrPrtry;
    }

    public void setCdOrPrtry(ReferredDocumentType3Choice cdOrPrtry) {
        CdOrPrtry = cdOrPrtry;
    }

    public String getIssr() {
        return Issr;
    }

    public void setIssr(String issr) {
        Issr = issr;
    }
}
