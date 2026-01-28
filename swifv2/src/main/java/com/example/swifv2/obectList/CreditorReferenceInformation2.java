package com.example.swifv2.obectList;
public class CreditorReferenceInformation2 {
    private CreditorReferenceType2 tp;
    private String Ref;

    public CreditorReferenceInformation2() {
    }

    public CreditorReferenceInformation2(CreditorReferenceType2 tp, String ref) {
        this.tp = tp;
        Ref = ref;
    }

    public CreditorReferenceType2 getTp() {
        return tp;
    }

    public void setTp(CreditorReferenceType2 tp) {
        this.tp = tp;
    }

    public String getRef() {
        return Ref;
    }

    public void setRef(String ref) {
        Ref = ref;
    }

    @Override
    public String toString() {
        return "CreditorReferenceInformation2{" +
                "tp=" + tp +
                ", Ref='" + Ref + '\'' +
                '}';
    }
}
