package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class PostalAddress24 {
    private String Dept;
    private String SubDept;
    private String StrtNm;
    private String BldgNb;
    private String BldgNm;
    private String Flr;
    private String PstBx;
    private String Room;
    private String PstCd;
    private String TwnNm;
    private String TwnLctnNm;
    private String DstrctNm;
    private String CtrySubDvsn;
    private String Ctry;
    public List<String> AdrLine;

    public PostalAddress24(String dept, String subDept, String strtNm, String bldgNb, String bldgNm, String flr, String pstBx, String pstCd, String room, String twnLctnNm, String twnNm, String dstrctNm, String ctrySubDvsn, String ctry, List<String> adrLine) {
        Dept = dept;
        SubDept = subDept;
        StrtNm = strtNm;
        BldgNb = bldgNb;
        BldgNm = bldgNm;
        Flr = flr;
        PstBx = pstBx;
        PstCd = pstCd;
        Room = room;
        TwnLctnNm = twnLctnNm;
        TwnNm = twnNm;
        DstrctNm = dstrctNm;
        CtrySubDvsn = ctrySubDvsn;
        Ctry = ctry;
        AdrLine = adrLine;
    }

    public PostalAddress24() {
        this.AdrLine = new ArrayList<>();
    }

    public String getDept() {
        return Dept;
    }

    public void setDept(String dept) {
        Dept = dept;
    }

    public String getSubDept() {
        return SubDept;
    }

    public void setSubDept(String subDept) {
        SubDept = subDept;
    }

    public String getStrtNm() {
        return StrtNm;
    }

    public void setStrtNm(String strtNm) {
        StrtNm = strtNm;
    }

    public String getBldgNb() {
        return BldgNb;
    }

    public void setBldgNb(String bldgNb) {
        BldgNb = bldgNb;
    }

    public String getBldgNm() {
        return BldgNm;
    }

    public void setBldgNm(String bldgNm) {
        BldgNm = bldgNm;
    }

    public String getFlr() {
        return Flr;
    }

    public void setFlr(String flr) {
        Flr = flr;
    }

    public String getPstBx() {
        return PstBx;
    }

    public void setPstBx(String pstBx) {
        PstBx = pstBx;
    }

    public String getRoom() {
        return Room;
    }

    public void setRoom(String room) {
        Room = room;
    }

    public String getPstCd() {
        return PstCd;
    }

    public void setPstCd(String pstCd) {
        PstCd = pstCd;
    }

    public String getTwnNm() {
        return TwnNm;
    }

    public void setTwnNm(String twnNm) {
        TwnNm = twnNm;
    }

    public String getTwnLctnNm() {
        return TwnLctnNm;
    }

    public void setTwnLctnNm(String twnLctnNm) {
        TwnLctnNm = twnLctnNm;
    }

    public String getDstrctNm() {
        return DstrctNm;
    }

    public void setDstrctNm(String dstrctNm) {
        DstrctNm = dstrctNm;
    }

    public String getCtrySubDvsn() {
        return CtrySubDvsn;
    }

    public void setCtrySubDvsn(String ctrySubDvsn) {
        CtrySubDvsn = ctrySubDvsn;
    }

    public String getCtry() {
        return Ctry;
    }

    public void setCtry(String ctry) {
        Ctry = ctry;
    }

    public List<String> getAdrLine() {
        return AdrLine;
    }

    public void setAdrLine(List<String> adrLine) {
        AdrLine = adrLine;
    }

    public void addAdrLine(String adrLine) {
        this.AdrLine.add(adrLine);
    }

    @Override
    public String toString() {
        return "PostalAddress24{" +
                "Dept='" + Dept + '\'' +
                ", SubDept='" + SubDept + '\'' +
                ", StrtNm='" + StrtNm + '\'' +
                ", BldgNb='" + BldgNb + '\'' +
                ", BldgNm='" + BldgNm + '\'' +
                ", Flr='" + Flr + '\'' +
                ", PstBx='" + PstBx + '\'' +
                ", Room='" + Room + '\'' +
                ", PstCd='" + PstCd + '\'' +
                ", TwnNm='" + TwnNm + '\'' +
                ", TwnLctnNm='" + TwnLctnNm + '\'' +
                ", DstrctNm='" + DstrctNm + '\'' +
                ", CtrySubDvsn='" + CtrySubDvsn + '\'' +
                ", Ctry='" + Ctry + '\'' +
                ", AdrLine=" + AdrLine +
                '}';
    }
}
