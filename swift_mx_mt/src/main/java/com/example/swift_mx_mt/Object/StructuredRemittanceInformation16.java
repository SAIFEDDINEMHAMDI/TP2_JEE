package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class StructuredRemittanceInformation16 {

    private List<ReferredDocumentInformation7> rfrdDocInf;
    private RemittanceAmount2 rfrdDocAmt;
    private CreditorReferenceInformation2 cdtrRefInf;
    private PartyIdentification135 invcr;
    private PartyIdentification135 invcee;
    private TaxInformation7 taxRmt;
    private Garnishment3 grnshmtRmt;
    private List<String> addtlRmtInf;

    public StructuredRemittanceInformation16() {
        this.rfrdDocInf = new ArrayList<>();
        this.addtlRmtInf = new ArrayList<>();
    }

    public StructuredRemittanceInformation16(List<ReferredDocumentInformation7> rfrdDocInf, RemittanceAmount2 rfrdDocAmt, CreditorReferenceInformation2 cdtrRefInf, PartyIdentification135 invcr, PartyIdentification135 invcee, TaxInformation7 taxRmt, Garnishment3 grnshmtRmt, List<String> addtlRmtInf) {
        this.rfrdDocInf = rfrdDocInf;
        this.rfrdDocAmt = rfrdDocAmt;
        this.cdtrRefInf = cdtrRefInf;
        this.invcr = invcr;
        this.invcee = invcee;
        this.taxRmt = taxRmt;
        this.grnshmtRmt = grnshmtRmt;
        this.addtlRmtInf = addtlRmtInf;
    }

    public List<ReferredDocumentInformation7> getRfrdDocInf() {
        return rfrdDocInf;
    }

    public void setRfrdDocInf(List<ReferredDocumentInformation7> rfrdDocInf) {
        this.rfrdDocInf = rfrdDocInf;
    }

    public void addRfrdDocInf(ReferredDocumentInformation7 referredDocumentInformation7) {
        this.rfrdDocInf.add(referredDocumentInformation7);
    }

    public RemittanceAmount2 getRfrdDocAmt() {
        return rfrdDocAmt;
    }

    public void setRfrdDocAmt(RemittanceAmount2 rfrdDocAmt) {
        this.rfrdDocAmt = rfrdDocAmt;
    }

    public CreditorReferenceInformation2 getCdtrRefInf() {
        return cdtrRefInf;
    }

    public void setCdtrRefInf(CreditorReferenceInformation2 cdtrRefInf) {
        this.cdtrRefInf = cdtrRefInf;
    }

    public PartyIdentification135 getInvcr() {
        return invcr;
    }

    public void setInvcr(PartyIdentification135 invcr) {
        this.invcr = invcr;
    }

    public PartyIdentification135 getInvcee() {
        return invcee;
    }

    public void setInvcee(PartyIdentification135 invcee) {
        this.invcee = invcee;
    }

    public TaxInformation7 getTaxRmt() {
        return taxRmt;
    }

    public void setTaxRmt(TaxInformation7 taxRmt) {
        this.taxRmt = taxRmt;
    }

    public Garnishment3 getGrnshmtRmt() {
        return grnshmtRmt;
    }

    public void setGrnshmtRmt(Garnishment3 grnshmtRmt) {
        this.grnshmtRmt = grnshmtRmt;
    }

    public List<String> getAddtlRmtInf() {
        return addtlRmtInf;
    }

    public void setAddtlRmtInf(List<String> addtlRmtInf) {
        this.addtlRmtInf = addtlRmtInf;
    }

    public void addAddtlRmtInf(String additionalRemittanceInformation) {
        this.addtlRmtInf.add(additionalRemittanceInformation);
    }

    @Override
    public String toString() {
        return "StructuredRemittanceInformation16{" +
                "rfrdDocInf=" + rfrdDocInf +
                ", rfrdDocAmt=" + rfrdDocAmt +
                ", cdtrRefInf=" + cdtrRefInf +
                ", invcr=" + invcr +
                ", invcee=" + invcee +
                ", taxRmt=" + taxRmt +
                ", grnshmtRmt=" + grnshmtRmt +
                ", addtlRmtInf=" + addtlRmtInf +
                '}';
    }
}
