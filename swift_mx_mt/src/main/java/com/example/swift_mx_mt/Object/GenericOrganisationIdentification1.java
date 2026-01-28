package com.example.swift_mx_mt.Object;

public class GenericOrganisationIdentification1 {
    private String id;      // Max length: 35
    private OrganisationIdentificationSchemeName1Choice schmeNm;
    private String issr;    // Max length: 35

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public OrganisationIdentificationSchemeName1Choice getSchmeNm() {
        return schmeNm;
    }

    public void setSchmeNm(OrganisationIdentificationSchemeName1Choice organisationIdentificationSchemeName1Choice) {
        this.schmeNm = organisationIdentificationSchemeName1Choice;
    }

    public String getIssr() {
        return issr;
    }

    public void setIssr(String issr) {
        this.issr = issr;
    }

	public boolean isEmpty() {
		// TODO Auto-generated method stub
		return false;
	}
}
