package com.example.swifv2.obectList;
import java.util.List;

public class RemittanceAmount2 {
    private ActiveOrHistoricCurrencyAndAmount DuePyblAmt;
    private List<DiscountAmountAndType1> DscntApldAmt;
    private ActiveOrHistoricCurrencyAndAmount CdtNoteAmt;
    private List<TaxAmountAndType1> TaxAmt;
    private List<DocumentAdjustment1> AdjstmntAmtAndRsn;
    private ActiveOrHistoricCurrencyAndAmount RmtdAmt;

    public RemittanceAmount2() {
    }

    public RemittanceAmount2(ActiveOrHistoricCurrencyAndAmount duePyblAmt, List<DiscountAmountAndType1> dscntApldAmt, ActiveOrHistoricCurrencyAndAmount cdtNoteAmt, List<TaxAmountAndType1> taxAmt, List<DocumentAdjustment1> adjstmntAmtAndRsn, ActiveOrHistoricCurrencyAndAmount rmtdAmt) {
        DuePyblAmt = duePyblAmt;
        DscntApldAmt = dscntApldAmt;
        CdtNoteAmt = cdtNoteAmt;
        TaxAmt = taxAmt;
        AdjstmntAmtAndRsn = adjstmntAmtAndRsn;
        RmtdAmt = rmtdAmt;
    }

    public ActiveOrHistoricCurrencyAndAmount getDuePyblAmt() {
        return DuePyblAmt;
    }

    public void setDuePyblAmt(ActiveOrHistoricCurrencyAndAmount duePyblAmt) {
        DuePyblAmt = duePyblAmt;
    }

    public List<DiscountAmountAndType1> getDscntApldAmt() {
        return DscntApldAmt;
    }

    public void setDscntApldAmt(List<DiscountAmountAndType1> dscntApldAmt) {
        DscntApldAmt = dscntApldAmt;
    }

    public ActiveOrHistoricCurrencyAndAmount getCdtNoteAmt() {
        return CdtNoteAmt;
    }

    public void setCdtNoteAmt(ActiveOrHistoricCurrencyAndAmount cdtNoteAmt) {
        CdtNoteAmt = cdtNoteAmt;
    }

    public List<TaxAmountAndType1> getTaxAmt() {
        return TaxAmt;
    }

    public void setTaxAmt(List<TaxAmountAndType1> taxAmt) {
        TaxAmt = taxAmt;
    }

    public List<DocumentAdjustment1> getAdjstmntAmtAndRsn() {
        return AdjstmntAmtAndRsn;
    }

    public void setAdjstmntAmtAndRsn(List<DocumentAdjustment1> adjstmntAmtAndRsn) {
        AdjstmntAmtAndRsn = adjstmntAmtAndRsn;
    }

    public ActiveOrHistoricCurrencyAndAmount getRmtdAmt() {
        return RmtdAmt;
    }

    public void setRmtdAmt(ActiveOrHistoricCurrencyAndAmount rmtdAmt) {
        RmtdAmt = rmtdAmt;
    }

    @Override
    public String toString() {
        return "RemittanceAmount2{" +
                "DuePyblAmt=" + DuePyblAmt +
                ", DscntApldAmt=" + DscntApldAmt +
                ", CdtNoteAmt=" + CdtNoteAmt +
                ", TaxAmt=" + TaxAmt +
                ", AdjstmntAmtAndRsn=" + AdjstmntAmtAndRsn +
                ", RmtdAmt=" + RmtdAmt +
                '}';
    }
}
