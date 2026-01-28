package com.example.swifv2.obectList;
public class GenericOrganisationIdentification1 {
    private String Id;
    private String Issr;
    private OrganisationIdentificationSchemeName1Choice SchmeNm;

    public GenericOrganisationIdentification1() {
    }

    public GenericOrganisationIdentification1(String id, String issr, OrganisationIdentificationSchemeName1Choice schmeNm) {
        Id = id;
        Issr = issr;
        SchmeNm = schmeNm;
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    public String getIssr() {
        return Issr;
    }

    public void setIssr(String issr) {
        Issr = issr;
    }

    public OrganisationIdentificationSchemeName1Choice getSchmeNm() {
        return SchmeNm;
    }

    public void setSchmeNm(OrganisationIdentificationSchemeName1Choice schmeNm) {
        SchmeNm = schmeNm;
    }

    @Override
    public String toString() {
        return "GenericOrganisationIdentification1{" +
                "Id='" + Id + '\'' +
                ", Issr='" + Issr + '\'' +
                ", SchmeNm=" + SchmeNm +
                '}';
    }
}
