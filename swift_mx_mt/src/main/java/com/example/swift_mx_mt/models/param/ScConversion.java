package com.example.swift_mx_mt.models.param;

import java.sql.Clob;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="SC_CONVERSION")
public class ScConversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "detect_id")
    private Long detectId;
    private String filename;
    private String msgCateg;
    private String msgType;
    private String bicEm;
    private String bicDe;
    private String uetr;
    private double amount;
    private String currency;
    private String customerAccount;
    private String tag71A;
    private String status;
    private String sens;
    private String toConvert;
    @Lob
    private Clob mtMsgOrig;
    @Lob
    private Clob mxMsgOrig;
    private LocalDate createdAt;

    private LocalDate updatedAt;

    public ScConversion() {
    }

    public ScConversion(Long id, Long detectId, String filename, String msgCateg, String msgType, String bicEm, String bicDe, String uetr, double amount, String currency, String customerAccount, String tag71A, String status, String sens, String toConvert, Clob mtMsgOrig, Clob mxMsgOrig, LocalDate createdAt, LocalDate updatedAt) {
        this.id = id;
        this.detectId = detectId;
        this.filename = filename;
        this.msgCateg = msgCateg;
        this.msgType = msgType;
        this.bicEm = bicEm;
        this.bicDe = bicDe;
        this.uetr = uetr;
        this.amount = amount;
        this.currency = currency;
        this.customerAccount = customerAccount;
        this.tag71A = tag71A;
        this.status = status;
        this.sens = sens;
        this.toConvert = toConvert;
        this.mtMsgOrig = mtMsgOrig;
        this.mxMsgOrig = mxMsgOrig;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDetectId() {
        return detectId;
    }

    public void setDetectId(Long detectId) {
        this.detectId = detectId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getMsgCateg() {
        return msgCateg;
    }

    public void setMsgCateg(String msgCateg) {
        this.msgCateg = msgCateg;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getBicEm() {
        return bicEm;
    }

    public void setBicEm(String bicEm) {
        this.bicEm = bicEm;
    }

    public String getBicDe() {
        return bicDe;
    }

    public void setBicDe(String bicDe) {
        this.bicDe = bicDe;
    }

    public String getUetr() {
        return uetr;
    }

    public void setUetr(String uetr) {
        this.uetr = uetr;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCustomerAccount() {
        return customerAccount;
    }

    public void setCustomerAccount(String customerAccount) {
        this.customerAccount = customerAccount;
    }

    public String getTag71A() {
        return tag71A;
    }

    public void setTag71A(String tag71A) {
        this.tag71A = tag71A;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSens() {
        return sens;
    }

    public void setSens(String sens) {
        this.sens = sens;
    }

    public String getToConvert() {
        return toConvert;
    }

    public void setToConvert(String toConvert) {
        this.toConvert = toConvert;
    }

    public Clob getMtMsgOrig() {
        return mtMsgOrig;
    }

    public void setMtMsgOrig(Clob mtMsgOrig) {
        this.mtMsgOrig = mtMsgOrig;
    }

    public Clob getMxMsgOrig() {
        return mxMsgOrig;
    }

    public void setMxMsgOrig(Clob mxMsgOrig) {
        this.mxMsgOrig = mxMsgOrig;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "ScConversion{" +
                "id=" + id +
                ", detectId=" + detectId +
                ", filename='" + filename + '\'' +
                ", msgCateg='" + msgCateg + '\'' +
                ", msgType='" + msgType + '\'' +
                ", bicEm='" + bicEm + '\'' +
                ", bicDe='" + bicDe + '\'' +
                ", uetr='" + uetr + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", customerAccount='" + customerAccount + '\'' +
                ", tag71A='" + tag71A + '\'' +
                ", status='" + status + '\'' +
                ", sens='" + sens + '\'' +
                ", toConvert='" + toConvert + '\'' +
                ", mtMsgOrig=" + mtMsgOrig +
                ", mxMsgOrig=" + mxMsgOrig +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
