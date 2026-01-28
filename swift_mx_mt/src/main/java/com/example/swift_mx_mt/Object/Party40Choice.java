package com.example.swift_mx_mt.Object;

import java.util.Objects;

public class Party40Choice {
    private String Pty;
    private String Agt;

    public Party40Choice() {
    }

    public Party40Choice(String pty, String agt) {
        Pty = pty;
        Agt = agt;
    }

    public String getPty() {
        return Pty;
    }

    public void setPty(String pty) {
        Pty = pty;
    }

    public String getAgt() {
        return Agt;
    }

    public void setAgt(String agt) {
        Agt = agt;
    }

    @Override
    public String toString() {
        return "Party40Choice{" +
                "Pty='" + Pty + '\'' +
                ", Agt='" + Agt + '\'' +
                '}';
    }

	@Override
	public int hashCode() {
		return Objects.hash(Agt, Pty);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Party40Choice other = (Party40Choice) obj;
		return Objects.equals(Agt, other.Agt) && Objects.equals(Pty, other.Pty);
	}

	public void setOrgId(OrganisationIdentification29 orgId) {
		// TODO Auto-generated method stub
		
	}

	public Object getOrgId() {
		// TODO Auto-generated method stub
		return null;
	}
}
