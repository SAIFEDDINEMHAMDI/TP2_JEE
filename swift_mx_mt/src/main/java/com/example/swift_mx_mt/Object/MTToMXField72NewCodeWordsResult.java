package com.example.swift_mx_mt.Object;

import java.util.ArrayList;
import java.util.List;

public class MTToMXField72NewCodeWordsResult {

    private BranchAndFinancialInstitutionIdentification6 mxIntermediaryAgent2;
    private BranchAndFinancialInstitutionIdentification6 mxIntermediaryAgent3;
    private List<ServiceLevel8Choice> mxServiceLevel = new ArrayList<>();
    private LocalInstrument2Choice mxLocalInstrument;
    private CategoryPurpose1Choice mxCategoryPurpose;
    private Purpose2Choice mxPurpose;

    public BranchAndFinancialInstitutionIdentification6 getMxIntermediaryAgent2() {
        return mxIntermediaryAgent2;
    }

    public void setMxIntermediaryAgent2(BranchAndFinancialInstitutionIdentification6 mxIntermediaryAgent2) {
        this.mxIntermediaryAgent2 = mxIntermediaryAgent2;
    }

    public BranchAndFinancialInstitutionIdentification6 getMxIntermediaryAgent3() {
        return mxIntermediaryAgent3;
    }

    public void setMxIntermediaryAgent3(BranchAndFinancialInstitutionIdentification6 mxIntermediaryAgent3) {
        this.mxIntermediaryAgent3 = mxIntermediaryAgent3;
    }

    public List<ServiceLevel8Choice> getMxServiceLevel() {
        return mxServiceLevel;
    }

    public void setMxServiceLevel(List<ServiceLevel8Choice> mxServiceLevel) {
        this.mxServiceLevel = mxServiceLevel;
    }

    public LocalInstrument2Choice getMxLocalInstrument() {
        return mxLocalInstrument;
    }

    public void setMxLocalInstrument(LocalInstrument2Choice mxLocalInstrument) {
        this.mxLocalInstrument = mxLocalInstrument;
    }

    public CategoryPurpose1Choice getMxCategoryPurpose() {
        return mxCategoryPurpose;
    }

    public void setMxCategoryPurpose(CategoryPurpose1Choice mxCategoryPurpose) {
        this.mxCategoryPurpose = mxCategoryPurpose;
    }

    public Purpose2Choice getMxPurpose() {
        return mxPurpose;
    }

    public void setMxPurpose(Purpose2Choice mxPurpose) {
        this.mxPurpose = mxPurpose;
    }

    @Override
    public String toString() {
        return "MTToMXField72NewCodeWordsResult{" +
                "mxIntermediaryAgent2=" + mxIntermediaryAgent2 +
                ", mxIntermediaryAgent3=" + mxIntermediaryAgent3 +
                ", mxServiceLevel=" + mxServiceLevel +
                ", mxLocalInstrument=" + mxLocalInstrument +
                ", mxCategoryPurpose=" + mxCategoryPurpose +
                ", mxPurpose=" + mxPurpose +
                '}';
    }
}
