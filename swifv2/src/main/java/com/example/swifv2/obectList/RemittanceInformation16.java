package com.example.swifv2.obectList;
public class RemittanceInformation16 {
    private String Ustrd;
    private StructuredRemittanceInformation16 Strd;

    public RemittanceInformation16() {
    }

    public RemittanceInformation16(String ustrd, StructuredRemittanceInformation16 strd) {
        Ustrd = ustrd;
        Strd = strd;
    }

    public String getUstrd() {
        return Ustrd;
    }

    public void setUstrd(String ustrd) {
        Ustrd = ustrd;
    }

    public StructuredRemittanceInformation16 getStrd() {
        return Strd;
    }

    public void setStrd(StructuredRemittanceInformation16 strd) {
        Strd = strd;
    }

    @Override
    public String toString() {
        return "RemittanceInformation16{" +
                "Ustrd='" + Ustrd + '\'' +
                ", Strd=" + Strd +
                '}';
    }
}
