package com.example.swifv2.obectList;
public class ClearingSystemMemberIdentification2 {
    private ClearingSystemIdentification2Choice ClrSysId;
    private String MmbId;

    public ClearingSystemMemberIdentification2() {
    }

    public ClearingSystemMemberIdentification2(ClearingSystemIdentification2Choice clrSysId, String mmbId) {
        ClrSysId = clrSysId;
        MmbId = mmbId;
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
