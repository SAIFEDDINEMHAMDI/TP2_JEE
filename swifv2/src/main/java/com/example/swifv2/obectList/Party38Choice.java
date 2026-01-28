package com.example.swifv2.obectList;
public class Party38Choice {
    private OrganisationIdentification29 OrgId;
    private PersonIdentification13 PrvtId;

    public Party38Choice() {
    }

    public Party38Choice(OrganisationIdentification29 orgId, PersonIdentification13 prvtId) {
        OrgId = orgId;
        PrvtId = prvtId;
    }

    public OrganisationIdentification29 getOrgId() {
        return OrgId;
    }

    public void setOrgId(OrganisationIdentification29 orgId) {
        OrgId = orgId;
    }

    public PersonIdentification13 getPrvtId() {
        return PrvtId;
    }

    public void setPrvtId(PersonIdentification13 prvtId) {
        PrvtId = prvtId;
    }

    @Override
    public String toString() {
        return "Party38Choice{" +
                "OrgId=" + OrgId +
                ", PrvtId=" + PrvtId +
                '}';
    }
}
