package com.example.swift_mx_mt.Object;
public class Charges7 {

    private CBPR_Amount amt;
    private BranchAndFinancialInstitutionIdentification6 agt;

    public Charges7() {
    }

    public Charges7(CBPR_Amount amt, BranchAndFinancialInstitutionIdentification6 agt) {
        this.amt = amt;
        this.agt = agt;
    }

    public CBPR_Amount getAmt() {
        return amt;
    }

    public void setAmt(CBPR_Amount amt) {
        this.amt = amt;
    }

    public BranchAndFinancialInstitutionIdentification6 getAgt() {
        return agt;
    }

    public void setAgt(BranchAndFinancialInstitutionIdentification6 agt) {
        this.agt = agt;
    }

    @Override
    public String toString() {
        return "Charges7{" +
                "amt=" + amt +
                ", agt=" + agt +
                '}';
    }
}
