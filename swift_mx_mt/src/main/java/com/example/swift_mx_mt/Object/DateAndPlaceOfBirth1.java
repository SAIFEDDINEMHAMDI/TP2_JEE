package com.example.swift_mx_mt.Object;

import java.util.Date;

public class DateAndPlaceOfBirth1 {
    private Date BirthDt;
    private String PrvcOfBirth;
    private String CityOfBirth;
    private String CtryOfBirth;

    public DateAndPlaceOfBirth1() {
    }

    public DateAndPlaceOfBirth1(Date birthDt, String prvcOfBirth, String cityOfBirth, String ctryOfBirth) {
        BirthDt = birthDt;
        PrvcOfBirth = prvcOfBirth;
        CityOfBirth = cityOfBirth;
        CtryOfBirth = ctryOfBirth;
    }

    public Date getBirthDt() {
        return BirthDt;
    }

    public String getPrvcOfBirth() {
        return PrvcOfBirth;
    }

    public String getCityOfBirth() {
        return CityOfBirth;
    }

    public String getCtryOfBirth() {
        return CtryOfBirth;
    }

    @Override
    public String toString() {
        return "DateAndPlaceOfBirth1{" +
                "BirthDt=" + BirthDt +
                ", PrvcOfBirth='" + PrvcOfBirth + '\'' +
                ", CityOfBirth='" + CityOfBirth + '\'' +
                ", CtryOfBirth='" + CtryOfBirth + '\'' +
                '}';
    }

    public void setBirthDt(Date birthDt) {
        BirthDt = birthDt;
    }

    public void setPrvcOfBirth(String prvcOfBirth) {
        PrvcOfBirth = prvcOfBirth;
    }

    public void setCityOfBirth(String cityOfBirth) {
        CityOfBirth = cityOfBirth;
    }

    public void setCtryOfBirth(String ctryOfBirth) {
        CtryOfBirth = ctryOfBirth;
    }
}
