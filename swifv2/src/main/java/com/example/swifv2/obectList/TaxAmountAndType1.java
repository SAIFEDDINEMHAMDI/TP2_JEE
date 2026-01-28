package com.example.swifv2.obectList;
public class TaxAmountAndType1 {
    private TaxAmountType1Choice tp;
    private ActiveOrHistoricCurrencyAndAmount Amt;

    public TaxAmountAndType1(TaxAmountType1Choice tp, ActiveOrHistoricCurrencyAndAmount amt) {
        this.tp = tp;
        Amt = amt;
    }

    public TaxAmountAndType1() {
    }

    public TaxAmountType1Choice getTp() {
        return tp;
    }

    public void setTp(TaxAmountType1Choice tp) {
        this.tp = tp;
    }

    public ActiveOrHistoricCurrencyAndAmount getAmt() {
        return Amt;
    }

    public void setAmt(ActiveOrHistoricCurrencyAndAmount amt) {
        Amt = amt;
    }

    @Override
    public String toString() {
        return "TaxAmountAndType1{" +
                "tp=" + tp +
                ", Amt=" + Amt +
                '}';
    }
}
