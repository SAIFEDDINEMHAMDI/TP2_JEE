package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class RemittanceAmount3 {

    private ActiveOrHistoricCurrencyAndAmount duePyblAmt;
    private List<DiscountAmountAndType1> dscntApldAmt;
    private ActiveOrHistoricCurrencyAndAmount cdtNoteAmt;
    private List<TaxAmountAndType1> taxAmt;
    private List<DocumentAdjustment1> adjstmntAmtAndRsn;
    private ActiveOrHistoricCurrencyAndAmount rmtdAmt;

    public RemittanceAmount3() {
        this.dscntApldAmt = new ArrayList<>();
        this.taxAmt = new ArrayList<>();
        this.adjstmntAmtAndRsn = new ArrayList<>();
    }

    public RemittanceAmount3(ActiveOrHistoricCurrencyAndAmount duePyblAmt, List<DiscountAmountAndType1> dscntApldAmt, ActiveOrHistoricCurrencyAndAmount cdtNoteAmt, List<TaxAmountAndType1> taxAmt, List<DocumentAdjustment1> adjstmntAmtAndRsn, ActiveOrHistoricCurrencyAndAmount rmtdAmt) {
        this.duePyblAmt = duePyblAmt;
        this.dscntApldAmt = dscntApldAmt;
        this.cdtNoteAmt = cdtNoteAmt;
        this.taxAmt = taxAmt;
        this.adjstmntAmtAndRsn = adjstmntAmtAndRsn;
        this.rmtdAmt = rmtdAmt;
    }

    public ActiveOrHistoricCurrencyAndAmount getDuePyblAmt() {
        return duePyblAmt;
    }

    public void setDuePyblAmt(ActiveOrHistoricCurrencyAndAmount duePyblAmt) {
        this.duePyblAmt = duePyblAmt;
    }

    public List<DiscountAmountAndType1> getDscntApldAmt() {
        return dscntApldAmt;
    }

    public void setDscntApldAmt(List<DiscountAmountAndType1> dscntApldAmt) {
        this.dscntApldAmt = dscntApldAmt;
    }

    public void addDscntApldAmt(DiscountAmountAndType1 discountAmountAndType1) {
        this.dscntApldAmt.add(discountAmountAndType1);
    }

    public ActiveOrHistoricCurrencyAndAmount getCdtNoteAmt() {
        return cdtNoteAmt;
    }

    public void setCdtNoteAmt(ActiveOrHistoricCurrencyAndAmount cdtNoteAmt) {
        this.cdtNoteAmt = cdtNoteAmt;
    }

    public List<TaxAmountAndType1> getTaxAmt() {
        return taxAmt;
    }

    public void setTaxAmt(List<TaxAmountAndType1> taxAmt) {
        this.taxAmt = taxAmt;
    }

    public void addTaxAmt(TaxAmountAndType1 taxAmountAndType1) {
        this.taxAmt.add(taxAmountAndType1);
    }

    public List<DocumentAdjustment1> getAdjstmntAmtAndRsn() {
        return adjstmntAmtAndRsn;
    }

    public void setAdjstmntAmtAndRsn(List<DocumentAdjustment1> adjstmntAmtAndRsn) {
        this.adjstmntAmtAndRsn = adjstmntAmtAndRsn;
    }

    public void addAdjstmntAmtAndRsn(DocumentAdjustment1 documentAdjustment1) {
        this.adjstmntAmtAndRsn.add(documentAdjustment1);
    }

    public ActiveOrHistoricCurrencyAndAmount getRmtdAmt() {
        return rmtdAmt;
    }

    public void setRmtdAmt(ActiveOrHistoricCurrencyAndAmount rmtdAmt) {
        this.rmtdAmt = rmtdAmt;
    }

    @Override
    public String toString() {
        return "RemittanceAmount3{" +
                "duePyblAmt=" + duePyblAmt +
                ", dscntApldAmt=" + dscntApldAmt +
                ", cdtNoteAmt=" + cdtNoteAmt +
                ", taxAmt=" + taxAmt +
                ", adjstmntAmtAndRsn=" + adjstmntAmtAndRsn +
                ", rmtdAmt=" + rmtdAmt +
                '}';
    }
}
