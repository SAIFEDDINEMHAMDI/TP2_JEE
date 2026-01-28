package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class DocumentLineInformation1 {

    private List<DocumentLineIdentification1> id;
    private String desc;
    private RemittanceAmount3 amt;

    public DocumentLineInformation1() {
        this.id = new ArrayList<>();
    }

    public DocumentLineInformation1(List<DocumentLineIdentification1> id, String desc, RemittanceAmount3 amt) {
        this.id = id;
        this.desc = desc;
        this.amt = amt;
    }

    public List<DocumentLineIdentification1> getId() {
        return id;
    }

    public void setId(List<DocumentLineIdentification1> id) {
        this.id = id;
    }

    public void addId(DocumentLineIdentification1 documentLineIdentification1) {
        this.id.add(documentLineIdentification1);
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public RemittanceAmount3 getAmt() {
        return amt;
    }

    public void setAmt(RemittanceAmount3 amt) {
        this.amt = amt;
    }

    @Override
    public String toString() {
        return "DocumentLineInformation1{" +
                "id=" + id +
                ", desc='" + desc + '\'' +
                ", amt=" + amt +
                '}';
    }
}
