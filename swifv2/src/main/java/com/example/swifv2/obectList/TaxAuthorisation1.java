package com.example.swifv2.obectList;
public class TaxAuthorisation1 {
    private String Titl;
    private String Nm;

    public TaxAuthorisation1() {
    }

    public TaxAuthorisation1(String titl, String nm) {
        Titl = titl;
        Nm = nm;
    }

    public String getTitl() {
        return Titl;
    }

    public void setTitl(String titl) {
        Titl = titl;
    }

    public String getNm() {
        return Nm;
    }

    public void setNm(String nm) {
        Nm = nm;
    }

    @Override
    public String toString() {
        return "TaxAuthorisation1{" +
                "Titl='" + Titl + '\'' +
                ", Nm='" + Nm + '\'' +
                '}';
    }
}
