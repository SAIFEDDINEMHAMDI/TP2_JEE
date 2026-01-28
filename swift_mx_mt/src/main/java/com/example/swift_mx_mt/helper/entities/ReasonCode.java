package com.example.swift_mx_mt.helper.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "REASONCODE")
public class ReasonCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(name = "MTCODE")
    private String MTCode;
    @Column(name = "MTDESCRIPTION")
    private String MTDescription;
    @Column(name = "ISMXERRORCODEPRESENT")
    private String IsMXErrorCodePresent;
    @Column(name = "ISMTERRORCODEPRESENT")
    private String IsMTErrorCodePresent;
    @Column(name = "EXISTINGEQUIVALENTFINVSISO")
    private String ExistingEquivalentFINvsISO;
    @Column(name = "ISOCODE")
    private String ISOCode;
    @Column(name = "ISOREJECTRETURNCODES")
    private String ISORejectReturnCodes;

    @Column(name = "ISOREJECTRETURNCODESDEFINITION")
    private String ISORejectReturnCodesdefinition;

    public ReasonCode() {
    }

    public ReasonCode(Long id, String MTCode, String MTDescription, String isMXErrorCodePresent, String isMTErrorCodePresent, String existingEquivalentFINvsISO, String ISOCode, String ISORejectReturnCodes, String ISORejectReturnCodesdefinition) {
        Id = id;
        this.MTCode = MTCode;
        this.MTDescription = MTDescription;
        IsMXErrorCodePresent = isMXErrorCodePresent;
        IsMTErrorCodePresent = isMTErrorCodePresent;
        ExistingEquivalentFINvsISO = existingEquivalentFINvsISO;
        this.ISOCode = ISOCode;
        this.ISORejectReturnCodes = ISORejectReturnCodes;
        this.ISORejectReturnCodesdefinition = ISORejectReturnCodesdefinition;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }
    @JsonProperty("MTCODE")
    public String getMTCode() {
        return MTCode;
    }

    public void setMTCode(String MTCode) {
        this.MTCode = MTCode;
    }

    @JsonProperty("MTCODE")
    public String getMTDescription() {
        return MTDescription;
    }

    public void setMTDescription(String MTDescription) {
        this.MTDescription = MTDescription;
    }

    @JsonProperty("ISMXERRORCODEPRESENT")
    public String getIsMXErrorCodePresent() {
        return IsMXErrorCodePresent;
    }


    public void setIsMXErrorCodePresent(String isMXErrorCodePresent) {
        IsMXErrorCodePresent = isMXErrorCodePresent;
    }

    @JsonProperty("ISMTERRORCODEPRESENT")
    public String getIsMTErrorCodePresent() {
        return IsMTErrorCodePresent;
    }

    public void setIsMTErrorCodePresent(String isMTErrorCodePresent) {
        IsMTErrorCodePresent = isMTErrorCodePresent;
    }

    @JsonProperty("EXISTINGEQUIVALENTFINVSISO")
    public String getExistingEquivalentFINvsISO() {
        return ExistingEquivalentFINvsISO;
    }

    public void setExistingEquivalentFINvsISO(String existingEquivalentFINvsISO) {
        ExistingEquivalentFINvsISO = existingEquivalentFINvsISO;
    }

    @JsonProperty("ISOCODE")
    public String getISOCode() {
        return ISOCode;
    }

    public void setISOCode(String ISOCode) {
        this.ISOCode = ISOCode;
    }

    @JsonProperty("ISOREJECTRETURNCODES")
    public String getISORejectReturnCodes() {
        return ISORejectReturnCodes;
    }

    public void setISORejectReturnCodes(String ISORejectReturnCodes) {
        this.ISORejectReturnCodes = ISORejectReturnCodes;
    }

    @JsonProperty("ISOREJECTRETURNCODESDEFINITION")
    public String getISORejectReturnCodesdefinition() {
        return ISORejectReturnCodesdefinition;
    }

    public void setISORejectReturnCodesdefinition(String ISORejectReturnCodesdefinition) {
        this.ISORejectReturnCodesdefinition = ISORejectReturnCodesdefinition;
    }
}
