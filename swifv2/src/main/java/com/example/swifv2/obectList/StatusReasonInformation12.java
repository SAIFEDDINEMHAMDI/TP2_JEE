package com.example.swifv2.obectList;
import java.util.ArrayList;
import java.util.List;

public class StatusReasonInformation12 {
    // Party that issues the status
    private PartyIdentification135 orgtr;
    // Specifies the reason for the status report
    private StatusReason6Choice rsn;
    // Up to 2 pieces of additional information (max length 105 each)
    private List<String> addtlInf;

    public StatusReasonInformation12() {
        this.addtlInf = new ArrayList<>();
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
        if (addtlInf != null && addtlInf.size() <= 2) {
            this.addtlInf = addtlInf;
        } else if (addtlInf != null) {
            throw new IllegalArgumentException("addtlInf can contain at most 2 elements");
        }
    }

    public void addAdditionalInformation(String info) {
        if (this.addtlInf.size() < 2) {
            this.addtlInf.add(info);
        } else {
            throw new IllegalStateException("Cannot add more than 2 elements to addtlInf");
        }
    }

    @Override
    public String toString() {
        return "StatusReasonInformation12{" +
                "orgtr=" + orgtr +
                ", rsn=" + rsn +
                ", addtlInf=" + addtlInf +
                '}';
    }
}
