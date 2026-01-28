package com.example.swift_mx_mt.Object;

import java.util.List;

public class PaymentReturnReason6 {
    private PartyIdentification135 orgtr;
    private ReturnReason5Choice rsn;
    private List<String> addtlInf;

    // Default constructor
    public PaymentReturnReason6() {
        this.orgtr = new PartyIdentification135();
        this.rsn = new ReturnReason5Choice();
        this.addtlInf = null;
    }

    // Constructor with all fields
    public PaymentReturnReason6(PartyIdentification135 orgtr, ReturnReason5Choice rsn, List<String> addtlInf) {
        this.orgtr = orgtr;
        this.rsn = rsn;
        this.addtlInf = addtlInf;
    }

    // Getter for Orgtr
    public PartyIdentification135 getOrgtr() {
        return orgtr;
    }

    // Setter for Orgtr
    public void setOrgtr(PartyIdentification135 orgtr) {
        this.orgtr = orgtr;
    }

    // Getter for Rsn
    public ReturnReason5Choice getRsn() {
        return rsn;
    }

    // Setter for Rsn
    public void setRsn(ReturnReason5Choice rsn) {
        this.rsn = rsn;
    }

    // Getter for AddtlInf
    public List<String> getAddtlInf() {
        return addtlInf;
    }

    // Setter for AddtlInf
    public void setAddtlInf(List<String> addtlInf) {
        this.addtlInf = addtlInf;
    }

    @Override
    public String toString() {
        return "PaymentReturnReason6{" +
               "orgtr=" + orgtr +
               ", rsn=" + rsn +
               ", addtlInf='" + addtlInf + '\'' +
               '}';
    }


    // Nested class for ReturnReason5Choice



}
