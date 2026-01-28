package com.example.swifv2.obectList;
public class DiscountAmountAndType1 {
    private DiscountAmountType1Choice Tp;
    private ActiveOrHistoricCurrencyAndAmount Amt;

    public DiscountAmountAndType1() {
    }

    public DiscountAmountAndType1(DiscountAmountType1Choice tp, ActiveOrHistoricCurrencyAndAmount amt) {
        Tp = tp;
        Amt = amt;
    }

    public DiscountAmountType1Choice getTp() {
        return Tp;
    }

    public void setTp(DiscountAmountType1Choice tp) {
        Tp = tp;
    }

    public ActiveOrHistoricCurrencyAndAmount getAmt() {
        return Amt;
    }

    public void setAmt(ActiveOrHistoricCurrencyAndAmount amt) {
        Amt = amt;
    }

    @Override
    public String toString() {
        return "DiscountAmountAndType1{" +
                "Tp=" + Tp +
                ", Amt=" + Amt +
                '}';
    }
}
