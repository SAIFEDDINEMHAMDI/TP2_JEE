package com.example.swift_mx_mt.Object;

import java.util.List;

public class StatusReasonInformation12 {

    private PartyIdentification135 orgtr; // Originator
    private StatusReason6Choice rsn; // Reason
    private List<String> addtlInf; // Additional Information

    // Constructor
    public StatusReasonInformation12() {
    }

    // Getters and Setters

    public PartyIdentification135 getOrgtr() {
        return orgtr;
    }

    public void setOrgtr(PartyIdentification135 orgtr) {
        this.orgtr = orgtr;
    }

    public StatusReason6Choice getRsn() {
        return rsn;
    }

    public void setRsn(StatusReason6Choice rsn) {
        this.rsn = rsn;
    }

    public List<String> getAddtlInf() {
        return addtlInf;
    }

    public void setAddtlInf(List<String> addtlInf) {
        this.addtlInf = addtlInf;
    }
}
