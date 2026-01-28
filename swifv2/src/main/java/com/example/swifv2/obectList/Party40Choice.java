package com.example.swifv2.obectList;
public class Party40Choice {
    private String Pty;
    private String Agt;

    public Party40Choice() {
    }

    public Party40Choice(String pty, String agt) {
        Pty = pty;
        Agt = agt;
    }

    public String getPty() {
        return Pty;
    }

    public void setPty(String pty) {
        Pty = pty;
    }

    public String getAgt() {
        return Agt;
    }

    public void setAgt(String agt) {
        Agt = agt;
    }

    @Override
    public String toString() {
        return "Party40Choice{" +
                "Pty='" + Pty + '\'' +
                ", Agt='" + Agt + '\'' +
                '}';
    }
}
