package com.example.swift_mx_mt.Object;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

public class PaymentTransaction112 {
    private String RtrId;
    private OriginalGroupInformation29 OrgnlGrpInf;
    private String OrgnlInstrId;
    private String OrgnlEndToEndId;
    private String OrgnlTxId;
    private String OrgnlUETR;
    private String OrgnlClrSysRef;
    private CBPR_Amount OrgnlIntrBkSttlmAmt;
    private Date IntrBkSttlmDt;
    private String SttlmPrty;
    private SettlementDateTimeIndication1 SttlmTmIndctn;
    private CBPR_Amount RtrdInstdAmt;
    private String XchgRate;
    private String ChrgBr;
    private List<Charges7> ChrgsInf;
    private String ClrSysRef;
    private BranchAndFinancialInstitutionIdentification6 InstgAgt;
    private BranchAndFinancialInstitutionIdentification6 InstdAgt;
    private TransactionParties7 RtrChain;
    private PaymentReturnReason6 RtrRsnInf;
    private OriginalTransactionReference28 OrgnlTxRef;

    public PaymentTransaction112() {
    }

    public PaymentTransaction112(String rtrId, OriginalGroupInformation29 orgnlGrpInf, String orgnlInstrId, String orgnlEndToEndId, String orgnlTxId, String orgnlUETR, String orgnlClrSysRef, CBPR_Amount orgnlIntrBkSttlmAmt, Date intrBkSttlmDt, String sttlmPrty, SettlementDateTimeIndication1 sttlmTmIndctn, CBPR_Amount rtrdInstdAmt, String xchgRate, String chrgBr, List<Charges7> chrgsInf, String clrSysRef, BranchAndFinancialInstitutionIdentification6 instgAgt, BranchAndFinancialInstitutionIdentification6 instdAgt, TransactionParties7 rtrChain, PaymentReturnReason6 rtrRsnInf, OriginalTransactionReference28 orgnlTxRef) {
        RtrId = rtrId;
        OrgnlGrpInf = orgnlGrpInf;
        OrgnlInstrId = orgnlInstrId;
        OrgnlEndToEndId = orgnlEndToEndId;
        OrgnlTxId = orgnlTxId;
        OrgnlUETR = orgnlUETR;
        OrgnlClrSysRef = orgnlClrSysRef;
        OrgnlIntrBkSttlmAmt = orgnlIntrBkSttlmAmt;
        IntrBkSttlmDt = intrBkSttlmDt;
        SttlmPrty = sttlmPrty;
        SttlmTmIndctn = sttlmTmIndctn;
        RtrdInstdAmt = rtrdInstdAmt;
        XchgRate = xchgRate;
        ChrgBr = chrgBr;
        ChrgsInf = chrgsInf;
        ClrSysRef = clrSysRef;
        InstgAgt = instgAgt;
        InstdAgt = instdAgt;
        RtrChain = rtrChain;
        RtrRsnInf = rtrRsnInf;
        OrgnlTxRef = orgnlTxRef;
    }

    public String getRtrId() {
        return RtrId;
    }

    public void setRtrId(String rtrId) {
        RtrId = rtrId;
    }

    public OriginalGroupInformation29 getOrgnlGrpInf() {
        return OrgnlGrpInf;
    }

    public void setOrgnlGrpInf(OriginalGroupInformation29 orgnlGrpInf) {
        OrgnlGrpInf = orgnlGrpInf;
    }

    public String getOrgnlInstrId() {
        return OrgnlInstrId;
    }

    public void setOrgnlInstrId(String orgnlInstrId) {
        OrgnlInstrId = orgnlInstrId;
    }

    public String getOrgnlEndToEndId() {
        return OrgnlEndToEndId;
    }

    public void setOrgnlEndToEndId(String orgnlEndToEndId) {
        OrgnlEndToEndId = orgnlEndToEndId;
    }

    public String getOrgnlTxId() {
        return OrgnlTxId;
    }

    public void setOrgnlTxId(String orgnlTxId) {
        OrgnlTxId = orgnlTxId;
    }

    public String getOrgnlUETR() {
        return OrgnlUETR;
    }

    public void setOrgnlUETR(String orgnlUETR) {
        OrgnlUETR = orgnlUETR;
    }

    public String getOrgnlClrSysRef() {
        return OrgnlClrSysRef;
    }

    public void setOrgnlClrSysRef(String orgnlClrSysRef) {
        OrgnlClrSysRef = orgnlClrSysRef;
    }

    public CBPR_Amount getOrgnlIntrBkSttlmAmt() {
        return OrgnlIntrBkSttlmAmt;
    }

