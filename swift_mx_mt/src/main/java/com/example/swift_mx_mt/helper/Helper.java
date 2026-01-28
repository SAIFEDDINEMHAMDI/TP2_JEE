package com.example.swift_mx_mt.helper;

import com.example.swift_mx_mt.helper.entities.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class Helper {

    public static List<ReasonCode> REASONCODEList;

    public static List<COUNTRYCODE> COUNTRYCODEList;

    public static List<ExternalOrganisationIdentification1Code> EXTERNAL_ORGANISATIONIDCODELIST;

    public static List<ExternalPersonIdentification1Code> EXTERNALPERSONIDCODELIST;

    public static List<CLEARINGSYSTEMCODE> CLEARINGSYSTEMCODELIST;

    public static List<ReasonCode> getREASONCODEList() {
        return REASONCODEList;
    }

    public static void setREASONCODEList(List<ReasonCode> REASONCODEList) {
        Helper.REASONCODEList = REASONCODEList;
    }

    public static List<COUNTRYCODE> getCOUNTRYCODEList() {
        return COUNTRYCODEList;
    }

    public static void setCOUNTRYCODEList(List<COUNTRYCODE> COUNTRYCODEList) {
        Helper.COUNTRYCODEList = COUNTRYCODEList;
    }

    public static List<ExternalOrganisationIdentification1Code> getExternalOrganisationidcodelist() {
        return EXTERNAL_ORGANISATIONIDCODELIST;
    }

    public static void setExternalOrganisationidcodelist(List<ExternalOrganisationIdentification1Code> externalOrganisationidcodelist) {
        EXTERNAL_ORGANISATIONIDCODELIST = externalOrganisationidcodelist;
    }

    public static List<ExternalPersonIdentification1Code> getEXTERNALPERSONIDCODELIST() {
        return EXTERNALPERSONIDCODELIST;
    }

    public static void setEXTERNALPERSONIDCODELIST(List<ExternalPersonIdentification1Code> EXTERNALPERSONIDCODELIST) {
        Helper.EXTERNALPERSONIDCODELIST = EXTERNALPERSONIDCODELIST;
    }

    public static List<CLEARINGSYSTEMCODE> getCLEARINGSYSTEMCODELIST() {
        return CLEARINGSYSTEMCODELIST;
    }

    public static void setCLEARINGSYSTEMCODELIST(List<CLEARINGSYSTEMCODE> CLEARINGSYSTEMCODELIST) {
        Helper.CLEARINGSYSTEMCODELIST = CLEARINGSYSTEMCODELIST;
    }
}
