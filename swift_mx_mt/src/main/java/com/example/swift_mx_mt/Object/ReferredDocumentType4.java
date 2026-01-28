package com.example.swift_mx_mt.Object;

public class ReferredDocumentType4 {

    private ReferredDocumentType3Choice cdOrPrtry;
    private String issr;

    public ReferredDocumentType4() {
    }

    public ReferredDocumentType4(ReferredDocumentType3Choice cdOrPrtry, String issr) {
        this.cdOrPrtry = cdOrPrtry;
        this.issr = issr;
    }

    public ReferredDocumentType3Choice getCdOrPrtry() {
        return cdOrPrtry;
    }

    public void setCdOrPrtry(ReferredDocumentType3Choice cdOrPrtry) {
        this.cdOrPrtry = cdOrPrtry;
    }

    public String getIssr() {
        return issr;
    }

    public void setIssr(String issr) {
        this.issr = issr;
    }

    @Override
    public String toString() {
        return "ReferredDocumentType4{" +
                "cdOrPrtry=" + cdOrPrtry +
                ", issr='" + issr + '\'' +
                '}';
    }
}
