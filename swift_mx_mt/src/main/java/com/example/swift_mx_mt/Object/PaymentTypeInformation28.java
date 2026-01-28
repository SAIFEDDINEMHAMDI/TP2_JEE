package com.example.swift_mx_mt.Object;

import java.util.List;

public class PaymentTypeInformation28 {

    private String instrPrty;
    private String clrChanl;
    private List<ServiceLevel8Choice> svcLvl;
    private LocalInstrument2Choice lclInstrm;
    private CategoryPurpose1Choice ctgyPurp;

    public PaymentTypeInformation28() {
    }

    public PaymentTypeInformation28(String instrPrty, String clrChanl, List<ServiceLevel8Choice> svcLvl, LocalInstrument2Choice lclInstrm, CategoryPurpose1Choice ctgyPurp) {
        this.instrPrty = instrPrty;
        this.clrChanl = clrChanl;
        this.svcLvl = svcLvl;
        this.lclInstrm = lclInstrm;
        this.ctgyPurp = ctgyPurp;
    }

    public String getInstrPrty() {
        return instrPrty;
    }

    public void setInstrPrty(String instrPrty) {
        this.instrPrty = instrPrty;
    }

    public String getClrChanl() {
        return clrChanl;
    }

    public void setClrChanl(String clrChanl) {
        this.clrChanl = clrChanl;
    }

    public List<ServiceLevel8Choice> getSvcLvl() {
        return svcLvl;
    }

    public void setSvcLvl(List<ServiceLevel8Choice> svcLvl) {
        this.svcLvl = svcLvl;
    }

    public LocalInstrument2Choice getLclInstrm() {
        return lclInstrm;
    }

    public void setLclInstrm(LocalInstrument2Choice lclInstrm) {
        this.lclInstrm = lclInstrm;
    }

    public CategoryPurpose1Choice getCtgyPurp() {
        return ctgyPurp;
    }

    public void setCtgyPurp(CategoryPurpose1Choice ctgyPurp) {
        this.ctgyPurp = ctgyPurp;
    }

    @Override
    public String toString() {
        return "PaymentTypeInformation28{" +
                "instrPrty=" + instrPrty +
                ", clrChanl=" + clrChanl +
                ", svcLvl=" + svcLvl +
                ", lclInstrm=" + lclInstrm +
                ", ctgyPurp=" + ctgyPurp +
                '}';
    }
}
