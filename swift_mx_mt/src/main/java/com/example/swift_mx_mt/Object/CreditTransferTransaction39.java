package com.example.swift_mx_mt.Object;

import java.sql.Date;
import java.util.List;

public class CreditTransferTransaction39 {

    private PaymentIdentification7 pmtId;
    private PaymentTypeInformation28 pmtTpInf;
    private CBPR_Amount intrBkSttlmAmt;
    private Date intrBkSttlmDt;
    private String sttlmPrty;
    private SettlementDateTimeIndication1 sttlmTmIndctn;
    private SettlementTimeRequest2 sttlmTmReq;
    private CBPR_Amount instdAmt;
    private String xchgRateBaseOneRate;
    private String chrgBr;
    private List<Charges7> chrgsInf;
    private BranchAndFinancialInstitutionIdentification6 prvsInstgAgt1;
    private CashAccount38 prvsInstgAgt1Acct;
    private BranchAndFinancialInstitutionIdentification6 prvsInstgAgt2;
    private CashAccount38 prvsInstgAgt2Acct;
    private BranchAndFinancialInstitutionIdentification6 prvsInstgAgt3;
    private CashAccount38 prvsInstgAgt3Acct;
    private BranchAndFinancialInstitutionIdentification6 instgAgt;
    private BranchAndFinancialInstitutionIdentification6 instdAgt;
    private BranchAndFinancialInstitutionIdentification6 intrmyAgt1;
    private CashAccount38 intrmyAgt1Acct;
    private BranchAndFinancialInstitutionIdentification6 intrmyAgt2;
    private CashAccount38 intrmyAgt2Acct;
    private BranchAndFinancialInstitutionIdentification6 intrmyAgt3;
    private CashAccount38 intrmyAgt3Acct;
    private PartyIdentification135 ultmtDbtr;
    private PartyIdentification135 initgPty;
    private PartyIdentification135 dbtr;
    private CashAccount38 dbtrAcct;
    private BranchAndFinancialInstitutionIdentification6 dbtrAgt;
    private CashAccount38 dbtrAgtAcct;
    private BranchAndFinancialInstitutionIdentification6 cdtrAgt;
    private CashAccount38 cdtrAgtAcct;
    private PartyIdentification135 cdtr;
    private CashAccount38 cdtrAcct;
    private PartyIdentification135 ultmtCdtr;
    private String instrForCdtrAgt; // InstructionForCreditorAgent1 est souvent une String
    private String instrForNxtAgt; // InstructionForNextAgent1 est souvent une String
    private Purpose2Choice purp;
    private List<RegulatoryReporting3> rgltryRptg;
    private List<RemittanceLocation7> rltdRmtInf;
    private RemittanceInformation16 rmtInf;

    // Constructeurs (par défaut et paramétré)

    public CreditTransferTransaction39() {
    }

