package com.example.swifv2.obectList;
import java.util.ArrayList;

public class OrganisationIdentification29 {
    private String AnyBIC;
    private String LEI;
    private ArrayList<GenericOrganisationIdentification1> Othr;

    public OrganisationIdentification29() {
    }

    public OrganisationIdentification29(String anyBIC, String LEI, ArrayList<GenericOrganisationIdentification1> othr) {
        AnyBIC = anyBIC;
        this.LEI = LEI;
        Othr = othr;
    }

    public String getAnyBIC() {
        return AnyBIC;
    }

    public void setAnyBIC(String anyBIC) {
        AnyBIC = anyBIC;
    }

    public String getLEI() {
        return LEI;
    }

    public void setLEI(String LEI) {
        this.LEI = LEI;
    }

    public ArrayList<GenericOrganisationIdentification1> getOthr() {
        return Othr;
    }

    public void setOthr(ArrayList<GenericOrganisationIdentification1> othr) {
        Othr = othr;
    }

    @Override
    public String toString() {
        return "OrganisationIdentification29{" +
                "AnyBIC='" + AnyBIC + '\'' +
                ", LEI='" + LEI + '\'' +
                ", Othr=" + Othr +
                '}';
    }
}
