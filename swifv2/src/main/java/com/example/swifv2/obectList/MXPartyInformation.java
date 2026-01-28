package com.example.swifv2.obectList;

import lombok.Getter;
import lombok.Setter;

public class MXPartyInformation {
	
	private String name;
    private String country;
    private String townName;
    private String otherId;
    private String bic;

    public MXPartyInformation() {
    }

    public MXPartyInformation(String name, String country, String townName, String otherId, String bic) {
        this.name = name;
        this.country = country;
        this.townName = townName;
        this.otherId = otherId;
        this.bic = bic;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getTownName() {
        return townName;
    }

    public void setTownName(String townName) {
        this.townName = townName;
    }

    public String getOtherId() {
        return otherId;
    }

    public void setOtherId(String otherId) {
        this.otherId = otherId;
    }

    public String getBic() {
        return bic;
    }

    public void setBic(String bic) {
        this.bic = bic;
    }
}
