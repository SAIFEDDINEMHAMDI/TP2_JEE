package com.example.swift_mx_mt.Object;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MandateRelatedInformation14 {
    private String MndtId;
    private Date DtOfSgntr;
    private boolean AmdmntInd;
    private AmendmentInformationDetails13 AmdmntInfDtls;
    private String ElctrncSgntr;
    private Date FrstColltnDt;
    private Date FnlColltnDt;
    private String Frqcy;
    private String Rsn;
    private String TrckgDays;
}
