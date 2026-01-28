package com.example.swift_mx_mt.Object;

public class ResultMX {
    private String tag;
    private int ordre;


    public ResultMX() {
    }

    public ResultMX(String tag, int ordre) {
        this.tag = tag;
        this.ordre = ordre;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }
}
