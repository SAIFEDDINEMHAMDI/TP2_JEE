package com.example.swift_mx_mt.Object;



public class InstructionForNextAgent1 {
    private String InstrInf;

    public InstructionForNextAgent1() {
    }

    public InstructionForNextAgent1(String instrInf) {
        InstrInf = instrInf;
    }

    public String getInstrInf() {
        return InstrInf;
    }

    public void setInstrInf(String instrInf) {
        InstrInf = instrInf;
    }

    @Override
    public String toString() {
        return "InstructionForNextAgent1{" +
                "InstrInf='" + InstrInf + '\'' +
                '}';
    }
}
