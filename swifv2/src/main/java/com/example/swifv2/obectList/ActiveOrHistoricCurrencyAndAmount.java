package com.example.swifv2.obectList;
public class ActiveOrHistoricCurrencyAndAmount {
    private String ccy;
    String Amount;

    public String getAmount() {
        return Amount;
    }

    public void setAmount(String amount) {
        Amount = amount;
    }

    public ActiveOrHistoricCurrencyAndAmount() {
    }

    public ActiveOrHistoricCurrencyAndAmount(String ccy) {
        this.ccy = ccy;
    }

    public ActiveOrHistoricCurrencyAndAmount(String ccy, String amount) {
        this.ccy = ccy;
        this.Amount = amount;
    }
    public String getCcy() {
        return ccy;
    }

    public void setCcy(String ccy) {
        this.ccy = ccy;
    }

    @Override
    public String toString() {
        return "ActiveOrHistoricCurrencyAndAmount{" +
                "ccy='" + ccy + '\'' +
                ", Amount='" + Amount + '\'' +
                '}';
    }
}
