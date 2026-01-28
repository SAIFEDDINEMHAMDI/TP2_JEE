
package com.example.swift_mx_mt.Object;

import java.util.Objects;

public class AccountSchemeName1Choice {
    public AccountSchemeName1Choice() {
		super();
	}

	public AccountSchemeName1Choice(String cd, String prtry) {
		super();
		this.cd = cd;
		this.prtry = prtry;
	}

	@Override
	public String toString() {
		return "AccountSchemeName1Choice [cd=" + cd + ", prtry=" + prtry + "]";
	}

	private String cd; // Max length: 4
    private String prtry; // Max length: 35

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
	public int hashCode() {
		return Objects.hash(cd, prtry);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AccountSchemeName1Choice other = (AccountSchemeName1Choice) obj;
		return Objects.equals(cd, other.cd) && Objects.equals(prtry, other.prtry);
	}
}
