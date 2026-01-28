package com.example.swift_mx_mt.helper.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "COUNTRYCODE")
public class COUNTRYCODE {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(name = "Code_Value")
    private String codeValue;
    @Column(name = "Country_Name")
    private String countryName;

    public COUNTRYCODE() {
    }

    public COUNTRYCODE(Long id, String codeValue, String countryName) {
        Id = id;
        this.codeValue = codeValue;
        this.countryName = countryName;
    }

    @JsonProperty("ID")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    @JsonProperty("CODE_VALUE")
    public String getCodeValue() {
        return codeValue;
    }

    public void setCodeValue(String codeValue) {
        this.codeValue = codeValue;
    }

    @JsonProperty("COUNTRY_NAME")
    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    @Override
    public String toString() {
        return "COUNTRYCODE{" +
                "Id=" + Id +
                ", codeValue='" + codeValue + '\'' +
                ", countryName='" + countryName + '\'' +
                '}';
    }
}
