package com.example.swifv2.obectList;
public class InstructionForCreditorAgent1 {
    private String InstrInf;
    private String Cd;

    public InstructionForCreditorAgent1() {
    }

    public InstructionForCreditorAgent1(String instrInf, String cd) {
        InstrInf = instrInf;
        Cd = cd;
    }

    public String getInstrInf() {
        return InstrInf;
    }

    public void setInstrInf(String instrInf) {
        InstrInf = instrInf;
    }

    public String getCd() {
        return Cd;
    }

    public void setCd(String cd) {
        Cd = cd;
    }

    @Override
    public String toString() {
        return "InstructionForCreditorAgent1{" +
                "InstrInf='" + InstrInf + '\'' +
                ", Cd='" + Cd + '\'' +
                '}';
    }
}
