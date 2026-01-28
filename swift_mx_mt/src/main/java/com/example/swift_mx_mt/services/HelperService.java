package com.example.swift_mx_mt.services;

import com.example.swift_mx_mt.helper.Helper;
import com.example.swift_mx_mt.helper.entities.CLEARINGSYSTEMCODE;
import com.example.swift_mx_mt.repository.helper.*;
import org.springframework.stereotype.Service;

@Service
public class HelperService {
    private final ReasonCodeRepository reasonCodeRepository;
    private final COUNTRYCODERepository countrycodeRepository;
    private final ExternalOrganisationIdentification1CodeRepository externalOrganisationIdentification1CodeRepository;
    private final ExternalPersonIdentification1CodeRepository externalPersonIdentification1CodeRepository;
    private final CLEARINGSYSTEMCODERepository CLEARINGSYSTEMCODERepository;
    public HelperService(ReasonCodeRepository reasonCodeRepository, COUNTRYCODERepository countrycodeRepository, ExternalOrganisationIdentification1CodeRepository externalOrganisationIdentification1CodeRepository, ExternalPersonIdentification1CodeRepository externalPersonIdentification1CodeRepository, CLEARINGSYSTEMCODERepository CLEARINGSYSTEMCODERepository) {
        this.reasonCodeRepository = reasonCodeRepository;
        this.countrycodeRepository = countrycodeRepository;
        this.externalOrganisationIdentification1CodeRepository = externalOrganisationIdentification1CodeRepository;
        this.externalPersonIdentification1CodeRepository = externalPersonIdentification1CodeRepository;
        this.CLEARINGSYSTEMCODERepository = CLEARINGSYSTEMCODERepository;
    }

    public void getDataOfREASONCODE() {
        Helper.REASONCODEList = reasonCodeRepository.findAll();
    }

    public void getDataOfCOUNTRYCODE() {
        Helper.COUNTRYCODEList = countrycodeRepository.findAll();
    }

    public void getDataOfExternalOrganisationIdentification1Code() {
        Helper.EXTERNAL_ORGANISATIONIDCODELIST = externalOrganisationIdentification1CodeRepository.findAll();
    }
    public void getDataOfExternalPersonIdentification1Code() {
        Helper.EXTERNALPERSONIDCODELIST = externalPersonIdentification1CodeRepository.findAll();
    }

    public void getDataOfClearingSystemCode() {
        Helper.CLEARINGSYSTEMCODELIST = CLEARINGSYSTEMCODERepository.findAll();
    }

}
