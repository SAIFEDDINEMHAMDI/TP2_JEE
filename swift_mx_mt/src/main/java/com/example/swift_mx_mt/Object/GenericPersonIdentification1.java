package com.example.swift_mx_mt.Object;

public class GenericPersonIdentification1 {
    private String Id;
    private PersonIdentificationSchemeName1Choice SchmeNm;
    private String Issr;

    public GenericPersonIdentification1() {
    }

    public String getId() {
        return Id;
    }

    public PersonIdentificationSchemeName1Choice getSchmeNm() {
        return SchmeNm;
    }

    public String getIssr() {
        return Issr;
    }

    public GenericPersonIdentification1(String id, PersonIdentificationSchemeName1Choice schmeNm, String issr) {
        Id = id;
        SchmeNm = schmeNm;
        Issr = issr;
    }

    public void setId(String id) {
        Id = id;
    }

    public void setSchmeNm(PersonIdentificationSchemeName1Choice schmeNm) {
        SchmeNm = schmeNm;
    }

    public void setIssr(String issr) {
        Issr = issr;
    }

    @Override
    public String toString() {
        return "GenericPersonIdentification1{" +
                "Id='" + Id + '\'' +
                ", SchmeNm=" + SchmeNm +
                ", Issr='" + Issr + '\'' +
                '}';
    }
}
