package com.example.swift_mx_mt.models.mx;

import java.sql.Clob;
import java.time.LocalDateTime;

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
@Table(name = "SC_MX_FILE")
public class Sc_Mx_File {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String filename;

    @Column(name = "detect_id")
    private Long detectId;

    private String msgCateg;

    private String msgType;

    private String bicEm;

    private String bicDe;

    private String uetr;

    private double amount;

    private String currency;

    private String customerAccount;

    private String tag71A;

    @Lob
    private Clob msgOrig;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    public Sc_Mx_File() {
    }

    public Sc_Mx_File(Long id, String filename, Long detectId, String msgCateg, String msgType, String bicEm, String bicDe, String uetr, double amount, String currency, String customerAccount, String tag71A, Clob msgOrig, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime receivedAt) {
        this.id = id;
        this.filename = filename;
        this.detectId = detectId;
        this.msgCateg = msgCateg;
        this.msgType = msgType;
        this.bicEm = bicEm;
        this.bicDe = bicDe;
        this.uetr = uetr;
        this.amount = amount;
        this.currency = currency;
        this.customerAccount = customerAccount;
        this.tag71A = tag71A;
        this.msgOrig = msgOrig;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.receivedAt = receivedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Long getDetectId() {
        return detectId;
    }

    public void setDetectId(Long detectId) {
        this.detectId = detectId;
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

    public Clob getMsgOrig() {
        return msgOrig;
    }

    public void setMsgOrig(Clob msgOrig) {
        this.msgOrig = msgOrig;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(LocalDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    @Override
    public String toString() {
        return "Sc_Mx_File{" +
                "id=" + id +
                ", filename='" + filename + '\'' +
                ", detectId=" + detectId +
                ", msgCateg='" + msgCateg + '\'' +
                ", msgType='" + msgType + '\'' +
                ", bicEm='" + bicEm + '\'' +
                ", bicDe='" + bicDe + '\'' +
                ", uetr='" + uetr + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", customerAccount='" + customerAccount + '\'' +
                ", tag71A='" + tag71A + '\'' +
                ", msgOrig=" + msgOrig +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", receivedAt=" + receivedAt +
                '}';
    }
}
