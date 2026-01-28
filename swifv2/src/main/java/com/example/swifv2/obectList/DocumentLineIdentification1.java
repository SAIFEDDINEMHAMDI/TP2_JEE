package com.example.swifv2.obectList;
import java.util.Date;

public class DocumentLineIdentification1 {
    private DocumentLineType1 Tp;
    private String Nb;
    private Date RltdDt;

    public DocumentLineIdentification1() {
    }

    public DocumentLineIdentification1(DocumentLineType1 tp, String nb, Date rltdDt) {
        Tp = tp;
        Nb = nb;
        RltdDt = rltdDt;
    }

    public DocumentLineType1 getTp() {
        return Tp;
    }

    public void setTp(DocumentLineType1 tp) {
        Tp = tp;
    }

    public String getNb() {
        return Nb;
    }

    public void setNb(String nb) {
        Nb = nb;
    }

    public Date getRltdDt() {
        return RltdDt;
    }

    public void setRltdDt(Date rltdDt) {
        RltdDt = rltdDt;
    }

    @Override
    public String toString() {
        return "DocumentLineIdentification1{" +
                "Tp=" + Tp +
                ", Nb='" + Nb + '\'' +
                ", RltdDt=" + RltdDt +
                '}';
    }
}
