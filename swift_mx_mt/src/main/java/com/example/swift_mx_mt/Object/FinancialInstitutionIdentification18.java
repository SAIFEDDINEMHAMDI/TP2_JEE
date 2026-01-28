package com.example.swift_mx_mt.Object;

public class FinancialInstitutionIdentification18 {
	public String BICFI ;
    public ClearingSystemMemberIdentification2 ClrSysMmbId ;
    public String LEI;
    public String Nm;
    public PostalAddress24 PstlAdr;

    public FinancialInstitutionIdentification18() {
    }

    public FinancialInstitutionIdentification18(ClearingSystemMemberIdentification2 clrSysMmbId, String LEI, String nm, PostalAddress24 pstlAdr, String BICFI) {
        ClrSysMmbId = clrSysMmbId;
        this.LEI = LEI;
        Nm = nm;
        PstlAdr = pstlAdr;
        this.BICFI = BICFI;
    }

    public String getBICFI() {
        return BICFI;
    }

    public void setBICFI(String BICFI) {
        this.BICFI = BICFI;
    }

    public ClearingSystemMemberIdentification2 getClrSysMmbId() {
        return ClrSysMmbId;
    }

    public void setClrSysMmbId(ClearingSystemMemberIdentification2 clrSysMmbId) {
        ClrSysMmbId = clrSysMmbId;
    }

    public String getLEI() {
        return LEI;
    }

    public void setLEI(String LEI) {
        this.LEI = LEI;
    }

    public String getNm() {
        return Nm;
    }

    public void setNm(String nm) {
        Nm = nm;
    }

    public PostalAddress24 getPstlAdr() {
        return PstlAdr;
    }

    public void setPstlAdr(PostalAddress24 pstlAdr) {
        PstlAdr = pstlAdr;
    }

    @Override
    public String toString() {
        return "FinancialInstitutionIdentification18{" +
                "BICFI='" + BICFI + '\'' +
                ", ClrSysMmbId=" + ClrSysMmbId +
                ", LEI=" + LEI +
                ", Nm='" + Nm + '\'' +
                ", PstlAdr=" + PstlAdr +
                '}';
    }
}
