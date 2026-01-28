package com.example.swift_mx_mt.Object;

public class RemittanceLocationData1 {

    private String mtd; // Type is RemittanceLocationMethod2Code, using String for simplicity
    private String elctrncAdr;
    private NameAndAddress16 pstlAdr;

    public RemittanceLocationData1() {
    }

    public RemittanceLocationData1(String mtd, String elctrncAdr, NameAndAddress16 pstlAdr) {
        this.mtd = mtd;
        this.elctrncAdr = elctrncAdr;
        this.pstlAdr = pstlAdr;
    }

    public String getMtd() {
        return mtd;
    }

    public void setMtd(String mtd) {
        this.mtd = mtd;
    }

    public String getElctrncAdr() {
        return elctrncAdr;
    }

    public void setElctrncAdr(String elctrncAdr) {
        this.elctrncAdr = elctrncAdr;
    }

    public NameAndAddress16 getPstlAdr() {
        return pstlAdr;
    }

    public void setPstlAdr(NameAndAddress16 pstlAdr) {
        this.pstlAdr = pstlAdr;
    }

    @Override
    public String toString() {
        return "RemittanceLocationData1{" +
                "mtd='" + mtd + '\'' +
                ", elctrncAdr='" + elctrncAdr + '\'' +
                ", pstlAdr=" + pstlAdr +
                '}';
    }
}
