package com.example.swift_mx_mt.Object;

public class PaymentTransaction110 {

    private OriginalGroupInformation29 orgnlGrpInf; // Original Group Information
    private String orgnlInstrId; // Original Instruction Identification
    private String orgnlEndToEndId; // Original End-To-End Identification
    private String orgnlTxId; // Original Transaction Identification
    private String orgnlUETR; // Original UETR
    private String txSts; // Transaction Status
    private StatusReasonInformation12 stsRsnInf; // Status Reason Information
    private String fctvIntrBkSttlmDt; // Effective Interbank Settlement Date
    private String clrSysRef; // Clearing System Reference
    private BranchAndFinancialInstitutionIdentification6 instgAgt; // Instructing Agent
    private BranchAndFinancialInstitutionIdentification6 instdAgt; // Instructed Agent

    // Constructor
    public PaymentTransaction110() {
    }

    // Getters and Setters

    public OriginalGroupInformation29 getOrgnlGrpInf() {
        return orgnlGrpInf;
    }

    public void setOrgnlGrpInf(OriginalGroupInformation29  orgnlGrpInf) {
        this.orgnlGrpInf = orgnlGrpInf;
    }

    public String getOrgnlInstrId() {
        return orgnlInstrId;
    }

    public void setOrgnlInstrId(String orgnlInstrId) {
        this.orgnlInstrId = orgnlInstrId;
    }

    public String getOrgnlEndToEndId() {
        return orgnlEndToEndId;
    }

    public void setOrgnlEndToEndId(String orgnlEndToEndId) {
        this.orgnlEndToEndId = orgnlEndToEndId;
    }

    public String getOrgnlTxId() {
        return orgnlTxId;
    }

    public void setOrgnlTxId(String orgnlTxId) {
        this.orgnlTxId = orgnlTxId;
    }

    public String getOrgnlUETR() {
        return orgnlUETR;
    }

    public void setOrgnlUETR(String orgnlUETR) {
        this.orgnlUETR = orgnlUETR;
    }

    public String getTxSts() {
        return txSts;
    }

    public void setTxSts(String txSts) {
        this.txSts = txSts;
    }

    public StatusReasonInformation12 getStsRsnInf() {
        return stsRsnInf;
    }

    public void setStsRsnInf(StatusReasonInformation12 stsRsnInf) {
        this.stsRsnInf = stsRsnInf;
    }

    public String getFctvIntrBkSttlmDt() {
        return fctvIntrBkSttlmDt;
    }

    public void setFctvIntrBkSttlmDt(String fctvIntrBkSttlmDt) {
        this.fctvIntrBkSttlmDt = fctvIntrBkSttlmDt;
    }

    public String getClrSysRef() {
        return clrSysRef;
    }

    public void setClrSysRef(String clrSysRef) {
        this.clrSysRef = clrSysRef;
    }

    public BranchAndFinancialInstitutionIdentification6 getInstgAgt() {
        return instgAgt;
    }

    public void setInstgAgt(BranchAndFinancialInstitutionIdentification6 instgAgt) {
        this.instgAgt = instgAgt;
    }

    public BranchAndFinancialInstitutionIdentification6 getInstdAgt() {
        return instdAgt;
    }

    public void setInstdAgt(BranchAndFinancialInstitutionIdentification6 instdAgt) {
        this.instdAgt = instdAgt;
    }
}
