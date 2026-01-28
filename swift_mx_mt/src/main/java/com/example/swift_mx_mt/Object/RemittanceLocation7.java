package com.example.swift_mx_mt.Object;

import java.util.List;

public class RemittanceLocation7 {

    private String rmtId;
    private List<RemittanceLocationData1> rmtLctnDtls;

    public RemittanceLocation7() {
    }

    public RemittanceLocation7(String rmtId, List<RemittanceLocationData1> rmtLctnDtls) {
        this.rmtId = rmtId;
        this.rmtLctnDtls = rmtLctnDtls;
    }

    public String getRmtId() {
        return rmtId;
    }

    public void setRmtId(String rmtId) {
        this.rmtId = rmtId;
    }

    public List<RemittanceLocationData1> getRmtLctnDtls() {
        return rmtLctnDtls;
    }

    public void setRmtLctnDtls(List<RemittanceLocationData1> rmtLctnDtls) {
        this.rmtLctnDtls = rmtLctnDtls;
    }

    @Override
    public String toString() {
        return "RemittanceLocation7{" +
                "rmtId='" + rmtId + '\'' +
                ", rmtLctnDtls=" + rmtLctnDtls +
                '}';
    }
}
