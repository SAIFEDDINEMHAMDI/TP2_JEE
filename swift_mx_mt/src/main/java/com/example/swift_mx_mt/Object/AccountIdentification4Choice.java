package com.example.swift_mx_mt.Object;

public class AccountIdentification4Choice {
    public String iban; // IBAN2007Identifier
    public GenericAccountIdentification1 othr;

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public GenericAccountIdentification1 getOthr() {
        return othr;
    }

    public void setOthr(GenericAccountIdentification1 othr) {
        this.othr = othr;
    }

    public AccountIdentification4Choice(String iban, GenericAccountIdentification1 othr) {
        super();
        this.iban = iban;
        this.othr = othr;
    }

    public AccountIdentification4Choice() {
        super();
    }
}
