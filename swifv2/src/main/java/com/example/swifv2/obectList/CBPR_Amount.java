package com.example.swifv2.obectList;
public class CBPR_Amount {
    private String Ccy;

    public CBPR_Amount() {
    }

    public CBPR_Amount(String ccy) {
        Ccy = ccy;
    }

    public String getCcy() {
        return Ccy;
    }

    public void setCcy(String ccy) {
        Ccy = ccy;
    }

    @Override
    public String toString() {
        return "CBPR_Amount{" +
                "Ccy='" + Ccy + '\'' +
                '}';
    }
}
