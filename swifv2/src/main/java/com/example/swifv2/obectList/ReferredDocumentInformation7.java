package com.example.swifv2.obectList;
import java.util.Date;
import java.util.List;

public class ReferredDocumentInformation7 {
    private ReferredDocumentType4 tp;
    private String Nb;
    private Date RltdDt;
    private List<DocumentLineInformation1> LineDtls;

    public ReferredDocumentInformation7() {
    }

    public ReferredDocumentInformation7(ReferredDocumentType4 tp, String nb, Date rltdDt, List<DocumentLineInformation1> lineDtls) {
        this.tp = tp;
        Nb = nb;
        RltdDt = rltdDt;
        LineDtls = lineDtls;
    }

    public ReferredDocumentType4 getTp() {
        return tp;
    }

    public void setTp(ReferredDocumentType4 tp) {
        this.tp = tp;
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

    public List<DocumentLineInformation1> getLineDtls() {
        return LineDtls;
    }

    public void setLineDtls(List<DocumentLineInformation1> lineDtls) {
        LineDtls = lineDtls;
    }

    @Override
    public String toString() {
        return "ReferredDocumentInformation7{" +
                "tp=" + tp +
                ", Nb='" + Nb + '\'' +
                ", RltdDt=" + RltdDt +
                ", LineDtls=" + LineDtls +
                '}';
    }
}
