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
public class AmendmentInformationDetails13 {
    private String OrgnlMndtId;
    private PartyIdentification135 OrgnlCdtrSchmeId;
    private BranchAndFinancialInstitutionIdentification6 OrgnlCdtrAgt;
    private CashAccount38 OrgnlCdtrAgtAcct;
    private PartyIdentification135 OrgnlDbtr;
    private CashAccount38 OrgnlDbtrAcct;
    private BranchAndFinancialInstitutionIdentification6 OrgnlDbtrAgt;
    private CashAccount38 OrgnlDbtrAgtAcct;
    private Date OrgnlFnlColltnDt;
    private String OrgnlFrqcy;
    private String OrgnlRsn;
    private String OrgnlTrckgDays;
}
