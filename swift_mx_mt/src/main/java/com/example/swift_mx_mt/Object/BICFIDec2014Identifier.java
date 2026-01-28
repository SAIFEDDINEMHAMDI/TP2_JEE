package com.example.swift_mx_mt.Object;

public class BICFIDec2014Identifier {
    private String Value;

    public BICFIDec2014Identifier(String value) {
        Value = value;
    }

    public String getValue() {
        return Value;
    }

    public void setValue(String value) {
        Value = value;
    }

    @Override
    public String toString() {
        return "BICFIDec2014Identifier{" +
                "Value='" + Value + '\'' +
                '}';
    }
}
