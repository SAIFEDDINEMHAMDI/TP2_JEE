package com.example.swift_mx_mt.Object;

public class LocalInstrument2Choice {
    private String cd;
    public LocalInstrument2Choice() {
		super();
	}

	private String prtry;

    public LocalInstrument2Choice(String cd, String prtry) {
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
