package com.example.swifv2.obectList;
public class BranchAndFinancialInstitutionIdentification6 {

    private FinancialInstitutionIdentification18 finInstnId;
    private BranchData3 brnchId;

    // Constructeur vide
    public BranchAndFinancialInstitutionIdentification6() {
    }

    // Constructeur avec paramètres
    public BranchAndFinancialInstitutionIdentification6(FinancialInstitutionIdentification18 finInstnId, BranchData3 brnchId) {
        this.finInstnId = finInstnId;
        this.brnchId = brnchId;
    }

    // Getters et setters
    public FinancialInstitutionIdentification18 getFinInstnId() {
        return finInstnId;
    }

    public void setFinInstnId(FinancialInstitutionIdentification18 finInstnId) {
        this.finInstnId = finInstnId;
    }

    public BranchData3 getBrnchId() {
        return brnchId;
    }

    public void setBrnchId(BranchData3 brnchId) {
        this.brnchId = brnchId;
    }
}

