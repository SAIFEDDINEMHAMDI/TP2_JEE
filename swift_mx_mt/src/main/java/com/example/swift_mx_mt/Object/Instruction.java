package com.example.swift_mx_mt.Object;

public class Instruction {
    private String instructionCode;
    private String additionalInformation;

    public Instruction() {
    }

    public Instruction(String instructionCode, String additionalInformation) {
        this.instructionCode = instructionCode;
        this.additionalInformation = additionalInformation;
    }

    public String getInstructionCode() {
        return instructionCode;
    }

    public void setInstructionCode(String instructionCode) {
        this.instructionCode = instructionCode;
    }

    public String getAdditionalInformation() {
        return additionalInformation;
    }

    public void setAdditionalInformation(String additionalInformation) {
        this.additionalInformation = additionalInformation;
    }

    @Override
    public String toString() {
        return "Instruction{" +
                "instructionCode='" + instructionCode + '\'' +
                ", additionalInformation='" + additionalInformation + '\'' +
                '}';
    }
}
