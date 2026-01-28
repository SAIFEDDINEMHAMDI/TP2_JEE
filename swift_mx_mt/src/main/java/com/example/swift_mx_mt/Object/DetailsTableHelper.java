package com.example.swift_mx_mt.Object;

public class DetailsTableHelper {
    private String type;
    private String code;
    private String Information;
    private int MXRROccurrenceNumber;
    private int MXDetailOccurrenceNumber;
    private boolean MXNewRROccurrenceIndicator;

    public DetailsTableHelper() {
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    public String getInformation() {
        return Information;
    }

    public int getMXRROccurrenceNumber() {
        return MXRROccurrenceNumber;
    }

    public int getMXDetailOccurrenceNumber() {
        return MXDetailOccurrenceNumber;
    }

    public boolean isMXNewRROccurrenceIndicator() {
        return MXNewRROccurrenceIndicator;
    }

    public DetailsTableHelper(String type, String code, String information, int MXRROccurrenceNumber, int MXDetailOccurrenceNumber, boolean MXNewRROccurrenceIndicator) {
        this.type = type;
        this.code = code;
        Information = information;
        this.MXRROccurrenceNumber = MXRROccurrenceNumber;
        this.MXDetailOccurrenceNumber = MXDetailOccurrenceNumber;
        this.MXNewRROccurrenceIndicator = MXNewRROccurrenceIndicator;
    }

    @Override
    public String toString() {
        return "DetailsTableHelper{" +
                "type='" + type + '\'' +
                ", code='" + code + '\'' +
                ", Information='" + Information + '\'' +
                ", MXRROccurrenceNumber=" + MXRROccurrenceNumber +
                ", MXDetailOccurrenceNumber=" + MXDetailOccurrenceNumber +
                ", MXNewRROccurrenceIndicator=" + MXNewRROccurrenceIndicator +
                '}';
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setInformation(String information) {
        Information = information;
    }

    public void setMXRROccurrenceNumber(int MXRROccurrenceNumber) {
        this.MXRROccurrenceNumber = MXRROccurrenceNumber;
    }

    public void setMXDetailOccurrenceNumber(int MXDetailOccurrenceNumber) {
        this.MXDetailOccurrenceNumber = MXDetailOccurrenceNumber;
    }

    public void setMXNewRROccurrenceIndicator(boolean MXNewRROccurrenceIndicator) {
        this.MXNewRROccurrenceIndicator = MXNewRROccurrenceIndicator;
    }
}