    public void setOrgnlIntrBkSttlmAmt(CBPR_Amount orgnlIntrBkSttlmAmt) {
        OrgnlIntrBkSttlmAmt = orgnlIntrBkSttlmAmt;
    }

    public Date getIntrBkSttlmDt() {
        return IntrBkSttlmDt;
    }

    public void setIntrBkSttlmDt(Date intrBkSttlmDt) {
        IntrBkSttlmDt = intrBkSttlmDt;
    }

    public String getSttlmPrty() {
        return SttlmPrty;
    }

    public void setSttlmPrty(String sttlmPrty) {
        SttlmPrty = sttlmPrty;
    }

    public SettlementDateTimeIndication1 getSttlmTmIndctn() {
        return SttlmTmIndctn;
    }

    public void setSttlmTmIndctn(SettlementDateTimeIndication1 sttlmTmIndctn) {
        SttlmTmIndctn = sttlmTmIndctn;
    }

    public CBPR_Amount getRtrdInstdAmt() {
        return RtrdInstdAmt;
    }

    public void setRtrdInstdAmt(CBPR_Amount rtrdInstdAmt) {
        RtrdInstdAmt = rtrdInstdAmt;
    }

    public String getXchgRate() {
        return XchgRate;
    }

    public void setXchgRate(String xchgRate) {
        XchgRate = xchgRate;
    }

    public String getChrgBr() {
        return ChrgBr;
    }

    public void setChrgBr(String chrgBr) {
        ChrgBr = chrgBr;
    }

    public List<Charges7> getChrgsInf() {
        return ChrgsInf;
    }

    public void setChrgsInf(List<Charges7> chrgsInf) {
        ChrgsInf = chrgsInf;
    }

    public String getClrSysRef() {
        return ClrSysRef;
    }

    public void setClrSysRef(String clrSysRef) {
        ClrSysRef = clrSysRef;
    }

    public BranchAndFinancialInstitutionIdentification6 getInstgAgt() {
        return InstgAgt;
    }

    public void setInstgAgt(BranchAndFinancialInstitutionIdentification6 instgAgt) {
        InstgAgt = instgAgt;
    }

    public BranchAndFinancialInstitutionIdentification6 getInstdAgt() {
        return InstdAgt;
    }

    public void setInstdAgt(BranchAndFinancialInstitutionIdentification6 instdAgt) {
        InstdAgt = instdAgt;
    }

    public TransactionParties7 getRtrChain() {
        return RtrChain;
    }

    public void setRtrChain(TransactionParties7 rtrChain) {
        RtrChain = rtrChain;
    }

    public PaymentReturnReason6 getRtrRsnInf() {
        return RtrRsnInf;
    }

    public void setRtrRsnInf(PaymentReturnReason6 rtrRsnInf) {
        RtrRsnInf = rtrRsnInf;
    }

    public OriginalTransactionReference28 getOrgnlTxRef() {
        return OrgnlTxRef;
    }

    public void setOrgnlTxRef(OriginalTransactionReference28 orgnlTxRef) {
        OrgnlTxRef = orgnlTxRef;
    }

    @Override
    public String toString() {
        return "PaymentTransaction112{" +
                "RtrId='" + RtrId + '\'' +
                ", OrgnlGrpInf=" + OrgnlGrpInf +
                ", OrgnlInstrId='" + OrgnlInstrId + '\'' +
                ", OrgnlEndToEndId='" + OrgnlEndToEndId + '\'' +
                ", OrgnlTxId='" + OrgnlTxId + '\'' +
                ", OrgnlUETR='" + OrgnlUETR + '\'' +
                ", OrgnlClrSysRef='" + OrgnlClrSysRef + '\'' +
                ", OrgnlIntrBkSttlmAmt=" + OrgnlIntrBkSttlmAmt +
                ", IntrBkSttlmDt=" + IntrBkSttlmDt +
                ", SttlmPrty='" + SttlmPrty + '\'' +
                ", SttlmTmIndctn=" + SttlmTmIndctn +
                ", RtrdInstdAmt=" + RtrdInstdAmt +
                ", XchgRate='" + XchgRate + '\'' +
                ", ChrgBr='" + ChrgBr + '\'' +
                ", ChrgsInf=" + ChrgsInf +
                ", ClrSysRef='" + ClrSysRef + '\'' +
                ", InstgAgt=" + InstgAgt +
                ", InstdAgt=" + InstdAgt +
                ", RtrChain=" + RtrChain +
                ", RtrRsnInf=" + RtrRsnInf +
                ", OrgnlTxRef=" + OrgnlTxRef +
                '}';
    }
}
