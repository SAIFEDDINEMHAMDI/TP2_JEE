package com.example.swift_mx_mt.Object;

public class NameAndAddress16 {

    private String nm;
    private PostalAddress24 adr;

    public NameAndAddress16() {
    }

    public NameAndAddress16(String nm, PostalAddress24 adr) {
        this.nm = nm;
        this.adr = adr;
    }

    public String getNm() {
        return nm;
    }

    public void setNm(String nm) {
        this.nm = nm;
    }

    public PostalAddress24 getAdr() {
        return adr;
    }

    public void setAdr(PostalAddress24 adr) {
        this.adr = adr;
    }

    @Override
    public String toString() {
        return "NameAndAddress16{" +
                "nm='" + nm + '\'' +
                ", adr=" + adr +
                '}';
    }
}
