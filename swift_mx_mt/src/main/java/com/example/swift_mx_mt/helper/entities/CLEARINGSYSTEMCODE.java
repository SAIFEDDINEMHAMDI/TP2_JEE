package com.example.swift_mx_mt.helper.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "CLEARINGSYSTEMCODE")
public class CLEARINGSYSTEMCODE {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(name = "Country")
    private String Country;
    @Column(name = "Code_Name")
    private String codeName;
    @Column(name = "MTCLEARING_SYSTEM_LIST")
    private String MTCLEARINGSYSTEMLIST;
    @Column(name = "MXCLEARING_SYSTEM_LIST")
    private String MXCLEARING_SYSTEMLIST;

    public CLEARINGSYSTEMCODE() {
    }

    public CLEARINGSYSTEMCODE(Long id, String country, String codeName, String MTCLEARINGSYSTEMLIST, String MXCLEARING_SYSTEMLIST) {
        Id = id;
        Country = country;
        this.codeName = codeName;
        this.MTCLEARINGSYSTEMLIST = MTCLEARINGSYSTEMLIST;
        this.MXCLEARING_SYSTEMLIST = MXCLEARING_SYSTEMLIST;
    }

    @JsonProperty("ID")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    @JsonProperty("COUNTRY")
    public String getCountry() {
        return Country;
    }

    public void setCountry(String country) {
        Country = country;
    }

    @JsonProperty("CODE_NAME")
    public String getCodeName() {
        return codeName;
    }

    public void setCodeName(String codeName) {
        this.codeName = codeName;
    }

    @JsonProperty("MTCLEARING_SYSTEMLIST")
    public String getMTCLEARINGSYSTEMLIST() {
        return MTCLEARINGSYSTEMLIST;
    }

    public void setMTCLEARINGSYSTEMLIST(String MTCLEARINGSYSTEMLIST) {
        this.MTCLEARINGSYSTEMLIST = MTCLEARINGSYSTEMLIST;
    }

    @JsonProperty("MXCLEARING_SYSTEMLIST")
    public String getMXCLEARING_SYSTEMLIST() {
        return MXCLEARING_SYSTEMLIST;
    }

    public void setMXCLEARING_SYSTEMLIST(String MXCLEARING_SYSTEMLIST) {
        this.MXCLEARING_SYSTEMLIST = MXCLEARING_SYSTEMLIST;
    }

    @Override
    public String toString() {
        return "CLEARINGSYSTEMCODE{" +
                "Id=" + Id +
                ", Country='" + Country + '\'' +
                ", codeName='" + codeName + '\'' +
                ", MTCLEARINGSYSTEMLIST='" + MTCLEARINGSYSTEMLIST + '\'' +
                ", MXCLEARING_SYSTEMLIST='" + MXCLEARING_SYSTEMLIST + '\'' +
                '}';
    }
}
