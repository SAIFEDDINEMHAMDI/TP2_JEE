package com.example.swift_mx_mt.Object;

public class ClearingSystemMemberIdentification2 {
	public ClearingSystemIdentification2Choice ClrSysId;
    public String MmbId;

    public ClearingSystemMemberIdentification2() {
        ClrSysId = getClrSysId();
        MmbId = getMmbId();
    }

    public ClearingSystemIdentification2Choice getClrSysId() {
        return ClrSysId;
    }

    public void setClrSysId(ClearingSystemIdentification2Choice clrSysId) {
        ClrSysId = clrSysId;
    }

    public String getMmbId() {
        return MmbId;
    }

    public void setMmbId(String mmbId) {
        MmbId = mmbId;
    }

    @Override
    public String toString() {
        return "ClearingSystemMemberIdentification2{" +
                "ClrSysId=" + ClrSysId +
                ", MmbId='" + MmbId + '\'' +
                '}';
    }
}
