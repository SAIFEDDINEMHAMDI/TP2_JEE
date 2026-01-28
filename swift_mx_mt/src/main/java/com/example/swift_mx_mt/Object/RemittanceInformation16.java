package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class RemittanceInformation16 {

    private String ustrd;
    private List<StructuredRemittanceInformation16> strd;

    public RemittanceInformation16() {
        this.strd = new ArrayList<>();
    }

    public RemittanceInformation16(String ustrd, List<StructuredRemittanceInformation16> strd) {
        this.ustrd = ustrd;
        this.strd = strd;
    }

    public String getUstrd() {
        return ustrd;
    }

    public void setUstrd(String ustrd) {
        this.ustrd = ustrd;
    }

    public List<StructuredRemittanceInformation16> getStrd() {
        return strd;
    }

    public void setStrd(List<StructuredRemittanceInformation16> strd) {
        this.strd = strd;
    }

    public void addStrd(StructuredRemittanceInformation16 structuredRemittanceInformation16) {
        this.strd.add(structuredRemittanceInformation16);
    }

    @Override
    public String toString() {
        return "RemittanceInformation16{" +
                "ustrd='" + ustrd + '\'' +
                ", strd=" + strd +
                '}';
    }
}
