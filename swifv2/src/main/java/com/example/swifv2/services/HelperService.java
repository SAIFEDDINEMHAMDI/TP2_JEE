package com.example.swifv2.services;

import com.example.swifv2.helper.Helper;
import com.example.swifv2.models.mx.Sc_Mx_File;
import com.example.swifv2.repositrory.helper.*;
import com.example.swifv2.repositrory.mx.ScMxFileRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HelperService {

    private final ExternalClearingSystemIdentification1CodeRepository externalClearingSystemIdentification1CodeRepository;

    private final BUSINESSIDENTIFICATIONCODERepository BUSINESSIDENTIFICATIONCODERepository;

    private final CLEARINGSYSTEMCODERepository CLEARINGSYSTEMCODERepository;

    private final COUNTRYCODERepository countryCodeRepository;

    private final EXTERNALLOCALINSTRUMENT1CODERepository EXTERNALLOCALINSTRUMENT1CODERepository;

    private final ReasonCodeRepository reasonCodeRepository;

    private final ExternalCategoryPurpose1CodeRepository externalCategoryPurpose1CodeRepository;

    private final ExternalOrganisationIdentification1CodeRepository externalOrganisationIdentification1CodeRepository;

    private final ExternalPersonIdentification1CodeRepository externalPersonIdentification1CodeRepository;

    private final ExternalServiceLevel1CodeRepository externalServiceLevel1CodeRepository;

    private final ScMxFileRepository fileRepository;

    private final ExternalStatusReason1CodeRepository externalStatusReason1CodeRepository;

    private final ExternalReturnReason1CodeRepository externalReturnReason1CodeRepository;



    public HelperService(ExternalClearingSystemIdentification1CodeRepository externalClearingSystemIdentification1CodeRepository, BUSINESSIDENTIFICATIONCODERepository BUSINESSIDENTIFICATIONCODERepository, CLEARINGSYSTEMCODERepository CLEARINGSYSTEMCODERepository, COUNTRYCODERepository countryCodeRepository, EXTERNALLOCALINSTRUMENT1CODERepository EXTERNALLOCALINSTRUMENT1CODERepository, ReasonCodeRepository reasonCodeRepository, ExternalCategoryPurpose1CodeRepository externalCategoryPurpose1CodeRepository, ExternalOrganisationIdentification1CodeRepository externalOrganisationIdentification1CodeRepository, ExternalPersonIdentification1CodeRepository externalPersonIdentification1CodeRepository, ExternalServiceLevel1CodeRepository externalServiceLevel1CodeRepository, ScMxFileRepository fileRepository, ExternalStatusReason1CodeRepository externalStatusReason1CodeRepository, ExternalReturnReason1CodeRepository ExternalReturnReason1CodeRepository) {
        this.externalClearingSystemIdentification1CodeRepository = externalClearingSystemIdentification1CodeRepository;
        this.BUSINESSIDENTIFICATIONCODERepository = BUSINESSIDENTIFICATIONCODERepository;
        this.CLEARINGSYSTEMCODERepository = CLEARINGSYSTEMCODERepository;
        this.countryCodeRepository = countryCodeRepository;
        this.EXTERNALLOCALINSTRUMENT1CODERepository = EXTERNALLOCALINSTRUMENT1CODERepository;
        this.reasonCodeRepository = reasonCodeRepository;
        this.externalCategoryPurpose1CodeRepository = externalCategoryPurpose1CodeRepository;
        this.externalOrganisationIdentification1CodeRepository = externalOrganisationIdentification1CodeRepository;
        this.externalPersonIdentification1CodeRepository = externalPersonIdentification1CodeRepository;
        this.externalServiceLevel1CodeRepository = externalServiceLevel1CodeRepository;
        this.fileRepository = fileRepository;
        this.externalStatusReason1CodeRepository = externalStatusReason1CodeRepository;
        this.externalReturnReason1CodeRepository = ExternalReturnReason1CodeRepository;
    }

    public void getDataOfExternalClearingSystemIdentification1Code() {
        Helper.ExternalClearingSystemIdentification1CodeList = externalClearingSystemIdentification1CodeRepository.findAll();
    }

    public void getDataOfBUSINESSIDENTIFICATIONCODE() {
        Helper.BUSINESSIDENTIFICATIONCODEList = BUSINESSIDENTIFICATIONCODERepository.findAll();
    }

    public void getDataOfCLEARINGSYSTEMCODE() {
        Helper.CLEARINGSYSTEMCODEList = CLEARINGSYSTEMCODERepository.findAll();
    }


    public void getDataOfCOUNTRYCODE() {
        Helper.COUNTRYCODEList = countryCodeRepository.findAll();
    }

    public void getDataOfEXTERNALLOCALINSTRUMENT1CODE() {
        Helper.EXTERNALLOCALINSTRUMENT1CODEList = EXTERNALLOCALINSTRUMENT1CODERepository.findAll();
    }

    public void getDataOfREASONCODE() {
        Helper.REASONCODEList = reasonCodeRepository.findAll();
    }

    public void getDataOfEXTERNALCATEGORYPurpose1Code() {
        Helper.ExternalCategoryPurpose1CodeList = externalCategoryPurpose1CodeRepository.findAll();
    }

    public void getDataOfEXTERNALLOCALINSTRUMENT1Code() {
        Helper.EXTERNALLOCALINSTRUMENT1CODEList = EXTERNALLOCALINSTRUMENT1CODERepository.findAll();
    }

    public void getDataOfExternalOrganisationIdentification1Code() {
        Helper.ExternalOrganisationIdentification1CodeList = externalOrganisationIdentification1CodeRepository.findAll();
    }

    public void getDataOfPersonIdentification1Code() {
        Helper.ExternalPersonIdentification1CodeList = externalPersonIdentification1CodeRepository.findAll();
    }

    public void getDataOfExternalServiceLevel1Code() {
        Helper.ExternalServiceLevel1CodeList = externalServiceLevel1CodeRepository.findAll();
    }

    public void generateUETR() {
        List<String> temp = new ArrayList<>();
        for (int i = 0; i <= 9; i++)
            temp.add(i + "");
        for (char i = 'a'; i <= 'f'; i++)
            temp.add(i + "");
        while(true) {
            String UETR = "";
            for (int i = 0; i < 8; i++) {
                int randomInd = (int) (Math.random() * temp.size());
                UETR += temp.get(randomInd);
            }
            UETR += "-";
            for (int i = 0; i < 4; i++) {
                int randomInd = (int) (Math.random() * temp.size());
                UETR += temp.get(randomInd);
            }
            UETR += "-4";
            for (int i = 0; i < 3; i++) {
                int randomInd = (int) (Math.random() * temp.size());
                UETR += temp.get(randomInd);
            }

            int randomV = (int) (Math.random() * 3);
            if (randomV == 0)
                UETR += "8";
            else if (randomV == 1)
                UETR += "9";
            else if (randomV == 2)
                UETR += "a";
            else if (randomV == 3)
                UETR += "b";

            for (int i = 0; i < 3; i++) {
                int randomInd = (int) (Math.random() * temp.size());
                UETR += temp.get(randomInd);
            }

            for (int i = 0; i < 12; i++) {
                int randomInd = (int) (Math.random() * temp.size());
                UETR += temp.get(randomInd);
            }

            System.out.println("the value of UETR is " + UETR);
            Sc_Mx_File file = fileRepository.findByUetr(UETR);
            if (fileRepository.findByUetr(UETR) == null) {
                Helper.UETR = (UETR);
                break;
            }
        }
    }

    public void getDataOfExternalStatusReason1Code() {
        Helper.ExternalStatusReason1CodeList = this.externalStatusReason1CodeRepository.findAll();
    }

    public void getDataOfexternalReturnReason1Code() {
        Helper.ExternalReturnReason1CodeList = this.externalReturnReason1CodeRepository.findAll();
    }

}
