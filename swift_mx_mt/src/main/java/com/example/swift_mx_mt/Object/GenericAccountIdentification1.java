package com.example.swift_mx_mt.Object;

public class GenericAccountIdentification1 {
    public GenericAccountIdentification1(String id, AccountSchemeName1Choice schmeNm, String issr) {
		super();
		this.id = id;
		this.schmeNm = schmeNm;
		this.issr = issr;
	}

    public String id; // Max length: 34
	public AccountSchemeName1Choice schmeNm;
    public String issr; // Max length: 34

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public AccountSchemeName1Choice getSchmeNm() {
        return schmeNm;
    }

    public GenericAccountIdentification1() {
		super();
	}

	public void setSchmeNm(AccountSchemeName1Choice schmeNm) {
        this.schmeNm = schmeNm;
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

	public CashAccount38 get(int i) {
		// TODO Auto-generated method stub
		return null;
	}
}
