package com.example.swift_mx_mt.Object;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OriginalTransactionReference28 {
    private CBPR_Amount IntrBkSttlmAmt;
    private AmountType4Choice Amt;
    private Date IntrBkSttlmDt;
    private Date ReqdColltnDt;
    private DateAndDateTime2Choice ReqdExctnDt;
    private PartyIdentification135 CdtrSchmeId;
    private SettlementInstruction7 SttlmInf;
    private PaymentTypeInformation27 PmtTpInf;
    private String PmtMtd;
    private MandateRelatedInformation14 MndtRltdInf;
    private RemittanceInformation16 RmtInf;
    private Party40Choice UltmtDbtr;
    private Party40Choice Dbtr;
    private CashAccount38 DbtrAcct;
    private BranchAndFinancialInstitutionIdentification6 DbtrAgt;
    private CashAccount38 DbtrAgtAcct;
    private BranchAndFinancialInstitutionIdentification6 CdtrAgt;
    private CashAccount38 CdtrAgtAcct;
    private Party40Choice Cdtr;
    private CashAccount38 CdtrAcct;
    private Party40Choice UltmtCdtr;
    private Purpose2Choice Purp;
}
