package com.example.swifv2.obectList;

public class UltimatePartyRecord {
    private PartyIdentification135 ultimateDebtor;
    private PartyIdentification135 ultimateCreditor;

    // Constructeur par défaut
    public UltimatePartyRecord() {
        this.ultimateDebtor = new PartyIdentification135();
        this.ultimateCreditor = new PartyIdentification135();
    }

    // Getters et setters
    public PartyIdentification135 getUltimateDebtor() {
        return ultimateDebtor;
    }

    public void setUltimateDebtor(PartyIdentification135 ultimateDebtor) {
        this.ultimateDebtor = ultimateDebtor;
    }

    public PartyIdentification135 getUltimateCreditor() {
        return ultimateCreditor;
    }

    public void setUltimateCreditor(PartyIdentification135 ultimateCreditor) {
        this.ultimateCreditor = ultimateCreditor;
    }

    @Override
    public String toString() {
        return "UltimatePartyRecord{" +
                "ultimateDebtor=" + ultimateDebtor +
                ", ultimateCreditor=" + ultimateCreditor +
                '}';
    }
}
