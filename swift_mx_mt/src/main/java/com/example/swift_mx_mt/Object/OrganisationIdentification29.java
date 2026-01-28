package com.example.swift_mx_mt.Object;

import java.util.List;

public class OrganisationIdentification29 {
    private String anyBIC; // Max length: 34
    private String lei;    // Max length: 50
    private List<GenericOrganisationIdentification1> othr;

    public String getAnyBIC() {
        return anyBIC;
    }

    public void setAnyBIC(String anyBIC) {
        this.anyBIC = anyBIC;
    }

    public String getLei() {
        return lei;
    }

    public void setLei(String lei) {
        this.lei = lei;
    }

    public List<GenericOrganisationIdentification1> getOthr() {
        return othr;
    }

    public void setOthr(List<GenericOrganisationIdentification1> othr) {
        this.othr = othr;
    }

	public void addOthr(GenericOrganisationIdentification1 genericOrgId) {
		// TODO Auto-generated method stub
		
	}
}