    public CreditTransferTransaction39(PaymentIdentification7 pmtId, PaymentTypeInformation28 pmtTpInf, CBPR_Amount intrBkSttlmAmt, Date intrBkSttlmDt, String sttlmPrty, SettlementDateTimeIndication1 sttlmTmIndctn, SettlementTimeRequest2 sttlmTmReq, CBPR_Amount instdAmt, String xchgRateBaseOneRate, String chrgBr, List<Charges7> chrgsInf, BranchAndFinancialInstitutionIdentification6 prvsInstgAgt1, CashAccount38 prvsInstgAgt1Acct, BranchAndFinancialInstitutionIdentification6 prvsInstgAgt2, CashAccount38 prvsInstgAgt2Acct, BranchAndFinancialInstitutionIdentification6 prvsInstgAgt3, CashAccount38 prvsInstgAgt3Acct, BranchAndFinancialInstitutionIdentification6 instgAgt, BranchAndFinancialInstitutionIdentification6 instdAgt, BranchAndFinancialInstitutionIdentification6 intrmyAgt1, CashAccount38 intrmyAgt1Acct, BranchAndFinancialInstitutionIdentification6 intrmyAgt2, CashAccount38 intrmyAgt2Acct, BranchAndFinancialInstitutionIdentification6 intrmyAgt3, CashAccount38 intrmyAgt3Acct, PartyIdentification135 ultmtDbtr, PartyIdentification135 initgPty, PartyIdentification135 dbtr, CashAccount38 dbtrAcct, BranchAndFinancialInstitutionIdentification6 dbtrAgt, CashAccount38 dbtrAgtAcct, BranchAndFinancialInstitutionIdentification6 cdtrAgt, CashAccount38 cdtrAgtAcct, PartyIdentification135 cdtr, CashAccount38 cdtrAcct, PartyIdentification135 ultmtCdtr, String instrForCdtrAgt, String instrForNxtAgt, Purpose2Choice purp, List<RegulatoryReporting3> rgltryRptg, List<RemittanceLocation7> rltdRmtInf, RemittanceInformation16 rmtInf) {
        this.pmtId = pmtId;
        this.pmtTpInf = pmtTpInf;
        this.intrBkSttlmAmt = intrBkSttlmAmt;
        this.intrBkSttlmDt = intrBkSttlmDt;
        this.sttlmPrty = sttlmPrty;
        this.sttlmTmIndctn = sttlmTmIndctn;
        this.sttlmTmReq = sttlmTmReq;
        this.instdAmt = instdAmt;
        this.xchgRateBaseOneRate = xchgRateBaseOneRate;
        this.chrgBr = chrgBr;
        this.chrgsInf = chrgsInf;
        this.prvsInstgAgt1 = prvsInstgAgt1;
        this.prvsInstgAgt1Acct = prvsInstgAgt1Acct;
        this.prvsInstgAgt2 = prvsInstgAgt2;
        this.prvsInstgAgt2Acct = prvsInstgAgt2Acct;
        this.prvsInstgAgt3 = prvsInstgAgt3;
        this.prvsInstgAgt3Acct = prvsInstgAgt3Acct;
        this.instgAgt = instgAgt;
        this.instdAgt = instdAgt;
        this.intrmyAgt1 = intrmyAgt1;
        this.intrmyAgt1Acct = intrmyAgt1Acct;
        this.intrmyAgt2 = intrmyAgt2;
        this.intrmyAgt2Acct = intrmyAgt2Acct;
        this.intrmyAgt3 = intrmyAgt3;
        this.intrmyAgt3Acct = intrmyAgt3Acct;
        this.ultmtDbtr = ultmtDbtr;
        this.initgPty = initgPty;
        this.dbtr = dbtr;
        this.dbtrAcct = dbtrAcct;
        this.dbtrAgt = dbtrAgt;
        this.dbtrAgtAcct = dbtrAgtAcct;
        this.cdtrAgt = cdtrAgt;
        this.cdtrAgtAcct = cdtrAgtAcct;
        this.cdtr = cdtr;
        this.cdtrAcct = cdtrAcct;
        this.ultmtCdtr = ultmtCdtr;
        this.instrForCdtrAgt = instrForCdtrAgt;
        this.instrForNxtAgt = instrForNxtAgt;
        this.purp = purp;
        this.rgltryRptg = rgltryRptg;
        this.rltdRmtInf = rltdRmtInf;
        this.rmtInf = rmtInf;
    }

    // Getters et Setters

    public PaymentIdentification7 getPmtId() {
        return pmtId;
    }

    public void setPmtId(PaymentIdentification7 pmtId) {
        this.pmtId = pmtId;
    }

    public PaymentTypeInformation28 getPmtTpInf() {
        return pmtTpInf;
    }

    public void setPmtTpInf(PaymentTypeInformation28 pmtTpInf) {
        this.pmtTpInf = pmtTpInf;
    }

    public CBPR_Amount getIntrBkSttlmAmt() {
        return intrBkSttlmAmt;
    }

    public void setIntrBkSttlmAmt(CBPR_Amount intrBkSttlmAmt) {
        this.intrBkSttlmAmt = intrBkSttlmAmt;
    }

    public Date getIntrBkSttlmDt() {
        return intrBkSttlmDt;
    }

    public void setIntrBkSttlmDt(Date intrBkSttlmDt) {
        this.intrBkSttlmDt = intrBkSttlmDt;
    }

    public String getSttlmPrty() {
        return sttlmPrty;
    }

    public void setSttlmPrty(String sttlmPrty) {
        this.sttlmPrty = sttlmPrty;
    }

    public SettlementDateTimeIndication1 getSttlmTmIndctn() {
        return sttlmTmIndctn;
    }

    public void setSttlmTmIndctn(SettlementDateTimeIndication1 sttlmTmIndctn) {
        this.sttlmTmIndctn = sttlmTmIndctn;
    }

    public SettlementTimeRequest2 getSttlmTmReq() {
        return sttlmTmReq;
    }

    public void setSttlmTmReq(SettlementTimeRequest2 sttlmTmReq) {
        this.sttlmTmReq = sttlmTmReq;
    }

    public CBPR_Amount getInstdAmt() {
        return instdAmt;
    }

    public void setInstdAmt(CBPR_Amount instdAmt) {
        this.instdAmt = instdAmt;
    }

    public String getXchgRateBaseOneRate() {
        return xchgRateBaseOneRate;
    }

    public void setXchgRateBaseOneRate(String xchgRateBaseOneRate) {
        this.xchgRateBaseOneRate = xchgRateBaseOneRate;
    }

    public String getChrgBr() {
        return chrgBr;
    }

    public void setChrgBr(String chrgBr) {
        this.chrgBr = chrgBr;
    }

    public List<Charges7> getChrgsInf() {
        return chrgsInf;
    }

    public void setChrgsInf(List<Charges7> chrgsInf) {
        this.chrgsInf = chrgsInf;
    }

