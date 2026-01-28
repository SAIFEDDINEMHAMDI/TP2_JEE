package com.example.swift_mx_mt.Object;

import java.util.List;

public class PersonIdentification13 {
    public PersonIdentification13() {
		super();
	}

	public PersonIdentification13(DateAndPlaceOfBirth1 dtAndPlcOfBirth, List<GenericPersonIdentification1> othr) {
		super();
		this.dtAndPlcOfBirth = dtAndPlcOfBirth;
		this.othr = othr;
	}

	private DateAndPlaceOfBirth1 dtAndPlcOfBirth;
    private List<GenericPersonIdentification1> othr;

    public DateAndPlaceOfBirth1 getDtAndPlcOfBirth() {
        return dtAndPlcOfBirth;
    }

    public void setDtAndPlcOfBirth(DateAndPlaceOfBirth1 dtAndPlcOfBirth) {
        this.dtAndPlcOfBirth = dtAndPlcOfBirth;
    }

    public List<GenericPersonIdentification1> getOthr() {
        return othr;
    }

    public void setOthr(List<GenericPersonIdentification1> othr) {
        this.othr = othr;
    }

	@Override
	public String toString() {
		return "PersonIdentification13 [dtAndPlcOfBirth=" + dtAndPlcOfBirth + ", othr=" + othr + "]";
	}
}
