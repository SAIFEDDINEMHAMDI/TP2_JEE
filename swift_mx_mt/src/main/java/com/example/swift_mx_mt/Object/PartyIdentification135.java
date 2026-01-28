package com.example.swift_mx_mt.Object;

public class PartyIdentification135 {
    private String nm;         // Max length: 140
    private PostalAddress24 pstlAdr;
    private Party38Choice id;
    private String ctryOfRes;  // Max length: 2

    public String getNm() {
        return nm;
    }

    public void setNm(String nm) {
        this.nm = nm;
    }

    public PostalAddress24 getPstlAdr() {
        return pstlAdr;
    }

    public void setPstlAdr(PostalAddress24 pstlAdr) {
        this.pstlAdr = pstlAdr;
    }

    public Party38Choice getId() {
        return id;
    }

    public void setId(Party38Choice party40Choice) {
        this.id = party40Choice;
    }

    public String getCtryOfRes() {
        return ctryOfRes;
    }

    public void setCtryOfRes(String ctryOfRes) {
        this.ctryOfRes = ctryOfRes;
    }

	@Override
	public String toString() {
		return "PartyIdentification135 []";
	}
}