    public BranchAndFinancialInstitutionIdentification6 getPrvsInstgAgt1() {
        return prvsInstgAgt1;
    }

    public void setPrvsInstgAgt1(BranchAndFinancialInstitutionIdentification6 prvsInstgAgt1) {
        this.prvsInstgAgt1 = prvsInstgAgt1;
    }

    public CashAccount38 getPrvsInstgAgt1Acct() {
        return prvsInstgAgt1Acct;
    }

    public void setPrvsInstgAgt1Acct(CashAccount38 prvsInstgAgt1Acct) {
        this.prvsInstgAgt1Acct = prvsInstgAgt1Acct;
    }

    public BranchAndFinancialInstitutionIdentification6 getPrvsInstgAgt2() {
        return prvsInstgAgt2;
    }

    public void setPrvsInstgAgt2(BranchAndFinancialInstitutionIdentification6 prvsInstgAgt2) {
        this.prvsInstgAgt2 = prvsInstgAgt2;
    }

    public CashAccount38 getPrvsInstgAgt2Acct() {
        return prvsInstgAgt2Acct;
    }

    public void setPrvsInstgAgt2Acct(CashAccount38 prvsInstgAgt2Acct) {
        this.prvsInstgAgt2Acct = prvsInstgAgt2Acct;
    }

    public BranchAndFinancialInstitutionIdentification6 getPrvsInstgAgt3() {
        return prvsInstgAgt3;
    }

    public void setPrvsInstgAgt3(BranchAndFinancialInstitutionIdentification6 prvsInstgAgt3) {
        this.prvsInstgAgt3 = prvsInstgAgt3;
    }

    public CashAccount38 getPrvsInstgAgt3Acct() {
        return prvsInstgAgt3Acct;
    }

    public void setPrvsInstgAgt3Acct(CashAccount38 prvsInstgAgt3Acct) {
        this.prvsInstgAgt3Acct = prvsInstgAgt3Acct;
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

    public BranchAndFinancialInstitutionIdentification6 getIntrmyAgt1() {
        return intrmyAgt1;
    }

    public void setIntrmyAgt1(BranchAndFinancialInstitutionIdentification6 intrmyAgt1) {
        this.intrmyAgt1 = intrmyAgt1;
    }

    public CashAccount38 getIntrmyAgt1Acct() {
        return intrmyAgt1Acct;
    }

    public void setIntrmyAgt1Acct(CashAccount38 intrmyAgt1Acct) {
        this.intrmyAgt1Acct = intrmyAgt1Acct;
    }

    public BranchAndFinancialInstitutionIdentification6 getIntrmyAgt2() {
        return intrmyAgt2;
    }

    public void setIntrmyAgt2(BranchAndFinancialInstitutionIdentification6 intrmyAgt2) {
        this.intrmyAgt2 = intrmyAgt2;
    }

    public CashAccount38 getIntrmyAgt2Acct() {
        return intrmyAgt2Acct;
    }

    public void setIntrmyAgt2Acct(CashAccount38 intrmyAgt2Acct) {
        this.intrmyAgt2Acct = intrmyAgt2Acct;
    }

    public BranchAndFinancialInstitutionIdentification6 getIntrmyAgt3() {
        return intrmyAgt3;
    }

    public void setIntrmyAgt3(BranchAndFinancialInstitutionIdentification6 intrmyAgt3) {
        this.intrmyAgt3 = intrmyAgt3;
    }

    public CashAccount38 getIntrmyAgt3Acct() {
        return intrmyAgt3Acct;
    }

    public void setIntrmyAgt3Acct(CashAccount38 intrmyAgt3Acct) {
        this.intrmyAgt3Acct = intrmyAgt3Acct;
    }

    public PartyIdentification135 getUltmtDbtr() {
        return ultmtDbtr;
    }

    public void setUltmtDbtr(PartyIdentification135 ultmtDbtr) {
        this.ultmtDbtr = ultmtDbtr;
    }

    public PartyIdentification135 getInitgPty() {
        return initgPty;
    }

    public void setInitgPty(PartyIdentification135 initgPty) {
        this.initgPty = initgPty;
    }

    public PartyIdentification135 getDbtr() {
        return dbtr;
    }

    public void setDbtr(PartyIdentification135 dbtr) {
        this.dbtr = dbtr;
    }

    public CashAccount38 getDbtrAcct() {
        return dbtrAcct;
    }

    public void setDbtrAcct(CashAccount38 dbtrAcct) {
        this.dbtrAcct = dbtrAcct;
    }

    public BranchAndFinancialInstitutionIdentification6 getDbtrAgt() {
        return dbtrAgt;
    }

    public void setDbtrAgt(BranchAndFinancialInstitutionIdentification6 dbtrAgt) {
        this.dbtrAgt = dbtrAgt;
    }

    public CashAccount38 getDbtrAgtAcct() {
        return dbtrAgtAcct;
    }

}
