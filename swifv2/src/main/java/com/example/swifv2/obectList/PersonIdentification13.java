package com.example.swifv2.obectList;
import java.util.ArrayList;

public class PersonIdentification13 {
    private DateAndPlaceOfBirth1 DtAndPlcOfBirth;
    private ArrayList<GenericPersonIdentification1> Othr;

    public PersonIdentification13() {
    }

    public PersonIdentification13(DateAndPlaceOfBirth1 dtAndPlcOfBirth, ArrayList<GenericPersonIdentification1> othr) {
        DtAndPlcOfBirth = dtAndPlcOfBirth;
        Othr = othr;
    }

    public DateAndPlaceOfBirth1 getDtAndPlcOfBirth() {
        return DtAndPlcOfBirth;
    }

    public void setDtAndPlcOfBirth(DateAndPlaceOfBirth1 dtAndPlcOfBirth) {
        DtAndPlcOfBirth = dtAndPlcOfBirth;
    }

    public ArrayList<GenericPersonIdentification1> getOthr() {
        return Othr;
    }

    public void setOthr(ArrayList<GenericPersonIdentification1> othr) {
        Othr = othr;
    }

    @Override
    public String toString() {
        return "PersonIdentification13{" +
                "DtAndPlcOfBirth=" + DtAndPlcOfBirth +
                ", Othr=" + Othr +
                '}';
    }
}
