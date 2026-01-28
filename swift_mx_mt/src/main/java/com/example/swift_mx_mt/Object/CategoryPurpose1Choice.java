package com.example.swift_mx_mt.Object;

public class CategoryPurpose1Choice {
	public String cd;
    public CategoryPurpose1Choice() {
		super();
	}

    public String prtry;
public String CtgyPurp;

    public CategoryPurpose1Choice(String cd, String prtry) {
        this.cd = cd;
        this.prtry = prtry;
    }

    public String getCd() {
        return cd;
    }

    public void setCd(String cd) {
        this.cd = cd;
    }

    public String getPrtry() {
        return prtry;
    }

    public void setPrtry(String prtry) {
        this.prtry = prtry;
    }

    @Override
	public String toString() {
		return "ServiceLevel8Choice [cd=" + cd + ", prtry=" + prtry + "]";
	}
}
