package com.example.swift_mx_mt.conv_func;

import com.example.swift_mx_mt.Object.*;
import com.example.swift_mx_mt.helper.Helper;
import com.example.swift_mx_mt.helper.entities.*;
import com.example.swift_mx_mt.models.conv.CurrencyAmountObject;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class convertionFunction {
    /// //***********aziz*****************///////////////
    private static final int MAX_LINES = 4;

    public static String MX_To_MTAgentGeneric(ClearingChannel2Code pathClearingChannel, CashAccount38 pathAccountIn,
                                              BranchAndFinancialInstitutionIdentification6 pathAgentIn, boolean IsAllowedOptionB,
                                              boolean IsAllowedOptionC, boolean IsAllowedClearingChannel, FinancialInstitutionIdentification18 pathOUt) {

        String bicfiValue = Optional.ofNullable(pathAgentIn)
                .map(BranchAndFinancialInstitutionIdentification6::getFinInstnId)
                .map(FinancialInstitutionIdentification18::getBICFI).orElse(null);

        String name = Optional.ofNullable(pathAgentIn).map(BranchAndFinancialInstitutionIdentification6::getFinInstnId)
                .map(FinancialInstitutionIdentification18::getNm).orElse(null);

        List<String> adrLineList = Optional.ofNullable(pathAgentIn)
                .map(BranchAndFinancialInstitutionIdentification6::getFinInstnId)
                .map(FinancialInstitutionIdentification18::getPstlAdr).map(PostalAddress24::getAdrLine)
                .orElse(Collections.emptyList());

        String adrLine1 = getAdrLinelist(adrLineList, 0);
        String adrLine2 = getAdrLinelist(adrLineList, 1);
        String adrLine3 = getAdrLinelist(adrLineList, 2);

        boolean hasClrSysMmbId = Optional.ofNullable(pathAgentIn)
                .map(BranchAndFinancialInstitutionIdentification6::getFinInstnId)
                .map(FinancialInstitutionIdentification18::getClrSysMmbId).isPresent();

        String clearingChannelCode = Optional.ofNullable(pathClearingChannel).map(ClearingChannel2Code::getClrChanl)
                .orElse(null);

        boolean isAccountInPresent = Optional.ofNullable(pathAccountIn).map(CashAccount38::getId).isPresent();

        if (bicfiValue != null) {
// return "1-okok";
            String temp = SubfunctionBIC(pathClearingChannel, pathAccountIn, pathAgentIn, IsAllowedOptionB, IsAllowedOptionC,
                    IsAllowedClearingChannel, pathOUt);
            if (temp.isEmpty())
                return pathOUt.getBICFI();
            return temp + "\n" + pathOUt.getBICFI();
        } else if (name != null && name.length() <= 35 && name.equals(adrLine1)
                && !"NOTPROVIDED".equals(name) && name.startsWith("//") && adrLine3 == null && !hasClrSysMmbId) {
//return "okok2";
            return SubfunctionNoEquivalentMXClearing(pathClearingChannel, pathAccountIn, pathAgentIn, IsAllowedOptionB,
                    IsAllowedOptionC, IsAllowedClearingChannel);
        } else if (hasClrSysMmbId && ((name == null || "NOTPROVIDED".equals(name)) &&
                (adrLine1 != null && adrLine2 == null))) {
//return "okok3";
            return SubfunctionOnlyClearingSystemMemberID(pathClearingChannel, pathAccountIn, pathAgentIn,
                    IsAllowedOptionB, IsAllowedOptionC, IsAllowedClearingChannel);
        } else if (!hasClrSysMmbId && isAccountInPresent && "NOTPROVIDED".equals(name) && adrLine1 != null
                && adrLine2 == null) {
//return "okok4";
            return SubfunctionOnlyAccount(pathClearingChannel, pathAccountIn, pathAgentIn, IsAllowedOptionB,
                    IsAllowedOptionC, IsAllowedClearingChannel);
        } else if (!hasClrSysMmbId && !isAccountInPresent && "NOTPROVIDED".equals(name) && adrLine2 == null
                && (adrLine1 != null && !"NOTPROVIDED".equals(adrLine1)
                || (IsAllowedClearingChannel && "RTGS".equals(clearingChannelCode) && "NOTPROVIDED".equals(adrLine1)))) {
// return "okok5";
            return SubfunctionExceptionCase(pathClearingChannel, pathAccountIn, pathAgentIn, IsAllowedOptionB,
                    IsAllowedOptionC, IsAllowedClearingChannel);
        } else {
//return "okok6";
            return SubfunctionNameAndAddress(pathClearingChannel, pathAccountIn, pathAgentIn, IsAllowedOptionB,
                    IsAllowedOptionC, IsAllowedClearingChannel);
        }
    }

    public static String MX_To_MTBICFI(BranchAndFinancialInstitutionIdentification6 MXAgentIdentification) {

        String BICFI = MXAgentIdentification.finInstnId.getBICFI();

        return BICFI;
    }

    public static String MX_To_MTClearingIdentifierAndChannel(BranchAndFinancialInstitutionIdentification6 mxAgent) {
        String mtPartyIdentifier = "";
        String mtClearingId = "";
        String MTClearingSystem = "";
        List<CLEARINGSYSTEMCODE> clearingCodes = Helper.getCLEARINGSYSTEMCODELIST();
        ClearingSystemMemberIdentification2 fCl = null;
        if (mxAgent != null && mxAgent.getFinInstnId() != null) {
            fCl = mxAgent.getFinInstnId().getClrSysMmbId();
        }

        if (fCl != null && fCl.getClrSysId() != null && fCl.getClrSysId().getCd() != null) {
            String mxClearingSystem = fCl.getClrSysId().getCd();
            String mxClearingMemberCode = fCl.getMmbId();
            for (int i = 0; i < clearingCodes.size(); i++) {
                if (clearingCodes.get(i).getMXCLEARING_SYSTEMLIST() != null && clearingCodes.get(i).getMXCLEARING_SYSTEMLIST().equals(mxClearingSystem)) {
                    MTClearingSystem = clearingCodes.get(i).getMTCLEARINGSYSTEMLIST();
                    break;
                }
            }
            if (MTClearingSystem == null || MTClearingSystem.isEmpty()) {
                MTClearingSystem = mxClearingSystem;
            }

            mtClearingId = "//" + MTClearingSystem + (mxClearingMemberCode != null ? mxClearingMemberCode : "");
        } else {
            mtClearingId = "";
        }

        String bic = null;
        if (mxAgent.getFinInstnId() != null) {
            bic = mxAgent.getFinInstnId().getBICFI();
        }

        if (bic != null && bic.length() >= 6 && bic.substring(4, 6).equals("US")) {
            mtPartyIdentifier = "//FW";
        } else if (bic != null) {
            mtPartyIdentifier = "//RT";
        } else if (mtClearingId.length() >= 5 && mtClearingId.substring(2, 4).equals("FW")) {
            mtPartyIdentifier = mtClearingId;
        } else {
            if (mtClearingId.length() < 32) {
                mtPartyIdentifier = "//RT" + mtClearingId;
            } else {
                mtPartyIdentifier = mtClearingId;
            }
        }

        return mtPartyIdentifier;
    }

    public static String SubfunctionOnlyClearingSystemMemberID(ClearingChannel2Code pathClearingChannel,
                                                               CashAccount38 pathAccountIn, BranchAndFinancialInstitutionIdentification6 pathAgentIn,
                                                               boolean isAllowedOptionB, boolean isAllowedOptionC, boolean isAllowedClearingChannel) {

        try {
            String MX_To_MTClearingIdentifierGeneric;

            if (isAllowedClearingChannel && "RTGS".equals(pathClearingChannel.getClrChanl())) {
                MX_To_MTClearingIdentifierGeneric = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
            } else {
                MX_To_MTClearingIdentifierGeneric = MX_To_MTClearingIdentifier(pathAgentIn);
            }

            List<String> adrLines = pathAgentIn.getFinInstnId().getPstlAdr().getAdrLine();
            if (adrLines.size() > 1 && adrLines.get(0) != null && !"NOTPROVIDED".equals(adrLines.get(0))) {
                if (isAllowedOptionC || isAllowedOptionB) {
                    MX_To_MTClearingIdentifierGeneric = pathAgentIn.getFinInstnId().getPstlAdr().getAdrLine().get(0);
                }
//           update by mortadha
            } else {
                if (isAllowedOptionC || isAllowedOptionB) {
                    MX_To_MTClearingIdentifierGeneric = "";
                }
            }

            return MX_To_MTClearingIdentifierGeneric;

        } catch (Exception e) {
            // Log l'exception si nécessaire
            System.err.println("Erreur dans SubfunctionOnlyClearingSystemMemberID : " + e.getMessage());
            // Retourne une valeur d'erreur par défaut
            return "T20197";
        }
    }

    private static String getAdrLinelist(List<String> adrLine, int index) {
        if (adrLine != null && index >= 0 && index < adrLine.size()) {
            return adrLine.get(index);
        }
        return null; // ou une valeur par défaut
    }

    public static String SubfunctionBIC(ClearingChannel2Code pathClearingChannel, CashAccount38 pathAccountIn,
                                        BranchAndFinancialInstitutionIdentification6 pathAgentIn, boolean isAllowedOptionB,
                                        boolean isAllowedOptionC, boolean isAllowedClearingChannel, FinancialInstitutionIdentification18 pathOUt) {
        // Step 1: Try to get BICFI. If present, return the corresponding Account
        // string.
        String bicfiString = MX_To_MTBICFI(pathAgentIn);
        pathOUt.setBICFI(bicfiString);
        if (pathAccountIn != null) {
            return MX_To_MTAccount(pathAccountIn); // Use the dedicated account converter
        }

        // Step 2: If BICFI is NOT present, check for Clearing Channel + RTGS.
        boolean isRtgsClearingChannel = Optional.ofNullable(pathClearingChannel).map(ClearingChannel2Code::getClrChanl)
                .filter("RTGS"::equals).isPresent();

        if (isAllowedClearingChannel && isRtgsClearingChannel) {
            return MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
        }

        // Step 3: If previous conditions not met, check for Clearing System Member ID.
        boolean hasClearingSystemMemberId = Optional.ofNullable(pathAgentIn)
                .map(BranchAndFinancialInstitutionIdentification6::getFinInstnId)
                .map(FinancialInstitutionIdentification18::getClrSysMmbId).isPresent();

        if (hasClearingSystemMemberId) {
            String temp = MX_To_MTClearingIdentifier(pathAgentIn);
            return temp;
        }

        // Step 4: If no conditions met, return null.
        return "";
    }

    public static String SubfunctionNoEquivalentMXClearing(ClearingChannel2Code pathClearingChannel,
                                                           CashAccount38 pathAccountIn, BranchAndFinancialInstitutionIdentification6 pathAgentIn,
                                                           boolean isAllowedOptionB, boolean isAllowedOptionC, boolean isAllowedClearingChannel) {

        List<String> adrLines = pathAgentIn.getFinInstnId().getPstlAdr().getAdrLine();
        boolean isAdrLine2Null = adrLines.size() > 2 && adrLines.get(1) == null;

        if (isAdrLine2Null) {
            if (isAllowedOptionC || isAllowedOptionB) {
                return MX_To_MTNameAndAddressToClearingSystemIdentifier(pathAgentIn);
            } else {
                return "T20197";
            }
        } else {
            if (isAllowedOptionB) {
                return MX_To_MTNameAndAddressToClearingSystemIdentifier(pathAgentIn);
            } else {
                return "T20197";
            }
        }
    }

    public static String MX_To_MTNameAndAddressToClearingSystemIdentifier(
            BranchAndFinancialInstitutionIdentification6 mxAgentIdentification) {

        if (mxAgentIdentification == null) {
            throw new IllegalArgumentException("MXAgentIdentification cannot be null.");
        }

        String bic = mxAgentIdentification.finInstnId.getBICFI();
        String clearingSystemMemberId = mxAgentIdentification.finInstnId.getClrSysMmbId().getMmbId();
        String name = mxAgentIdentification.finInstnId.getNm();
        List<String> addressLines = mxAgentIdentification.finInstnId.getPstlAdr().getAdrLine();

        if (bic != null) {
            throw new IllegalArgumentException("BIC is present, function not applicable.");
        }
        if (clearingSystemMemberId != null) {
            throw new IllegalArgumentException("ClearingSystem MemberIdentifier is present, function not applicable.");
        }
        if (name == null || name.length() > 35 || !name.equals(addressLines.get(0)) || !name.startsWith("//")) {
            throw new IllegalArgumentException(
                    "Preconditions not met: Name must be <= 35 characters, equal to addressLine[1], and start with '//'.");
        }

        String mxName = name;

        String mtPartyIdentifier = mxName;

        return mtPartyIdentifier;
    }

    public static String SubfunctionOnlyAccount(ClearingChannel2Code pathClearingChannel, CashAccount38 pathAccountIn,
                                                BranchAndFinancialInstitutionIdentification6 pathAgentIn, boolean isAllowedOptionB,
                                                boolean isAllowedOptionC, boolean isAllowedClearingChannel) {

        try {
            List<String> adrLines = pathAgentIn.getFinInstnId().getPstlAdr().getAdrLine();

            boolean conditionMet = adrLines.size() > 1 && adrLines.get(0) != null
                    && !"NOTPROVIDED".equals(adrLines.get(0));

            if (conditionMet) {
                if (isAllowedOptionB) {
                    return MX_To_MTAccount(pathAccountIn);
                }
                return "";
            } else {
                if (isAllowedOptionC || isAllowedOptionB) {
                    return MX_To_MTAccount(pathAccountIn);
                } else {
                    return "";
                }
            }

        } catch (Exception e) {
            System.err.println("Erreur dans SubfunctionOnlyAccount : " + e.getMessage());
            return "T20197"; // Valeur de secours en cas d'erreur
        }
    }

    public static String SubfunctionNameAndAddress(ClearingChannel2Code pathClearingChannel, CashAccount38 pathAccountIn,
                                                   BranchAndFinancialInstitutionIdentification6 pathAgentIn, boolean isAllowedOptionB,
                                                   boolean isAllowedOptionC, boolean isAllowedClearingChannel) {
        String nameAndAddress = "";
        try {
            FinancialInstitutionIdentification18 finInst = Optional.ofNullable(pathAgentIn)
                    .map(BranchAndFinancialInstitutionIdentification6::getFinInstnId).orElse(null);

            if (finInst == null) {
                System.err.println(
                        "Error: FinancialInstitutionIdentification18 (finInst) is null in SubfunctionNameAndAddress.");
                return "T20197_FinInstNull"; // Specific error for debugging
            }

            PostalAddress24 address = finInst.getPstlAdr();

            // --- First Block: Determine Name/Address Format ---
            if (address != null && address.getCtry() != null) {
                // return "1";
                nameAndAddress = MX_To_MTFinancialInstitutionNameAndStructuredAddress(pathAgentIn);
            } else if (address != null && address.getAdrLine() != null && !address.getAdrLine().isEmpty()) {
                String temp = MX_To_MTFinancialInstitutionNameAndUnstructuredAddress(pathAgentIn);
                nameAndAddress = temp;
                // return "1.2";
            } else if (finInst.getNm() != null) {
                nameAndAddress = MX_To_MTFinancialInstitutionNameAndStructuredAddress(pathAgentIn);
                // return "1.3";

            } else {
                nameAndAddress = "NOTPROVIDED\nNOTPROVIDED";
//                finInst.setNm("NOTPROVIDED");
//                PostalAddress24 defaultAddress = new PostalAddress24();
//                defaultAddress.setAdrLine(Collections.singletonList("NOTPROVIDED"));
//                finInst.setPstlAdr(defaultAddress);
            }

            // --- Second Block: Determine PartyIdentifier Format ---
            String partyIdentifier = "";
            boolean hasClrSysMmbId = Optional.ofNullable(finInst.getClrSysMmbId()).isPresent();
            String clearingChannelCode = Optional.ofNullable(pathClearingChannel).map(ClearingChannel2Code::getClrChanl)
                    .orElse(null);

            if (hasClrSysMmbId) {
                if (isAllowedClearingChannel && "RTGS".equals(clearingChannelCode)) {
                    // return "1.4";
                    partyIdentifier = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
                } else {
                    partyIdentifier = MX_To_MTClearingIdentifier(pathAgentIn);
//                      return "1.5";
                }
            } else {

                boolean isAccountInIdPresent = Optional.ofNullable(pathAccountIn).map(CashAccount38::getId).isPresent();

                if (isAccountInIdPresent) {
                    partyIdentifier = MX_To_MTAccount(pathAccountIn);

                } else if (isAllowedClearingChannel && "RTGS".equals(clearingChannelCode)) {
                    partyIdentifier = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
                }
            }
            return partyIdentifier + "\n" + nameAndAddress;

//            System.err.println(
//                    "Warning: SubfunctionNameAndAddress could not determine a specific MT format. Returning default error.");
//            return "T20197_NoMatch";

        } catch (Exception e) {
            System.err.println("Fatal error in SubfunctionNameAndAddress: " + e.getMessage());
            e.printStackTrace();
            return "T20197_Exception";
        }
    }


    public static String MX_To_MTSettlementAccount(String mxSettlementMethod, CashAccount38 mxSettlementAccount) {
        // ... (implementation as previously defined) ...
        // For brevity, using a simplified return here.
        String account = MX_To_MTAccount(mxSettlementAccount);
        if (account == null)
            return null;

        if ("INGA".equals(mxSettlementMethod)) {
            return "/C" + account;
        } else if ("INDA".equals(mxSettlementMethod)) {
            return account;
        } else {
            System.err.println("Unsupported MXSettlementMethod: " + mxSettlementMethod);
            return null;
        }
    }

    public static String SubfunctionExceptionCase(ClearingChannel2Code pathClearingChannel, CashAccount38 pathAccountIn,
                                                  BranchAndFinancialInstitutionIdentification6 pathAgentIn, boolean isAllowedOptionB,
                                                  boolean isAllowedOptionC, boolean isAllowedClearingChannel) {
        String returnVar = null;

        // Vérification de la présence de l'élément et qu'il n'est pas "NOTPROVIDED"
        if (pathAgentIn.finInstnId.getPstlAdr().getAdrLine().size() > 1
                && !pathAgentIn.finInstnId.getPstlAdr().getAdrLine().get(0).equals("NOTPROVIDED")) {

            if (isAllowedOptionB) {
                pathAgentIn.finInstnId.getPstlAdr()
                        .setTwnLctnNm(pathAgentIn.finInstnId.getPstlAdr().getAdrLine().get(1));

                if (isAllowedClearingChannel && "RTGS".equals(pathClearingChannel.getClrChanl())) {
                    returnVar = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
                }
            } else {
                return "T20197 ligne 254";
            }
        } else {
            if (isAllowedOptionC) {
                returnVar = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
            } else if (isAllowedOptionB) {
                returnVar = MX_To_MTClearingIdentifierAndChannel(pathAgentIn);
            }
        }

        return returnVar; // Retourner la variable contenant le résultat
    }

    public static String MX_To_MTRemittanceInformation2(PartyIdentification135 MXReturnUltimateCreditor, PartyIdentification135 MXReturnUltimateDebtor) {
        boolean UCIndicator = false, UDIndicator = false;
        String MTUltimateCreditor = "", MTUltimateDebtor = "", MT70FullString = "";


        if (MXReturnUltimateCreditor != null) {
            MTUltimateCreditor = MX_To_MTUltimateParty(MXReturnUltimateCreditor);
            if (!MTUltimateCreditor.isEmpty()) {
                UCIndicator = true;
                MTUltimateCreditor = "/ULTB/" + MTUltimateCreditor;

                if (MTUltimateCreditor.length() > 140) {
                    MT70FullString = MTUltimateCreditor.substring(0, 139) + "+";
                } else {
                    MT70FullString = MTUltimateCreditor;
                }
            }
        }


        if (MXReturnUltimateDebtor != null) {
            MTUltimateDebtor = MX_To_MTUltimateParty(MXReturnUltimateDebtor);
            if (!MTUltimateCreditor.isEmpty()) {
                UDIndicator = true;

                if (UCIndicator) {
                    int RemainingLine = 140 - MT70FullString.length() - 8;
                    if (RemainingLine > 0) {
                        if (MTUltimateDebtor.length() > RemainingLine) {
                            MT70FullString = MT70FullString + "///ULTD/" + MTUltimateDebtor.substring(0, RemainingLine - 1) + "+";
                        } else {
                            MT70FullString = MT70FullString + "///ULTD/" + MTUltimateDebtor;
                        }
                    }
                } else {
                    int RemainingLine = 140 - MT70FullString.length() - 6;
                    if (RemainingLine > 0) {
                        if (MTUltimateDebtor.length() > RemainingLine) {
                            MT70FullString = "/ULTD/" + MTUltimateDebtor.substring(0, RemainingLine - 1) + "+";
                        } else {
                            MT70FullString = "/ULTD/" + MTUltimateDebtor;
                        }
                    }
                }
            }
        }


        String MTRemittanceInfo = "";
        if (MT70FullString.length() > 105) {
            MTRemittanceInfo = MT70FullString.substring(0, 35) + "\n" + MT70FullString.substring(35, 70) + "\n" + MT70FullString.substring(70, 105) + MT70FullString.substring(105);
        } else if (MT70FullString.length() > 70) {
            MTRemittanceInfo = MT70FullString.substring(0, 35) + "\n" + MT70FullString.substring(35, 70) + "\n" + MT70FullString.substring(70);
        } else if (MT70FullString.length() > 35) {
            MTRemittanceInfo = MT70FullString.substring(0, 35) + "\n" + MT70FullString.substring(35);
        } else {
            MTRemittanceInfo = MT70FullString;
        }

        return MTRemittanceInfo;

    }

    public static String MX_To_MTUltimateParty(PartyIdentification135 mxUltimateParty) {
        if (mxUltimateParty == null) return "";

        // Extract fields
        String mxBIC = mxUltimateParty.getId() != null && mxUltimateParty.getId().getOrgId() != null
                ? mxUltimateParty.getId().getOrgId().getAnyBIC()
                : null;

        if (mxBIC != null && !mxBIC.isEmpty()) {
            return mxBIC;
        }

        String mxName = mxUltimateParty.getNm();
        String mxCountry = mxUltimateParty.getPstlAdr() != null ? mxUltimateParty.getPstlAdr().getCtry() : null;
        String mxTownName = mxUltimateParty.getPstlAdr() != null ? mxUltimateParty.getPstlAdr().getTwnNm() : null;
        String mxIdentification = null;

        // Search for identification
        if (mxUltimateParty.getId() != null) {
            if (mxUltimateParty.getId().getOrgId() != null &&
                    mxUltimateParty.getId().getOrgId().getOthr() != null &&
                    !mxUltimateParty.getId().getOrgId().getOthr().isEmpty()) {
                mxIdentification = mxUltimateParty.getId().getOrgId().getOthr().get(0).getId();
            } else if (mxUltimateParty.getId().getPrvtId() != null &&
                    mxUltimateParty.getId().getPrvtId().getOthr() != null &&
                    !mxUltimateParty.getId().getPrvtId().getOthr().isEmpty()) {
                mxIdentification = mxUltimateParty.getId().getPrvtId().getOthr().get(0).getId();
            }
        }

        // Case 1: Name present
        if (mxName != null && !mxName.isEmpty()) {
            if (mxCountry != null && !mxCountry.isEmpty()) {
                if (mxTownName != null && !mxTownName.isEmpty()) {
                    return mxName + "/" + mxCountry + "/" + mxTownName;
                } else {
                    return mxName + "/" + mxCountry;
                }
            } else {
                if (mxIdentification != null && !mxIdentification.isEmpty()) {
                    return mxName + "/" + mxIdentification;
                } else {
                    return mxName;
                }
            }
        }

        // Case 2: Name is empty
        if (mxIdentification != null && !mxIdentification.isEmpty()) {
            return mxIdentification;
        }

        return "";
    }


    public static String MX_To_MTAccount(CashAccount38 CashAccount38_v) {
        try {
            // Attempt to get IBAN
            if (CashAccount38_v != null && CashAccount38_v.getId() != null
                    && CashAccount38_v.getId().getIban() != null) {
                return "/" + CashAccount38_v.getId().getIban();
            }
            // If IBAN is not present, attempt to get Other Identification
            else if (CashAccount38_v != null && CashAccount38_v.getId() != null
                    && CashAccount38_v.getId().getOthr() != null && CashAccount38_v.getId().getOthr().getId() != null) {
                String account_v = CashAccount38_v.getId().getOthr().getId();

                // Safely check SchemeName Code
                if (CashAccount38_v.getId().getOthr().getSchmeNm() != null
                        && "CUID".equals(CashAccount38_v.getId().getOthr().getSchmeNm().getCd())
                        && account_v.length() == 6) {
                    return "//CH" + account_v;
                } else {
                    return "/" + account_v;
                }
            }
            // If no valid path found, return null or a specific error message.
            return null; // Or "probleme yal khou"; if that's the desired default
        } catch (NullPointerException e) {
            // Log the exception for debugging purposes, but don't just return a generic
            // string.
            // It's usually better to return null or throw a more specific exception.
            System.err.println("NullPointerException in MX_To_MTAccount: " + e.getMessage());
            return null; // Or "probleme yal khou"; if that's the desired default for errors
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            System.err.println("An unexpected error occurred in MX_To_MTAccount: " + e.getMessage());
            return null; // Or "probleme yal khou";
        }
    }

    public static String extractBetweenPattern(String value, String fromPattern, String... toPatterns) {
        return extractBetweenPattern(value, fromPattern, Arrays.asList(toPatterns));
    }

    public static String extractBetweenPattern(String value, String fromPattern, List<String> toPatterns) {
        if (value == null || fromPattern == null || fromPattern.isEmpty()) {
            return "";
        }

        Pattern fromRegex = Pattern.compile(Pattern.quote(fromPattern));
        Matcher fromMatcher = fromRegex.matcher(value.replace("\r\n", "")); // Optimize: Apply replace once

        if (!fromMatcher.find()) {
            return "";
        }

        int startIndex = fromMatcher.end();
        int endIndex = value.length();

        if (toPatterns != null && !toPatterns.isEmpty()) {
            int firstMatchIndex = -1;

            for (String toPattern : toPatterns) {
//                Pattern toRegex = Pattern.compile(Pattern.quote(toPattern));
                Pattern toRegex = Pattern.compile(toPattern);
                Matcher toMatcher = toRegex.matcher(value);
                if (toMatcher.find(startIndex)) {
                    if (firstMatchIndex == -1 || toMatcher.start() < firstMatchIndex) {
                        firstMatchIndex = toMatcher.start();
                    }
                }
            }

            if (firstMatchIndex != -1) {
                endIndex = firstMatchIndex;
            }
        }

        return value.substring(startIndex, endIndex).replace("\r\n", ""); // Ensure no CRLF in the result
    }

    public static String MX_To_MTAnyBIC(PartyIdentification135 mxPartyIdentification) {
        String anyBic = null;
        if (mxPartyIdentification != null && mxPartyIdentification.getId() != null) {
            Party38Choice partyChoice = mxPartyIdentification.getId();
            if (partyChoice.getOrgId() != null) {
                OrganisationIdentification29 orgId = partyChoice.getOrgId();
                anyBic = orgId.getAnyBIC();
            }
        }

        return anyBic;
    }

    public static String MX_To_MTFATFNameAndAddress(PartyIdentification135 mxPartyIdentification, CashAccount38 mxPartyAccount) {
//     update by mortadha
        String mtNameAndAddress = MX_To_MTPartyNameAndStructuredAddress(mxPartyIdentification).toString();
        String mtCode8 = "";
        String mtCode6 = "";
        String mtCode7 = "";
        String mtCode4 = "";
        String mtCode5 = "";
        String[] mtTable = new String[6];
        for (int i = 0; i < 6; i++)
            mtTable[i] = "";
        String[] mtCode;
        String issuerCountryCode;
        boolean missingInformationFlag;
        String additionalInformation = "";
        int numberOfAvailableLines;


        String[] res = MX_To_MTFATFIdentification(mxPartyIdentification);
        mtCode8 = res[1];
        if (mxPartyAccount == null) {

            if (res[1].length() > 35) {
                mtCode8 = res[1].substring(0, 34) + "+";
            }
            mtTable[0] = mtCode8;
        }
        if (mxPartyIdentification.getId().getPrvtId() != null && mxPartyIdentification.getId().getPrvtId().getDtAndPlcOfBirth() != null) {
            // MX_To_MTBirthInformation
            mtCode4 = MX_To_MTBirthInformation(mxPartyIdentification)[0];
            mtCode5 = MX_To_MTBirthInformation(mxPartyIdentification)[1];
            mtTable[1] = mtCode4;
            mtTable[2] = mtCode5;

        }
        if (mxPartyIdentification.getId().getPrvtId().getOthr() != null) {
//MX_To_MTFATFID_CUST_NIDN
            mtCode6 = MX_To_MTFATFID_CUST_NIDN(mxPartyIdentification, mxPartyAccount, res[0])[0];
            mtCode7 = MX_To_MTFATFID_CUST_NIDN(mxPartyIdentification, mxPartyAccount, res[0])[1];
            mtTable[3] = mtCode6;
            mtTable[4] = mtCode7;
        }
        if (mxPartyIdentification.getId().getOrgId().getLei() != null) {
            mtCode6 = mxPartyIdentification.getId().getOrgId().getLei();
            if (mxPartyIdentification.getPstlAdr().getCtry() != null) {
                issuerCountryCode = mxPartyIdentification.getPstlAdr().getCtry();
            } else {
                issuerCountryCode = "CH";
            }
            mtCode6 = "6/" + issuerCountryCode + "/LEIC/" + mtCode6;
            mtTable[3] = mtCode6;
        }
//     should i verify it with firas inchlh
        if (mtTable[0].isEmpty() && mtTable[1].isEmpty() && mtTable[2].isEmpty() && mtTable[3].isEmpty()
                && mtTable[4].isEmpty()) {
            return mtNameAndAddress;
        }
        numberOfAvailableLines = ReturnFirstLineEmpty(mtNameAndAddress, 4);
        if (numberOfAvailableLines == 0) {
            return mtNameAndAddress;
        } else {
            numberOfAvailableLines = 4 - numberOfAvailableLines;
            additionalInformation = mtNameAndAddress;
            if (numberOfAvailableLines == 1) {
                if (!mtTable[3].isEmpty()) {
                    additionalInformation += "\n" + mtTable[3];
                } else if (!mtTable[4].isEmpty()) {
                    additionalInformation += "\n" + mtTable[4];
                } else if (!mtTable[0].isEmpty()) {
                    additionalInformation += "\n" + mtTable[1];
                }
               if (!additionalInformation.isEmpty()) {
                   mtNameAndAddress += "\n" + additionalInformation;
//                  appendToNextLine(mtNameAndAddress, additionalInformation);
               }
                if ((mtTable[4] != null && mtTable[5] != null) || (mtTable[4] != null && mtTable[1] != null)
                        || (mtTable[5] != null && mtTable[1] != null)) {
                    return mtNameAndAddress;
                }
            }
            // Contribution Firas Bejaoui
            if (numberOfAvailableLines == 2) {
                if (mtTable[2] != null && mtTable[3] != null) {
                    additionalInformation += mtTable[2] + "\r\n" + mtTable[3];
                } else {
                    if (!mtTable[4].isEmpty()) {
                        additionalInformation += mtTable[4];
                    } else if (!mtTable[5].isEmpty()) {
                        additionalInformation += mtTable[5];
                    } else if (!mtTable[1].isEmpty()) {
                        additionalInformation += mtTable[1];
                    }
                    if (Objects.equals(additionalInformation, mtTable[4]) && mtTable[5] != null) {
                        additionalInformation = additionalInformation + mtTable[5];
                    } else if (mtTable[5].isEmpty() && Objects.equals(additionalInformation, mtTable[4])) {
                        additionalInformation = additionalInformation + mtTable[1];
                    }
                    if (Objects.equals(additionalInformation, mtTable[5]) && mtTable[1] != null) {
                        additionalInformation = additionalInformation + mtTable[1];
                    }
                }
            }

            if (numberOfAvailableLines == 3) {
                if (mtTable[2] != null && mtTable[3] != null) {

                    if (!mtTable[4].isEmpty()) {
                        additionalInformation += mtTable[4];
                    } else if (!mtTable[5].isEmpty()) {
                        additionalInformation += mtTable[5];
                    } else if (!mtTable[1].isEmpty()) {
                        additionalInformation += mtTable[1];
                    }
                    additionalInformation += mtTable[2] + "\r\n" + mtTable[3] + "\r\n" + additionalInformation;
                } else {
                    if (!mtTable[4].isEmpty()) {
                        additionalInformation += mtTable[4] + "\r\n" + mtTable[5] + "\r\n" + mtTable[1];
                    } else if (!mtTable[5].isEmpty()) {
                        additionalInformation += mtTable[5] + "\r\n" + mtTable[1];
                    } else if (!mtTable[1].isEmpty()) {
                        additionalInformation += mtTable[1];
                    }
                }
            }

        }
        return additionalInformation;
    }

    public static int returnFirstLine(String target, int n) {
        if (target == null) {
            return 0;
        }
        String[] lines = target.split("\r\n", -1);
        int limit = Math.min(n, lines.length);

//        for (int i = 0; i < limit; i++) {
//            String line = lines[i];
//            if (line.length() == 35 && line.chars().allMatch(c -> c == ' ')) {
//                return i + 1;
//            }
//        }
        return n - lines.length;
    }

    public static String[] MX_To_MTFATFID_CUST_NIDN(PartyIdentification135 mxParty, CashAccount38 mxAccount,
                                                    String mtPartyIdentifier) {
        List<GenericPersonIdentification1> othrList3 = (List<GenericPersonIdentification1>) mxParty.getId().getPrvtId()
                .getOthr();
        List<String> countries = Helper.getCOUNTRYCODEList().stream().map(COUNTRYCODE::getCodeValue).toList();
        String mxSchemaCode = "";
        boolean mtCode6Indicator = false;
        boolean mtCode7Indicator = false;
        boolean successfulFATF = false;
        int index6 = 0;
        int index7 = 0;
        String mxIssuer = "";
        String mtIssuer = "";
        String mxIdentifier;
        String mtCountryCode = "";
        String mtnIdn = "";
        boolean structedAddressIndicator;
        boolean flagMissingInformation;
        String mtCust = "";
        String countryCode;
        for (int i = 0; i < othrList3.size(); i++) {
            mxSchemaCode = othrList3.get(i).getSchmeNm().getCd();
            if (mxSchemaCode.equals("CUST")) {
                mtCode6Indicator = true;
                index6 = i;
            }
            if (mxSchemaCode.equals("NIDN")) {
                mtCode7Indicator = true;
                index7 = i;
            }
        }

        if (mtCode6Indicator && (mxAccount != null || (mxAccount == null && !mtPartyIdentifier.equals("/NOTPROVIDED")
                && !mtPartyIdentifier.substring(0, 4).equals("CUST")))) {
            mxIssuer = othrList3.get(index6).getIssr();
            mxIdentifier = othrList3.get(index6).getId();
            boolean isCountryCode = true;
//                    isCountryCode(mxIssuer.substring(0, 2));
            if (countries.contains(mxIssuer.substring(0, 2)) && mxIssuer.substring(2, 3).equals("/") && mxIssuer.length() > 3) {
                mtCountryCode = mxIssuer.substring(0, 2);
                mtIssuer = mxIssuer.substring(3);
                successfulFATF = true;
            } else if (!mxIssuer.isEmpty() && countries.contains(mxIssuer) && mxIssuer.length() == 2) {
                mtCountryCode = mxIssuer;
                mtIssuer = "";
                successfulFATF = true;
            } else {
                if (!mxIssuer.isEmpty()) {
                    mtIssuer = mxIssuer;
                }
                if (mxParty.getPstlAdr().getCtry() != null) {
                    mtCountryCode = mxParty.getPstlAdr().getCtry();
                    successfulFATF = true;
                } else if (mxParty.getPstlAdr().getAdrLine() != null) {
                    // SubfunctionExtractCountryCodeAddressLine
                    mtCountryCode = subfunctionExtractCountryCodeAddressLine(mxParty, successfulFATF);
                }
                if (mxParty.getCtryOfRes() != null && !successfulFATF) {
                    mtCountryCode = mxParty.getCtryOfRes();
                    successfulFATF = true;
                }
            }

            if (successfulFATF) {
                mtCust = "6/" + mtCountryCode + "/" + mtIssuer + "/" + mxIdentifier;
                if (mtCust.length() > 35) {
                    mtCust = mtCust.substring(0, 34) + "+";
                }
            } else {
                flagMissingInformation = true;
            }
        }
        successfulFATF = false;
        if (mtCode7Indicator && (mxAccount != null || (mxAccount == null && !mtPartyIdentifier.equals("/NOTPROVIDED")
                && !mtPartyIdentifier.substring(0, 4).equals("NIDN")))) {
            mxIdentifier = othrList3.get(index7).getId();
//            mxIssuer = othrList3.get(index7).getIssr();
            boolean isCountryCode = true;
//                    isCountryCode(mxIssuer.substring(0, 2));
            if (mxIssuer.length() > 2 && countries.contains(mxIssuer.substring(0, 2))) {
                mtCountryCode = mxIssuer.substring(0, 2);
                successfulFATF = true;
            } else {
                if (mxParty.getPstlAdr().getCtry() != null) {
                    mtCountryCode = mxParty.getPstlAdr().getCtry();
                    successfulFATF = true;
                } else if (mxParty.getPstlAdr().getAdrLine() != null) {
                    mtCountryCode = subfunctionExtractCountryCodeAddressLine(mxParty, successfulFATF);
                }
                if (mxParty.getCtryOfRes() != null && !successfulFATF) {
                    mtCountryCode = mxParty.getCtryOfRes();
                    successfulFATF = true;
                }
            }
            if (successfulFATF) {
                mtnIdn = "7/" + mtCountryCode + "/" + mxIdentifier;
                if (mtnIdn.length() > 35) {
                    mtnIdn = mtnIdn.substring(0, 34) + "+";
                } else {
                    flagMissingInformation = true;
                }
            }
        }
        return new String[]{mtCust, mtnIdn};
    }

    public static String subfunctionExtractCountryCodeAddressLine(PartyIdentification135 mxParty, boolean successfulFATF) {
        boolean structuredAddressIndicator;
        structuredAddressIndicator = MX_To_MTAddressLineType(mxParty);
        List<String> adr = mxParty.getPstlAdr().getAdrLine();
        String countryCode = "";
        if (structuredAddressIndicator) {
            for (int i = 0; i < adr.size(); i++) {
                if (adr.get(i).substring(0, 2) == "3/") {
                    countryCode = adr.get(i).substring(2, 2);
                    successfulFATF = true;
                }
            }
        }
        return countryCode;
    }

    public static String[] MX_To_MTBirthInformation(PartyIdentification135 mxParty) {
        Date mxBirthDate = mxParty.getId().getPrvtId().getDtAndPlcOfBirth().getBirthDt();
        String mxBirthPlace = mxParty.getId().getPrvtId().getDtAndPlcOfBirth().getCityOfBirth();
        String mxBirthCountry = mxParty.getId().getPrvtId().getDtAndPlcOfBirth().getCtryOfBirth();
//MX_To_MTDate
        String mtBirthDate = MX_To_MTDate(mxBirthDate.toString());
        mtBirthDate = "4/" + mtBirthDate;
        if (mxBirthPlace.length() > 30) {
            mxBirthPlace = mxBirthPlace.substring(0, 29) + "+";
        }
        String mtCountryAndPlaceOfBirth = "5/" + mxBirthCountry + "/" + mxBirthPlace;
        return new String[]{mtBirthDate, mtCountryAndPlaceOfBirth};
    }

    public static String replacePattern(String input, String target, String replacement) {
        return input.replace(target, replacement);
    }

    public static String MX_To_MTClearingIdentifier(
            BranchAndFinancialInstitutionIdentification6 financialInstitutionIdentification) {
        String mtPartyIdentifier = "";

        ClearingSystemMemberIdentification2 fCl = financialInstitutionIdentification.getFinInstnId().getClrSysMmbId();
        ;
        List<CLEARINGSYSTEMCODE> clrSysCodes = Helper.getCLEARINGSYSTEMCODELIST();
        if (fCl != null && fCl.getClrSysId().getCd() != null) {
            String mxClearingSystem = fCl.getClrSysId().getCd();
            String mxClearingMemberCode = fCl.getMmbId();
            String mtClearingSystem = "";

            for (int i = 0; i < clrSysCodes.size(); i++) {
                if (clrSysCodes.get(i) != null && clrSysCodes.get(i).getMXCLEARING_SYSTEMLIST() != null && mxClearingSystem.equals(clrSysCodes.get(i).getMXCLEARING_SYSTEMLIST())) {
                    mtClearingSystem = clrSysCodes.get(i).getMTCLEARINGSYSTEMLIST();
                }
            }

            if (mtClearingSystem.isEmpty()) {
                mtClearingSystem = mxClearingSystem;
            }

            // Build output parameter.
            // MTClearingId is a local variable
            String mtClearingId = "//" + mtClearingSystem + mxClearingMemberCode;

            if (mtClearingId.substring(2, 4).equals("FW")
                    && financialInstitutionIdentification.getFinInstnId().getBICFI() != null) {
                mtPartyIdentifier = "";
            } else if ((mtClearingId.substring(2, 4).equals("CP") || mtClearingId.substring(2, 4).equals("RU")
                    || mtClearingId.substring(2, 4).equals("SW"))
                    && financialInstitutionIdentification.getFinInstnId().getBICFI() != null
                    && financialInstitutionIdentification.getFinInstnId().getBICFI() != "") {
                mtPartyIdentifier = "";
            } else {

                mtPartyIdentifier = mtClearingId;
            }
        }

        return mtPartyIdentifier;
    }

    public static String MX_To_MTFinancialInstitutionNameAndStructuredAddress(
            BranchAndFinancialInstitutionIdentification6 mxAgent) {
        String[] mtNameAndAddressTable = new String[MAX_LINES];
        String[] mxTable2 = new String[10];
        String[] mxTable3 = new String[7];

        SubfunctionntAgentFillMXTable2(mxAgent, mxTable2);
        PostalAddress24 mxPostalAddress = mxAgent.getFinInstnId().getPstlAdr();

        mxTable3[0] = mxPostalAddress.getCtry();
        mxTable3[1] = mxPostalAddress.getTwnNm();
        mxTable3[2] = mxPostalAddress.getPstCd();
        mxTable3[3] = mxPostalAddress.getCtrySubDvsn();
        mxTable3[4] = mxPostalAddress.getTwnLctnNm();
        mxTable3[5] = mxPostalAddress.getDstrctNm();

        String mxNumber1 = mxAgent.getFinInstnId().getNm();
        if (mxNumber1 == null || mxNumber1.trim().isEmpty()) {
            mxNumber1 = "NOTPROVIDED";
        }

        int numberRemainingLines = handleNameTruncation(mxNumber1, mtNameAndAddressTable);

        if (mxTable3[0] == null || mxTable3[0].isEmpty()) {
            appendLinesToResult(mtNameAndAddressTable, numberRemainingLines);
            return concatenateMtNameAndAddressAsString(mtNameAndAddressTable);
        }

        String mxNumber2 = buildMxNumber2(mxTable2);
        String mxNumber3 = buildMxNumber3(mxTable3);
//     updated by mortadha
        boolean mxNumber2Present = false;
        if (mxNumber2 == null || !mxNumber2.trim().isEmpty()) {
            mxNumber2Present = true;
        }
        if (numberRemainingLines == 3) {
            int nextIndex = 4 - numberRemainingLines;
            if (mxNumber2Present) {
                if (mxNumber3.length() > 70) {
                    if (mxNumber2.length() > 35) {
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 34) + "+";
                    } else {
                        mtNameAndAddressTable[nextIndex] = mxNumber2;
                    }
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35, 69) + "+";
                } else if (mxNumber3.length() > 35) {
                    if (mxNumber2.length() > 35) {
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 34) + "+";
                    } else {
                        mtNameAndAddressTable[nextIndex] = mxNumber2;
                    }
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35);
                } else {
                    if (mxNumber2.length() > 70) {
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 35);
                        nextIndex++;
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(35, 69) + "+";
                        nextIndex++;
                    } else if (mxNumber2.length() > 35) {
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 35);
                        nextIndex++;
                        mtNameAndAddressTable[nextIndex] = mxNumber2.substring(35);
                        nextIndex++;
                    } else {
                        mtNameAndAddressTable[nextIndex] = mxNumber2;
                        nextIndex++;
                    }
                    mtNameAndAddressTable[nextIndex] = mxNumber3;
                }
            } else {
                if (mxNumber3.length() > 105) {
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35, 70);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(70, 104) + "+";
                } else if (mxNumber3.length() > 70) {
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35, 71);
                } else if (mxNumber3.length() > 35) {
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35);
                } else {
                    mtNameAndAddressTable[nextIndex] = mxNumber3;
                }
            }
        }

        if (numberRemainingLines == 2) {
            int nextIndex = 4 - numberRemainingLines;
            if (mxNumber2Present) {
                if (mxNumber2.length() > 35) {
                    mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 34) + "+";
                } else {
                    mtNameAndAddressTable[nextIndex] = mxNumber2;
                }
                nextIndex++;
                if (mxNumber2.length() > 35) {
                    mtNameAndAddressTable[nextIndex] = mxNumber2.substring(0, 34) + "+";
                } else {
                    mtNameAndAddressTable[nextIndex] = mxNumber2;
                }
            } else {
                if (mxNumber3.length() > 70) {
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35, 69) + "+";
                } else if (mxNumber3.length() > 35) {
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(0, 35);
                    nextIndex++;
                    mtNameAndAddressTable[nextIndex] = mxNumber3.substring(35);
                } else {
                    mtNameAndAddressTable[nextIndex] = mxNumber3;
                }
            }
        }

        String mtNameAndAddress = "";

        for (int i = 0; i < mtNameAndAddressTable.length; i++) {
            if (mtNameAndAddressTable[i] != null && !mtNameAndAddressTable[i].trim().isEmpty()) {
                if (!mtNameAndAddress.isEmpty())
                    mtNameAndAddress += "\n";
                mtNameAndAddress += mtNameAndAddressTable[i];
            }
        }

        return mtNameAndAddress;
//     String[] filledLines = fillMtNameAndAddress(mtNameAndAddressTable, mxNumber1, mxNumber2, mxNumber3,
//           numberRemainingLines);
//     return concatenateMtNameAndAddressAsString(filledLines);
    }

    public static String SubfunctionntAgentFillMXTable2(BranchAndFinancialInstitutionIdentification6 MXAgent, String[] MXTable2) {
        PostalAddress24 MXPostalAddress;
        List<String> MXAddressLines;

        // Récupération de l'adresse postale
        MXPostalAddress = MXAgent.finInstnId.getPstlAdr();

        // Initialisation de MXAddressLines
        MXAddressLines = new ArrayList<>();

        if (MXPostalAddress.getAdrLine() != null && !MXPostalAddress.getAdrLine().isEmpty()) {
            // Ajout de la première ligne d'adresse
            MXAddressLines.add(MXPostalAddress.getAdrLine().get(0));

            // Vérification de la deuxième ligne d'adresse
            if (MXPostalAddress.getAdrLine().size() > 1) {
                String secondLine = MXPostalAddress.getAdrLine().get(1);
                if (secondLine != null) {
                    // Vérification de la longueur
                    if (secondLine.length() < 70) {
                        MXAddressLines.add(secondLine);
                    } else {
                        MXAddressLines.set(0, MXAddressLines.get(0) + " " + secondLine);
                    }
                }
            }

            // Remplissage de MXTable2
            MXTable2[0] = MXPostalAddress.getStrtNm();
            MXTable2[1] = MXPostalAddress.getBldgNb();
            MXTable2[2] = String.join(", ", MXAddressLines); // Joindre les lignes d'adresse
            MXTable2[3] = MXPostalAddress.getBldgNm();
            MXTable2[4] = MXPostalAddress.getFlr();
            MXTable2[5] = MXPostalAddress.getPstBx();
            MXTable2[6] = MXPostalAddress.getRoom();
            MXTable2[7] = MXPostalAddress.getDept();
            MXTable2[8] = MXPostalAddress.getSubDept();
        } else {
            // Si aucune adresse n'est présente, remplir avec des valeurs par défaut
            MXTable2[0] = MXPostalAddress.getStrtNm();
            MXTable2[1] = MXPostalAddress.getBldgNb();
            MXTable2[2] = MXPostalAddress.getBldgNm();
            MXTable2[3] = MXPostalAddress.getFlr();
            MXTable2[4] = MXPostalAddress.getPstBx();
            MXTable2[5] = MXPostalAddress.getRoom();
            MXTable2[6] = MXPostalAddress.getDept();
            MXTable2[7] = MXPostalAddress.getSubDept();
        }

        return null; // Ou une autre valeur appropriée
    }

    private static int handleNameTruncation(String mxNumber1, String[] mtNameAndAddressTable) {
        int numberRemainingLines;
        if (mxNumber1.length() > 70) {
            mtNameAndAddressTable[0] = mxNumber1.substring(0, 35);
            mtNameAndAddressTable[1] = mxNumber1.substring(35, 70) + "+";
            numberRemainingLines = 2;
        } else if (mxNumber1.length() > 35) {
            mtNameAndAddressTable[0] = mxNumber1.substring(0, 35);
            mtNameAndAddressTable[1] = mxNumber1.substring(35);
            numberRemainingLines = 2;
        } else {
            mtNameAndAddressTable[0] = mxNumber1;
            numberRemainingLines = 3;
        }
        return numberRemainingLines;
    }

    private static String buildMxNumber2(String[] mxTable2) {
        StringBuilder mxNumber2 = new StringBuilder();
        for (String element : mxTable2) {
            if (element != null && !element.isEmpty()) {
                if (mxNumber2.length() > 0) {
                    mxNumber2.append(", ");
                }
                mxNumber2.append(element);
            }
        }
        return mxNumber2.toString();
    }

    private static String buildMxNumber3(String[] mxTable3) {
        StringBuilder mxNumber3 = new StringBuilder();
        if (mxTable3[0] != null) {
            mxNumber3.append(mxTable3[0]).append("/");
        }
        if (mxTable3[1] != null) {
            mxNumber3.append(mxTable3[1]);
        }
        for (int i = 2; i < mxTable3.length; i++) {
            if (mxTable3[i] != null) {
                mxNumber3.append(", ").append(mxTable3[i]);
            }
        }
        return mxNumber3.toString();
    }

    public static String MX_To_MTFinancialInstitutionNameAndUnstructuredAddress(BranchAndFinancialInstitutionIdentification6 mxAgent) {
        String nameMx;
        int nbAddressLines = 0;
        int numberConsumedLines = 0;
        String nameMxAns = "";
        String adrLine1 = "";
        String adrLine2 = "";
        String adrLine3 = "";
        List<String> mtNameAndAddress = new ArrayList<>();
        if (mxAgent != null) {
            nameMx = mxAgent.getFinInstnId().getNm();

            if (nameMx == null || nameMx.trim().isEmpty()) {
                nameMx = "NOTPROVIDED";
            }

            if (mxAgent.getFinInstnId().getPstlAdr() != null) {
                nbAddressLines = mxAgent.getFinInstnId().getPstlAdr().getAdrLine().size();
            }

            if (nbAddressLines == 3) {
                if (nameMx.length() > 35) {
                    nameMx = nameMx.substring(0, 34) + "+";
                }
            } else {
                if (nameMx.length() > 70) {
                    nameMx = nameMx.substring(0, 69) + "+";
                }
            }

            if (nameMx.length() < 36) {
                nameMxAns = nameMx.substring(0, Math.min(nameMx.length(), 35));
                mtNameAndAddress.add(nameMx);
            } else {
                nameMxAns = nameMx.substring(0, 35);
                adrLine1 = nameMx.substring(35);
                mtNameAndAddress.add(nameMxAns);
                mtNameAndAddress.add(adrLine1);
                numberConsumedLines = 2;
            }

            if (nbAddressLines > 0 && mxAgent.getFinInstnId().getPstlAdr() != null && !"NOTPROVIDED".equals(mxAgent.getFinInstnId().getPstlAdr().getAdrLine().get(0))) {
                for (int i = 0; i < mxAgent.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
                    mtNameAndAddress.add(mxAgent.getFinInstnId().getPstlAdr().getAdrLine().get(i));
                }
            }
        }

        String ans = "";
        for (int i = 0; i < mtNameAndAddress.size(); i++) {
            if (!ans.isEmpty())
                ans += "\n";
            ans += mtNameAndAddress.get(i);
        }
        return ans;
    }

    public static String MX_To_MTPartyNameAndStructuredAddress1(PartyIdentification135 party) {
        int i, NextIndex, NumberOfNameOccurrences;
        String Separ = "", Temp = "", MXNumber1 = "", MXNumber2 = "", MXNumber3 = "";
        List<String> MXTable2 = new ArrayList<>(), MXTable3 = new ArrayList<>(), MTNameAndAddressTable = new ArrayList<>();
        int NumberRemainingLines;
        boolean MXNumber2Present;
        SubfunctionFillMXTable2(party, MXTable2);

        MXTable3.add(party.getPstlAdr().getCtry());
        MXTable3.add(party.getPstlAdr().getTwnNm());
        MXTable3.add(party.getPstlAdr().getPstCd());
        MXTable3.add(party.getPstlAdr().getCtrySubDvsn());
        MXTable3.add(party.getPstlAdr().getTwnLctnNm());
        MXTable3.add(party.getPstlAdr().getDstrctNm());
        Separ = ",";

        MXNumber1 = party.getNm();

        if (MXNumber1.isEmpty()) {
            MXNumber1 = "NOTPROVIDED";
        }

        for (i = 0; i < MXTable2.size(); i++) {
            if (MXTable2.get(i) != null && !MXTable2.get(i).isEmpty()) {
                if (MXNumber2.isEmpty()) {
                    MXNumber2 = MXTable2.get(i);
                } else {
                    MXNumber2 += Separ + MXTable2.get(i);
                }
            }
        }

        if (MXTable3.get(0) != null) {
            MXNumber3 = MXTable3.get(0) + "/";
            if (MXTable3.get(1) != null) {
                MXNumber3 += MXTable3.get(1);
            }
        }

        for (i = 2; i < MXTable3.size(); i++) {
            if (MXTable3.get(i) != null && !MXTable3.get(i).isEmpty()) {
                MXNumber3 += MXTable3.get(i);
            }
        }

        if (!MXNumber2.isEmpty()) {
            MXNumber2Present = true;
        } else {
            MXNumber2Present = false;
        }

        if (MXNumber2Present) {
            if (MXNumber1.length() > 33) {
                MXNumber1 = MXNumber1.substring(0, 32) + "+";
            }
            MTNameAndAddressTable.add("1/" + MXNumber1);

            if (MXNumber2.length() > 33) {
                MXNumber2 = MXNumber2.substring(0, 32) + "+";
            }

            MTNameAndAddressTable.add("2/" + MXNumber2);
            NextIndex = 3;
        } else {
            if (MXNumber1.length() > 66) {
                MXNumber1 = MXNumber1.substring(0, 65) + "+";
            }

            if (MXNumber1.length() > 33) {
                MTNameAndAddressTable.add("1/" + MXNumber1.substring(0, 33));
                MTNameAndAddressTable.add("2/" + MXNumber1.substring(33));
                NextIndex = 3;
            } else {
                MTNameAndAddressTable.add("1/" + MXNumber1);
                NextIndex = 2;
            }
        }

        if (MXNumber3.length() > 33) {
            MXNumber3 = MXNumber3.substring(0, 32) + "+";
        }

        MTNameAndAddressTable.add("3/" + MXNumber3);

        String MTNameAndAddress = "";

        for (i = 0; i < MTNameAndAddressTable.size(); i++) {
            if (MTNameAndAddressTable.get(i).length() > 2) {
                if (!MTNameAndAddress.isEmpty()) {
                    MTNameAndAddress += MTNameAndAddressTable.get(i);
                } else {
                    MTNameAndAddress += "\n" + MTNameAndAddressTable.get(i);
                }
            }
        }
        return MTNameAndAddress;
    }

    public static void SubfunctionFillMXTable2(PartyIdentification135 party, List<String> MTTable2) {
        String MXAddressLines = "";
        if (party.getPstlAdr() != null && party.getPstlAdr().getAdrLine() != null && !party.getPstlAdr().getAdrLine().isEmpty()) {
            MXAddressLines = party.getPstlAdr().getAdrLine().get(0);

            if (party.getPstlAdr().getAdrLine().size() > 1) {
                if (MXAddressLines.length() < 70) {
                    MXAddressLines += " " + party.getPstlAdr().getAdrLine().get(1);
                } else {
                    MXAddressLines += party.getPstlAdr().getAdrLine().get(1);
                }
            }
            MTTable2.add(party.getPstlAdr().getStrtNm());
            MTTable2.add(party.getPstlAdr().getBldgNb());
            MTTable2.add(MXAddressLines);
            MTTable2.add(party.getPstlAdr().getStrtNm());
            MTTable2.add(party.getPstlAdr().getFlr());
            MTTable2.add(party.getPstlAdr().getPstBx());
            MTTable2.add(party.getPstlAdr().getRoom());
            MTTable2.add(party.getPstlAdr().getDept());
            MTTable2.add(party.getPstlAdr().getSubDept());
        }
    }

    public static StringBuilder MX_To_MTPartyNameAndStructuredAddress(PartyIdentification135 mxParty) {
        String separator = ",";
        String mxNumber2 = "";
        List<String> mxTable3 = new ArrayList<>();
        List<String> mxTable2 = new ArrayList<>(9);
        mxTable3.add(mxParty.getPstlAdr().getCtry());
        mxTable3.add(mxParty.getPstlAdr().getTwnNm());
        mxTable3.add(mxParty.getPstlAdr().getPstCd());
        mxTable3.add(mxParty.getPstlAdr().getCtrySubDvsn());
        mxTable3.add(mxParty.getPstlAdr().getTwnLctnNm());
        mxTable3.add(mxParty.getPstlAdr().getDstrctNm());
        StringBuilder mtNameAndAddress = new StringBuilder();
        String mxLEI = "";
        if (mxParty.getId() != null && mxParty.getId().getOrgId() != null && mxParty.getId().getOrgId().getLei() != null)
            mxLEI = mxParty.getId().getOrgId().getLei();
        String[] mtNameAndAddressTable = new String[4];
        String mxNumber1 = mxParty.getNm();
        boolean mxNumber2Present;

        // Remplir les tables MXTable2 avec les composants d'adresse
        fillMXTable2(mxParty, mxTable2);

        int numberRemainingLines;
        if (mxNumber1 == null || mxNumber1.isEmpty()) {
            mxNumber1 = "NOTPROVIDED";
        }
        if (mxLEI != null && !mxLEI.isEmpty()) {
            if (mxNumber1.length() > 33) {
                mxNumber1 = mxNumber1.substring(0, 32) + "+";
            }
            mtNameAndAddressTable[0] = "1/" + mxNumber1; // First line for name
            numberRemainingLines = 2; // One line for LEI is reserved
        } else {
            if (mxNumber1.length() > 66) {
                mtNameAndAddressTable[0] = "1/" + mxNumber1.substring(0, 33);
                mtNameAndAddressTable[1] = "1/" + mxNumber1.substring(33, Math.min(33 + 32, mxNumber1.length())) + "+"; // Truncate
                // and
                // add
                // '+'
                numberRemainingLines = 2;
            } else if (mxNumber1.length() > 33) {
                mtNameAndAddressTable[0] = "1/" + mxNumber1.substring(0, 33);
                mtNameAndAddressTable[1] = "1/" + mxNumber1.substring(33);
                numberRemainingLines = 2;
            } else {
                mtNameAndAddressTable[0] = "1/" + mxNumber1;
                numberRemainingLines = 3;
            }
        }
        if (mxParty.getPstlAdr() != null && mxParty.getPstlAdr().getCtry() == null) {
            for (int i = 0; i < (4 - numberRemainingLines); i++) {
                if (mtNameAndAddressTable[i] != null && !mtNameAndAddressTable[i].isEmpty()) {
                    appendToNextLine(mtNameAndAddress, mtNameAndAddressTable[i]);
                } else {
                    break; // Sortir de la boucle si une ligne vide est trouvée
                }
            }
        }
        for (int i = 0; i < mxTable2.size(); i++) {
            if (mxTable2.get(i) != null && !mxTable2.get(i).isEmpty()) {
                if (mxNumber2.isEmpty()) {
                    // Premier élément trouvé
                    mxNumber2 = mxTable2.get(i);
                } else {
                    // Concaténer avec le séparateur
                    mxNumber2 += separator + mxTable2.get(i);
                }
            }
        }
        // Remplir MXNumber3
        String mxNumber3 = fillMXNumber3(mxTable3, ",");
//     for (int j = 2; j <= 5; j++) {
//        if (!mxTable3.get(j).isEmpty()) {
//           mxNumber3 = mxNumber3 + separator + mxTable3.get(j);
//        }
//     }
        if (!mxNumber2.isEmpty()) {
            mxNumber2Present = true;
        } else {
            mxNumber2Present = false;
        }
        handleRemainingLines(mxNumber2, mxNumber2Present, mxNumber3, numberRemainingLines, mtNameAndAddressTable);
        //    updated by mortadha
        int NumberOfNameOccurences = 0;
        for (int i = 0; i < 4; i++) {
            if (mtNameAndAddressTable[i] != null && mtNameAndAddressTable[i].startsWith("1/")) {
                NumberOfNameOccurences++;
            }
        }
        int NumberRemainingLines = 4;
        for (int i = 0; i < 4; i++) {
            if (mtNameAndAddressTable[i] != null && !mtNameAndAddressTable[i].isEmpty()) {
                NumberRemainingLines--;
            } else
                break;
        }

        if (NumberRemainingLines == 2 && NumberOfNameOccurences == 1 && mxParty.getNm().length() > 33) {
            mtNameAndAddressTable[2] = mtNameAndAddressTable[1];
            if (mxNumber1.length() > 66) {
                mtNameAndAddressTable[0] = "1/" + mxNumber1.substring(0, 33);
                mtNameAndAddressTable[1] = "1/" + mxNumber1.substring(33, 66) + "+";
            } else if (mxNumber1.length() > 33) {
                mtNameAndAddressTable[0] = "1/" + mxNumber1.substring(0, 33);
                mtNameAndAddressTable[1] = "1/" + mxNumber1.substring(33);
            }
        }

        String ans = "";
        for (int i = 0; i < 4; i++) {
            if (mtNameAndAddressTable[i] != null && !mtNameAndAddressTable[i].isEmpty()) {
                if (ans.isEmpty())
                    ans += mtNameAndAddressTable[i];
                else
                    ans += "\n" + mtNameAndAddressTable[i];
            }
        }
        return new StringBuilder(ans);
    }

    public static String MX_To_MTDate(String mxDate) {
        if (mxDate != null) {
            return mxDate.replace("-", "");
        }
        return null;
    }

    private static String appendLinesToResult(String[] mtNameAndAddressTable, int numberRemainingLines) {
        StringBuilder result = new StringBuilder();
        int linesAdded = 0;

        for (int i = 0; i < MAX_LINES && linesAdded < numberRemainingLines; i++) {
            if (mtNameAndAddressTable[i] != null && !mtNameAndAddressTable[i].isEmpty()) {
                if (result.length() > 0) {
                    result.append("\n"); // Ajoute un retour à la ligne entre les lignes
                }
                result.append(mtNameAndAddressTable[i]);
                linesAdded++;
            }
        }

        return result.toString();
    }


    private static String concatenateMtNameAndAddressAsString(String[] mtLines) {
        StringBuilder result = new StringBuilder();
        for (String line : mtLines) {
            if (line != null && !line.trim().isEmpty()) {
                if (result.length() > 0) {
                    result.append("\n");
                }
                result.append(line.trim());
            }
        }
        return result.toString();
    }

    private static String trimLeft(String input, char c) {
        int i = 0;

        while (i < input.length() && input.charAt(i) == c) {
            i++;
        }
        return input.substring(i);
    }

    private static String trimRight(String input, char c) {
        int len = input.length();
        while (len > 0 && input.charAt(len - 1) == c) {
            len--;
        }
        return input.substring(0, len);
    }

    private static void fillMXTable2(PartyIdentification135 mxParty, List<String> mxTable2) {
        String mxAddressLines = "";

        if (mxParty.getPstlAdr().getAdrLine() != null && !mxParty.getPstlAdr().getAdrLine().isEmpty()) {
            mxAddressLines = mxParty.getPstlAdr().getAdrLine().get(0);
            // Vérifier la présence de la deuxième ligne d'adresse
            if (mxParty.getPstlAdr().getAdrLine().size() > 1) { // Vérifie si AddressLine[2] existe
                if (mxAddressLines.length() < 70) {
                    // Ajouter un espace pour séparer les occurrences
                    mxAddressLines += " " + mxParty.getPstlAdr().getAdrLine().get(1);
                } else {
                    mxAddressLines += mxParty.getPstlAdr().getAdrLine().get(1);
                }
            }
            // Remplir le tableau MXTable2 avec les valeurs
            mxTable2.add(0, mxParty.getPstlAdr().getStrtNm()); // Indice 0
            mxTable2.add(1, mxParty.getPstlAdr().getBldgNb()); // Indice 1
            mxTable2.add(2, mxAddressLines); // Indice 2
            mxTable2.add(3, mxParty.getPstlAdr().getBldgNm()); // Indice 3
            mxTable2.add(4, mxParty.getPstlAdr().getFlr()); // Indice 4
            mxTable2.add(5, mxParty.getPstlAdr().getPstBx()); // Indice 5
            mxTable2.add(6, mxParty.getPstlAdr().getRoom()); // Indice 6
            mxTable2.add(7, mxParty.getPstlAdr().getDept()); // Indice 7
            mxTable2.add(8, mxParty.getPstlAdr().getSubDept()); // Indice 8
        } else {
            // Structured postal address
            mxTable2.add(0, mxParty.getPstlAdr().getStrtNm()); // Indice 0
            mxTable2.add(1, mxParty.getPstlAdr().getBldgNb()); // Indice 1
            mxTable2.add(2, mxParty.getPstlAdr().getBldgNm()); // Indice 2
            mxTable2.add(3, mxParty.getPstlAdr().getFlr()); // Indice 3
            mxTable2.add(4, mxParty.getPstlAdr().getPstBx()); // Indice 4
            mxTable2.add(5, mxParty.getPstlAdr().getRoom()); // Indice 5
            mxTable2.add(6, mxParty.getPstlAdr().getDept()); // Indice 6
            mxTable2.add(7, mxParty.getPstlAdr().getSubDept()); // Indice 7
        }
    }

    private static void appendToNextLine(StringBuilder sb, String text) {
        if (text != null && !text.isEmpty()) {
            sb.append(text).append("\r\n");
        }
    }

    private static String fillMXNumber3(List<String> mxTable3, String separator) {
        StringBuilder mxNumber3 = new StringBuilder();
        mxNumber3.append(mxTable3.get(0)).append("/").append(mxTable3.get(1)); // Country/TownName
        for (int i = 2; i < mxTable3.size(); i++) {
            if (mxTable3.get(i) != null && !mxTable3.get(i).isEmpty()) {
                mxNumber3.append(separator).append(mxTable3.get(i));
            }
        }
        return mxNumber3.toString();
    }

    private static void handleRemainingLines(String mxNumber2, boolean mxNumber2Present, String mxNumber3,
                                             int numberRemainingLines, String[] mtNameAndAddressTable) {
        int NextIndex;
        if (numberRemainingLines == 3) {
            NextIndex = 4 - numberRemainingLines;
            if (mxNumber2Present) {
                handleCase11(mtNameAndAddressTable, mxNumber2, mxNumber3, NextIndex);
            } else {
                handleCase12(mtNameAndAddressTable, mxNumber3, NextIndex);
            }

        }

        if (numberRemainingLines == 2) {
            NextIndex = 4 - numberRemainingLines;
            if (mxNumber2Present) {
                handleCase21(mtNameAndAddressTable, mxNumber2, mxNumber3, NextIndex);
            } else {
                handleCase22(mtNameAndAddressTable, mxNumber3, NextIndex);
            }
        }

    }

    private static void handleCase21(String[] mtNameAndAddressTable, String mxNumber2, String mxNumber3,
                                     int nextIndex) {
        // Gérer MXNumber2
        if (mxNumber2.length() > 33) {
            mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(0, 32) + "+";
        } else {
            mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2;
        }
        nextIndex++;

        // Gérer MXNumber3
        if (mxNumber3.length() > 33) {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 32) + "+";
        } else {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3;
        }
        nextIndex++;

        // return nextIndex; // Retourner le nouvel index
    }

    private static void handleCase22(String[] mtNameAndAddressTable, String mxNumber3, int nextIndex) {
        // Vérifier la longueur de MXNumber3
        if (mxNumber3.length() > 66) {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33, 65) + "+";
        } else if (mxNumber3.length() > 33) {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33);
        } else {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3;
        }

        nextIndex++; // Incrémenter pour la prochaine ligne
        // return nextIndex; // Retourner le nouvel index
    }

    private static void handleCase12(String[] mtNameAndAddressTable, String mxNumber3, int nextIndex) {
        // Vérifier la longueur de MXNumber3
        if (mxNumber3.length() > 66) {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33, 65) + "+";
            nextIndex++;
        } else if (mxNumber3.length() > 33) {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33);
            nextIndex++;
        } else {
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3;
            nextIndex++;
        }

        // return nextIndex; // Retourner le nouvel index
    }

    private static void handleCase11(String[] mtNameAndAddressTable, String mxNumber2, String mxNumber3,
                                     int nextIndex) {
        // Vérifier la longueur de MXNumber3
        System.out.println("value of mxNumber3 is " + mxNumber3 + " length is " + mxNumber3.length());
        if (mxNumber3.length() > 66) {
            // MXNumber3 utilise 2 lignes, MXNumber2 utilise 1 ligne
            if (mxNumber2.length() > 33) {
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(0, 32) + "+";
            } else {
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2;
            }
            nextIndex++;

            // Remplir 2 lignes avec MXNumber3
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33, Math.min(66, mxNumber3.length())) + "+";
        } else if (mxNumber3.length() > 33) {
            // MXNumber3 utilise 2 lignes mais pas de troncature nécessaire
            if (mxNumber2.length() > 33) {
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(0, 32) + "+";
            } else {
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2;
            }
            nextIndex++;

            // Remplir 2 lignes avec MXNumber3
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(0, 33);
            nextIndex++;

            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3.substring(33);
        } else {
            // LENGTH(MXNumber3 <= 33) utilise 1 ligne, MXNumber2 peut utiliser 2 lignes si
            // nécessaire
            System.out.println("value of mxNumber2 is " + mxNumber2 + " length is " + mxNumber2.length());
            if (mxNumber2.length() > 66) {
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(0, 33);
                nextIndex++;
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(33, Math.min(65, mxNumber2.length()))
                        + "+";
                nextIndex++;
            } else if (mxNumber2.length() > 33) {
                System.out.println("we handle mxNumber 2 " + nextIndex);
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(0, 33);
                nextIndex++;
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2.substring(33);
                nextIndex++;
                System.out.println("we end handle mxNumber 2");
            } else {
                // MXNumber2 utilise 1 ligne
                mtNameAndAddressTable[nextIndex] = "2/" + mxNumber2;
                nextIndex++;
            }

            // Remplir avec MXNumber3
            System.out.println("we go to fille with mxNumber 3 " + nextIndex);
            mtNameAndAddressTable[nextIndex] = "3/" + mxNumber3;
        }
    }

    public static String MX_To_MT53A(List<InstructionForNextAgent1> MXInstructionForNextAgent) {
        String MTInstruction = "", MT53BIC = "", TempREC = "";
        TempREC = "/TempREC/";
        String GenericPattern = "/[A-Z0-9]{1,8}/";
        if (MXInstructionForNextAgent.size() > 1) {
            MTInstruction = MXInstructionForNextAgent.get(0).getInstrInf();
            for (int i = 2; i < MXInstructionForNextAgent.size(); i++) {
                if (MXInstructionForNextAgent.get(0).getInstrInf().length() < 35 && !MXInstructionForNextAgent.get(0).getInstrInf().startsWith("/GenericMax8c/")) {
                    MTInstruction += TempREC + MXInstructionForNextAgent.get(i).getInstrInf();
                } else {
                    MTInstruction += MXInstructionForNextAgent.get(i).getInstrInf();
                }
            }
        }
        if (!MTInstruction.contains("/FIN54/"))
            return "";

        MT53BIC = extractBetweenPattern(MTInstruction, "/FIN54/", GenericPattern);

        if (MT53BIC.length() < 1)
            return "";

        if (isBIC(MT53BIC)) {
            return MT53BIC;
        }
        return "";
    }

    private static boolean isBIC(String str) {
        return str != null && str.matches("^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$");
    }

    public static String MX_To_MTPartyNameAndUnstructuredAddress(PartyIdentification135 party) {
        String MXName = "";
        List<String> MXNameAndAddress = new ArrayList<>();
        int NumberConsumedLines = 0, AddressNumberOfLines = 0;
        MXName = party.getNm();
        if (MXName.isEmpty())
            MXName = "NOTPROVIDED";

        if (party.getPstlAdr() != null && !party.getPstlAdr().getAdrLine().isEmpty() && !party.getPstlAdr().getAdrLine().get(0).equals("NOTPROVIDED")) {
            AddressNumberOfLines = party.getPstlAdr().getAdrLine().size();
        }

        if (AddressNumberOfLines == 3) {
            if (MXName.length() > 35) {
                MXName = MXName.substring(0, 34) + "+";
            }
        } else {
            if (MXName.length() > 70) {
                MXName = MXName.substring(0, 69) + "+";
            }
        }

        if (MXName.length() < 36) {
            MXNameAndAddress.add(MXName);
        } else {
            MXNameAndAddress.add(MXName.substring(0, 35));
            MXNameAndAddress.add(MXName.substring(35));
        }

        if (party.getPstlAdr() != null && !party.getPstlAdr().getAdrLine().isEmpty() && !party.getPstlAdr().getAdrLine().get(0).equals("NOTPROVIDED")) {
            for (int i = 0; i < party.getPstlAdr().getAdrLine().size(); i++) {
                if (!party.getPstlAdr().getAdrLine().get(i).isEmpty()) {
                    MXNameAndAddress.add(party.getPstlAdr().getAdrLine().get(i));
                }
            }
        }

        String MTNameAndAddress = "";

        for (int i = 0; i < MXNameAndAddress.size(); i++) {
            if (MTNameAndAddress.isEmpty()) {
                MTNameAndAddress += MXNameAndAddress.get(i);
            } else {
                MTNameAndAddress += "\n" + MXNameAndAddress.get(i);
            }
        }

        return MTNameAndAddress;
    }

    public static CurrencyAmountObject MX_To_MTCurrencyAmount(ActiveOrHistoricCurrencyAndAmount currencyAndAmount) {
        if (currencyAndAmount == null || currencyAndAmount.getCurrency() == null
                || currencyAndAmount.getAmount() == null) {
            return null;
        }
        String currency = currencyAndAmount.getCurrency().toString();
        BigDecimal amountBigDecimal = currencyAndAmount.getAmount().stripTrailingZeros();
        String amountString = amountBigDecimal.toPlainString();
        amountString = amountString.replace('.', ',');
        if (!amountString.contains(",")) {
            amountString += ",";
        }

        String mtAmount;
        if (amountString.contains(",")) {
            String[] parts = amountString.split(",");
            String integerPart = parts[0];
            String fractionalPart = (parts.length > 1) ? parts[1] : "";

            if (integerPart.length() > 1 && integerPart.startsWith("0")) {
                integerPart = trimLeft(integerPart, '0');
            } else if (integerPart.isEmpty()) {
                integerPart = "0";
            }
            if (!fractionalPart.isEmpty()) {
                fractionalPart = trimRight(fractionalPart, '0');
            }
            if (fractionalPart.isEmpty() && !(amountBigDecimal.stripTrailingZeros().scale() > 0)) {
                mtAmount = integerPart + ",";
            } else if (fractionalPart.isEmpty()) {
                mtAmount = integerPart + ",";
            } else {
                mtAmount = integerPart + "," + fractionalPart;
            }
            if (mtAmount.equals("0,")) {
                if (amountBigDecimal.compareTo(BigDecimal.ZERO) == 0) {
                    mtAmount = "0,";
                }
            }
            if (mtAmount.startsWith(",")) {
                mtAmount = "0" + mtAmount;
            }

        } else {
            mtAmount = amountString + ",";
        }
        if (amountBigDecimal.compareTo(BigDecimal.ZERO) == 0 && !mtAmount.equals("0,")) {
            mtAmount = "0,";
        }
        return new CurrencyAmountObject(currency, mtAmount);
    }


    public static String MX_To_MTRegulatoryReporting2(List<RegulatoryReporting3> MXRegulatoryReporting, PartyIdentification135 Debtor, PartyIdentification135 Creditor) {
        StringBuilder BENEFFound = new StringBuilder("false");
        StringBuilder ORDERFound = new StringBuilder("false");
        ArrayList<DetailsTableHelper> helper = new ArrayList<>();
        String BENEFPattern = ".*?/BENEFRES/[A-Z]{2}.*";
        String ORDERPattern = ".*?/ORDERRES/[A-Z]{2}.*";
        String DefaultTypeValue = "/PURP/";
        String MT77 = "";
        StringBuilder BENEFOccurrence = new StringBuilder();
        StringBuilder ORDEROccurrence = new StringBuilder();
        SubfunctionDetailsTable(MXRegulatoryReporting, helper);
        SubfunctionSearchORDERRES_BENEFRES(helper, BENEFPattern, ORDERPattern, BENEFOccurrence, ORDEROccurrence, BENEFFound, ORDERFound);
        MT77 = SubfunctionTranslatePartyCountryOfResidence(Debtor, Creditor, BENEFFound, ORDERFound);
        if (BENEFFound.toString().equals("true") && (helper.get(Integer.parseInt(BENEFOccurrence.toString())).getType().isEmpty() && helper.get(Integer.parseInt(BENEFOccurrence.toString())).getCode().isEmpty())) {
            /* Append the MX occurrence Information with “BENEFRES/CC” to Field 77B as such. SubfunctionAppendToNextLine described below */
            MT77 = SubfunctionAppendToNextLine(MT77, Integer.valueOf(BENEFOccurrence.toString()), helper, MXRegulatoryReporting);
            SubfunctionCleanUp(Integer.parseInt(BENEFOccurrence.toString()), helper);
        }

        if (ORDERFound.toString().equals("true") && (helper.get(Integer.parseInt(ORDEROccurrence.toString())).getType().isEmpty() && helper.get(Integer.parseInt(ORDEROccurrence.toString())).getCode().isEmpty()) && !Integer.valueOf(ORDEROccurrence.toString()).equals(Integer.valueOf(BENEFOccurrence.toString()))) {
            /* Append the MX occurrence Information with “ORDERRES/CC” to Field 77B as such, if ORDEROccurrence is not the same as BENEFOccurrence */

            MT77 = SubfunctionAppendToNextLine(MT77, Integer.valueOf(ORDEROccurrence.toString()), helper, MXRegulatoryReporting);

            /* Delete the content of DetailsTable[ORDEROccurrence]to avoid duplication of treatment in SubfunctionConcatenateDetailsLine below */

            SubfunctionCleanUp(Integer.parseInt(ORDEROccurrence.toString()), helper);
        }

//        if (ORDERFound.toString().equals("true") && !helper.get(Integer.parseInt(ORDEROccurrence.toString())).getType().isEmpty() && !helper.get(Integer.parseInt(ORDEROccurrence.toString())).getCode().isEmpty() && BENEFOccurrence != ORDEROccurrence) {
//            MT77 = SubfunctionAppendToNextLine(MT77, Integer.valueOf(ORDEROccurrence.toString()), helper, MXRegulatoryReporting);
//            SubfunctionCleanUp(Integer.valueOf(ORDEROccurrence.toString()), helper);
//        }
        MT77 = SubfunctionConcatenateDetailsLine(DefaultTypeValue, helper, MT77);

        return MT77;
    }


    public static String SubfunctionConcatenateDetailsLine(String DefaultTypeValue, ArrayList<DetailsTableHelper> DetailsTable, String MT77) {
        String OneLine = "", LocalType = "", MT77Line = "", CodeInfo = "";
        int LastFilledLine = 0, RemainingChar = 0, NumberOfEmptyLines = 0;
        for (int i = 0; i < DetailsTable.size(); i++) {
            if (!DetailsTable.get(i).getCode().isEmpty() || !DetailsTable.get(i).getInformation().isEmpty()) {
                if (DetailsTable.get(i).isMXNewRROccurrenceIndicator()) {
                    OneLine = "//";
                }

                if (DetailsTable.get(i).getType() == null || DetailsTable.get(i).getType().isEmpty()) {
                    LocalType = DefaultTypeValue;
                } else {
                    LocalType = DetailsTable.get(i).getType();
                }

                /* Check if the DefaultTypeValue is an overhead ie. side effect of subsequent translations MT to MX to MT */

                if (((DetailsTable.get(i).getType() == null || DetailsTable.get(i).getType().isEmpty()) && (DetailsTable.get(i).getCode() == null || DetailsTable.get(i).getCode().isEmpty())) && DetailsTable.get(i).getInformation().matches("^/[A-Za-z0-9]{1,35}/.*")) {
                    LocalType = "";
                }

                if (DetailsTable.get(i).getCode() != null && !DetailsTable.get(i).getCode().isEmpty()) {
                    if (DetailsTable.get(i).getInformation() != null && !DetailsTable.get(i).getInformation().isEmpty())
                        CodeInfo = DetailsTable.get(i).getCode() + " " + DetailsTable.get(i).getInformation();
                    else
                        CodeInfo = DetailsTable.get(i).getCode();
                } else {
                    CodeInfo = DetailsTable.get(i).getInformation();
                }

                OneLine = OneLine + LocalType + CodeInfo;
                MT77Line = MT77Line + OneLine;
                OneLine = "";
            }
        }
        if (ReturnFirstLineEmpty(MT77Line, 3) == 0)
            return MT77;

        NumberOfEmptyLines = 3 - ReturnFirstLineEmpty(MT77, 3) + 1;
        LastFilledLine = ReturnFirstLineEmpty(MT77, 3) - 1;

        if (LastFilledLine == 0) {
            if (MT77Line.startsWith("//")) {
                MT77Line = MT77Line.substring(2);
            }

            if (MT77Line.length() > 105) {
                MT77Line = MT77Line.substring(0, 104) + "+";
            }

            while (!MT77Line.isEmpty()) {
                if (!MT77.isEmpty())
                    MT77 += "\n";
                MT77 += MT77Line.substring(0, Math.min(MT77Line.length(), 35));
                MT77Line = MT77Line.substring(Math.min(MT77Line.length(), 35));
            }
        } else {
            int j = 0;
            int nb = 0;

//            String[] MT77Temp = MT77Line.split("\n");

            String[] lines = MT77.split("\n");
            RemainingChar = 35 - lines[lines.length - 1].length();
            MT77 += MT77Line.substring(0, Math.min(RemainingChar, MT77Line.length()));
            MT77Line = MT77Line.substring(Math.min(RemainingChar, MT77Line.length()));
//            String split1 = MT77.substring(0, j);
//            split1 += MT77Line.substring(0, RemainingChar);
//            String split2 = MT77.substring(j);
//            MT77 = split1 + split2;

            if (MT77Line.length() > NumberOfEmptyLines * 35) {
                MT77Line = MT77Line.substring(0, NumberOfEmptyLines * 35 - 1) + "+";
            }

            while (!MT77Line.isEmpty()) {
                if (!MT77.isEmpty())
                    MT77 += "\n";
                MT77 += MT77Line.substring(0, Math.min(MT77Line.length(), 35));
                MT77Line = MT77Line.substring(Math.min(MT77Line.length(), 35));
            }
        }
        return MT77;
    }


    public static void SubfunctionCleanUp(int PartyOccurrence, ArrayList<DetailsTableHelper> DetailsTable) {

        DetailsTable.get(PartyOccurrence).setType("");
        DetailsTable.get(PartyOccurrence).setCode("");
        DetailsTable.get(PartyOccurrence).setInformation("");
    }

    public static String SubfunctionAppendToNextLine(String MT77, Integer PartyOccurrence, ArrayList<DetailsTableHelper> DetailsTable, List<RegulatoryReporting3> MXRegulatoryReporting) {
        int MXRROccurence, MXDetailsOccurrence, MXInformationNumberOccurrence, NumberOfEmptyLines;
        MXRROccurence = DetailsTable.get(PartyOccurrence).getMXRROccurrenceNumber();
        MXDetailsOccurrence = DetailsTable.get(PartyOccurrence).getMXDetailOccurrenceNumber();
        MXInformationNumberOccurrence = MXRegulatoryReporting.get(MXRROccurence).getDtls().get(MXDetailsOccurrence).getInf().size();
        int ind = ReturnFirstLineEmpty(MT77, 3);
        if (ind == 0) {
            return MT77;
        }
        NumberOfEmptyLines = 3 - ind + 1;


        for (int k = 0; k < MXInformationNumberOccurrence; k++) {
            if (NumberOfEmptyLines > 0) {
                if (!MT77.isEmpty())
                    MT77 += "\n";
                MT77 = MT77 + MXRegulatoryReporting.get(MXRROccurence).getDtls().get(MXDetailsOccurrence).getInf().get(k);
                NumberOfEmptyLines = NumberOfEmptyLines - 1;
            }
        }
        return MT77;
    }

    public static String SubfunctionTranslatePartyCountryOfResidence(PartyIdentification135 Debtor, PartyIdentification135 Creditor, StringBuilder BENEFFound, StringBuilder ORDERFound) {
        boolean TranslateDebtorCR = false, TranslateCreditorCR = false;
        String Line;
        String MT77 = "";
        if (Debtor != null && !Debtor.getCtryOfRes().isEmpty()) {
            TranslateDebtorCR = true;
        }
        if (Creditor != null && !Creditor.getCtryOfRes().isEmpty()) {
            TranslateCreditorCR = true;
        }

        if (BENEFFound.toString().equals("true")) {
            TranslateCreditorCR = false;
        }
        if (ORDERFound.toString().equals("true")) {
            TranslateDebtorCR = false;
        }

        if (TranslateCreditorCR) {
            Line = "/BENEFRES/" + Creditor.getCtryOfRes();
            if (!MT77.isEmpty())
                MT77 += "\n";
            MT77 += (Line);
        }
        if (TranslateDebtorCR) {
            Line = "/ORDERRES/" + Debtor.getCtryOfRes();
            if (!MT77.isEmpty())
                MT77 += "\n";
            MT77 += (Line);
        }
        return MT77;
    }

    public static void SubfunctionSearchORDERRES_BENEFRES(List<DetailsTableHelper> DetailsTable, String BENEFPattern, String ORDERPattern, StringBuilder BENEFOccurence, StringBuilder ORDEROccurrence, StringBuilder BENEFFound, StringBuilder ORDERFound) {
        for (int k = 0; k < DetailsTable.size(); k++) {
            if (DetailsTable.get(k).getInformation().matches(BENEFPattern)) {
                BENEFFound.setLength(0);
                BENEFFound.append("true");
                BENEFOccurence.append(String.valueOf(k));
                break;
            }
        }

        for (int k = 0; k < DetailsTable.size(); k++) {
            if (DetailsTable.get(k).getInformation().matches(ORDERPattern)) {
                ORDERFound.setLength(0);
                ORDERFound.append("true");
                ORDEROccurrence.append(String.valueOf(k));
                break;
            }
        }
    }

    public static void SubfunctionDetailsTable(List<RegulatoryReporting3> MXRegulatoryReporting, List<DetailsTableHelper> DetailsTable) {
        int n, i, j, k;
        String RegulatoryReportingInformation = "", InfoLine = "";
        n = 0; /* Index in DetailsTable */
        for (i = 0; i < MXRegulatoryReporting.size(); i++) {
            for (j = 0; j < MXRegulatoryReporting.get(i).getDtls().size(); j++) {
                if (!MXRegulatoryReporting.get(i).getDtls().get(j).getCd().isEmpty() || !MXRegulatoryReporting.get(i).getDtls().get(j).getInf().isEmpty()) {
                    DetailsTableHelper helper = new DetailsTableHelper();
                    helper.setMXRROccurrenceNumber(i);
                    helper.setMXDetailOccurrenceNumber(j);

                    /* Identify when a new occurrence of Regulatory Reporting starts */
                    if (j == 0) {
                        helper.setMXNewRROccurrenceIndicator(true);
                    } else {
                        helper.setMXNewRROccurrenceIndicator(false);
                    }


                    if (!MXRegulatoryReporting.get(i).getDtls().get(j).getTp().isEmpty()) {
                        helper.setType("/" + MXRegulatoryReporting.get(i).getDtls().get(j).getTp() + "/");
                    } else {
                        helper.setType("");
                    }

                    if (!MXRegulatoryReporting.get(i).getDtls().get(j).getCd().isEmpty()) {
                        helper.setCode(MXRegulatoryReporting.get(i).getDtls().get(j).getCd());
                    } else {
                        helper.setCode("");
                    }

                    RegulatoryReportingInformation = "";
                    if (!MXRegulatoryReporting.get(i).getDtls().get(j).getInf().isEmpty()) {
                        for (k = 0; k < MXRegulatoryReporting.get(i).getDtls().get(j).getInf().size(); k++) {
                            InfoLine = MXRegulatoryReporting.get(i).getDtls().get(j).getInf().get(k);
                            if (InfoLine.length() < 35) {
                                InfoLine += " ";
                            }
                            RegulatoryReportingInformation += InfoLine;
                        }
                        RegulatoryReportingInformation = trimRight(RegulatoryReportingInformation, ' ');
                        helper.setInformation(RegulatoryReportingInformation);
                    } else {
                        helper.setInformation("");
                    }
                    DetailsTable.add(helper);
                }
            }
        }
    }

    public static String SplitInLines(String value, int NumberOfCharacters, String ContinuationPattern) {
        String ans = "";
        int len = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == '\n' && !value.startsWith(ContinuationPattern, i + 1)) {
                return ans;
            } else if (value.charAt(i) == '\n' && value.startsWith(ContinuationPattern, i + 1)) {
                len = 0;
                ans += "\n";
                if (!ContinuationPattern.isEmpty())
                    ans += ContinuationPattern;
                i += 2;
            } else {
                ans += value.charAt(i);
                len++;
                if (value.charAt(i) == '\n') {
                    len = 0;
                }
                if (len == NumberOfCharacters) {
                    len = 0;
                    ans += "\n";
                    if (!ContinuationPattern.isEmpty())
                        ans += ContinuationPattern;
                }
            }
        }
        return ans;
    }

    public static int ReturnFirstLineEmpty(String value, int n) {
        int nb = 1;
        for (int i = 0; i < value.length() - 1; i++) {
            if (value.charAt(i) == '\n')
                nb++;
        }
        if (n <= nb)
            return 0;
        return nb;
    }

    private static String SubfunctionIDTruncation(String mxId, boolean isInstructionId) {
        if (mxId.isEmpty())
            return "NOTPROVIDED";
        String MTId = "";
        if (mxId.length() > 16)
            MTId = mxId.substring(0, 15) + "+";
        else
            MTId = mxId;

        if (!MTId.matches("(/.*)|(.*/)|(.*//.*)")) {
            return MTId;
        } else
            return "NOTPROVIDED";
    }

    private static String SubfunbctionReasonCodeTranslation(String mxReasonCode) {
        String MTFixedCode = "/XT99/";
        List<ReasonCode> reasonCodes = Helper.REASONCODEList;
        boolean MTEquivalent = false;
        String mtReasonCode = "";
        for (int i = 0; i < reasonCodes.size(); i++) {
            if (reasonCodes.get(i).getMTCode() != null && reasonCodes.get(i).getIsMTErrorCodePresent() != null && reasonCodes.get(i).getISOCode() != null && reasonCodes.get(i).getISOCode().equals(mxReasonCode)) {
                if (reasonCodes.get(i).getIsMTErrorCodePresent().equals("VRAI")) {
                    mtReasonCode = reasonCodes.get(i).getMTCode();
                    mtReasonCode = "/" + mtReasonCode + "/";
                } else {
                    mtReasonCode = MTFixedCode + mxReasonCode + "/";
                }
                MTEquivalent = true;
                break;
            }
        }

        if (!MTEquivalent) {
            mtReasonCode = MTFixedCode + mxReasonCode + "/";
        }

        return mtReasonCode;
    }

    public static String MX_To_MT72RETN(PaymentReturnReason6 payment1, PaymentTransaction112 payment2, String mtType) {
        String MXReasonCode = "", MXAdditionalInformation = "", NarrativeLeft = "", MTReasonCode = "";
        boolean IsInstructionID, IsNARRSpecificScenario;
        int NumberOfEmptyLines;
        MXReasonCode = payment1.getRsn().getCd();
        List<String> MTLine = new ArrayList<>();
        for (int i = 0; i < 6; i++)
            MTLine.add("");

        /* Extract MX information */
        if (payment1.getAddtlInf() != null && !payment1.getAddtlInf().isEmpty()) {
            if (!payment1.getAddtlInf().get(0).isEmpty())
                MXAdditionalInformation = payment1.getAddtlInf().get(0);
            if (payment1.getAddtlInf().size() > 1 && payment1.getAddtlInf().get(1) != null && !payment1.getAddtlInf().get(1).isEmpty()) {
                if (MXAdditionalInformation.length() > 104) {
                    MXAdditionalInformation += payment1.getAddtlInf().get(1);
                } else {
                    MXAdditionalInformation += " " + payment1.getAddtlInf().get(1);
                }
            }
        }
        /* Buile MTLine 1 */
        MTLine.set(0, "/RETN/99");
        /* Build MTLine 3 */
        IsInstructionID = true;
        String MTId = SubfunctionIDTruncation(payment2.getOrgnlInstrId(), IsInstructionID);
        MTLine.set(2, "/MREF/" + MTId);
        /* Build MTLine 4 - optional */
        if (payment2.getOrgnlEndToEndId() != null && !payment2.getOrgnlEndToEndId().isEmpty() && !payment2.getOrgnlEndToEndId().equals("NOTPROVIDED")) {
            IsInstructionID = false;
            MTId = SubfunctionIDTruncation(payment2.getOrgnlEndToEndId(), IsInstructionID);
            MTLine.set(3, "/TREF/" + MTId);
        }

        /* Build MTLine 5 /CHGS/ only if Output message is MT202/MT205 */

        if (mtType.equals("MT2")) {
            MTLine.set(4, SubfunbctionChargeCalculation(payment2));
        }

        /* Build MTLine 2 and MTLine 6 */

        IsNARRSpecificScenario = false;
        if (MXReasonCode.equals("NARR") && MXAdditionalInformation.length() > 0) {
            List<String> temp = new ArrayList<>();
            temp.add("false");
            temp.add("");
            temp.add(MXAdditionalInformation);
            SubfunctionNARRSpecificScenario(temp);
            MXAdditionalInformation = temp.get(2);
            MTReasonCode = temp.get(1);
            MTLine.set(1, MTReasonCode);
            if (temp.get(0).equals("true"))
                IsNARRSpecificScenario = true;
        }

        if (!IsNARRSpecificScenario) {
            MTReasonCode = SubfunbctionReasonCodeTranslation(MXReasonCode);
            MTLine.set(1, MTReasonCode);
        }

        NarrativeLeft = "";
        if (MXAdditionalInformation.length() > 35 - MTLine.get(1).length()) {
            MTLine.set(1, MTLine.get(1) + MXAdditionalInformation.substring(0, 35 - MTLine.get(1).length()));
            NarrativeLeft = MXAdditionalInformation.substring(35 - MTLine.get(1).length());
        } else {
            MTLine.set(1, MTLine.get(1) + MXAdditionalInformation);
        }

        if (!NarrativeLeft.isEmpty()) {
            MTLine.set(5, "/TEXT/" + NarrativeLeft);
        }

        String Mt72 = "";
        for (int i = 0; i < 6; i++) {
            if (!MTLine.get(i).isEmpty()) {
                if (Mt72.isEmpty()) {
                    Mt72 += MTLine.get(i);
                } else {
                    Mt72 += "\n" + MTLine.get(i);
                }
            }
        }

        if (!MTLine.get(5).isEmpty()) {
            NumberOfEmptyLines = 6 - ReturnFirstLineEmpty(Mt72, 6);
            Mt72 = AppendComplexMT72(NumberOfEmptyLines, MTLine.get(5), Mt72);
        }
        return Mt72;
    }

    public static void SubfunctionNARRSpecificScenario(List<String> output) {
        String ReasonCode = output.get(2).substring(0, 4);
        ReasonCode = ExtractPattern(ReasonCode, "[0-9A-Z]{2}[0-9]{2}");
        if (ReasonCode.isEmpty()) {
            output.set(0, "false");
            return;
        }

        List<ReasonCode> reasonCodes = Helper.REASONCODEList;
        boolean exist = false;
        for (ReasonCode reasonCode : reasonCodes) {
            if (reasonCode.getMTCode() != null && reasonCode.getIsMTErrorCodePresent() != null && reasonCode.getMTCode().equals(ReasonCode)) {
                exist = true;
                break;
            }
        }
        String ReasonCodeTemp = ExtractPattern(ReasonCode, "X[0-9A-Z]{2}[0-9]{2}");
        ;
        String MTReasonCode = "";
        if (exist || !ReasonCodeTemp.isEmpty()) {
            output.set(0, "true");
            MTReasonCode = "/" + ReasonCode + "/";
            String MxAdditionalInformation = output.get(2);
            if (MxAdditionalInformation.startsWith("/", 4)) {
                MxAdditionalInformation = MxAdditionalInformation.substring(5);
            } else {
                MxAdditionalInformation = MxAdditionalInformation.substring(4);
            }
            output.set(1, MTReasonCode);
            output.set(2, MxAdditionalInformation);
        } else {
            output.set(0, "true");
        }

    }

    public static String ExtractPattern(String source, String pattern) {
        source = source.replaceAll("\n", "");
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(source);
        if (m.find()) {
            return m.group(0);
        }
        return "";
    }

    public static String SubfunbctionChargeCalculation(PaymentTransaction112 payment2) {
        BigDecimal mxTotalAmount = BigDecimal.valueOf(0);
        String ans = "";
        if (payment2.getChrgsInf() != null && !payment2.getChrgsInf().isEmpty()) {
            for (int i = 0; i < payment2.getChrgsInf().size(); i++) {
                if (payment2.getChrgsInf().get(i).getAmt().getCcy() != payment2.getChrgsInf().get(0).getAmt().getCcy())
                    return "";
                mxTotalAmount.add(payment2.getChrgsInf().get(i).getAmt().getAmt());
            }

            if (!mxTotalAmount.equals(BigDecimal.valueOf(0))) {
                ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
                amount.setAmount(mxTotalAmount);
                amount.setCurrency(payment2.getChrgsInf().get(0).getAmt().getCcy());
                CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
                if (obj.getFormattedAmount().length() > 15) {
                    return "";
                }
                return "/CHGS/" + obj.getCurrency() + obj.getFormattedAmount();
            }
        }
        return "";
    }


    public static String MX_To_MTFATFNameAndAddress2(PartyIdentification135 mxParty, CashAccount38 mxPartyAccount) {
        String account = null;
        String nameMx = (mxParty.getNm() != null && !mxParty.getNm().trim().isEmpty()) ? mxParty.getNm() : "NOTPROVIDED";
        int nbAddressLines = 0;
        if (mxParty.getPstlAdr().getAdrLine() != null)
            nbAddressLines = mxParty.getPstlAdr().getAdrLine().size();

        String mxLEI = null;
        String mxCountryCode = null;
        boolean exist = false;
        String mtLEI = null;
        String Nm = "";
        String adrLine1 = "";
        String adrLine2 = "";
        String adrLine3 = "";
        boolean flagMissingInformation = false;
        String mtBirthDate = null;
        String mtBirthPlace = null;
        String mtCode8 = "";
        String mtPartyIdentifier = "";
        StringBuilder MTCode6 = new StringBuilder();
        StringBuilder MTCode7 = new StringBuilder();

        // Handle LEI and country code
        if (mxParty.getId() != null && mxParty.getId().getOrgId() != null &&
                mxParty.getId().getOrgId().getLei() != null && !mxParty.getId().getOrgId().getLei().trim().isEmpty()) {

            mxLEI = mxParty.getId().getOrgId().getLei();
            for (String line : mxParty.getPstlAdr().getAdrLine()) {
                if (line.startsWith("3/")) {
                    mxCountryCode = line.substring(2, 4);
                    exist = true;
                    break;
                }
            }
            if (!exist) {
                mxCountryCode = "CH";
            }

            mtLEI = "6/" + mxCountryCode + "/LEIC/" + mxLEI;
        }

        // Address line construction
        List<String> MTNameAndAddressTable = new ArrayList<>();
        List<String> adrLines = mxParty.getPstlAdr().getAdrLine();
        if (nbAddressLines == 3) {
            Nm = (nameMx.length() > 33 ? "1/" + nameMx.substring(0, 33) + "+" : "1/" + nameMx);
            adrLine1 = (adrLines.get(0));
            adrLine2 = (adrLines.get(1));
            adrLine3 = (adrLines.get(2));
            MTNameAndAddressTable.add(Nm);
            MTNameAndAddressTable.add(adrLine1);
            MTNameAndAddressTable.add(adrLine2);
            MTNameAndAddressTable.add(adrLine3);
            if (mxLEI == null) {
                flagMissingInformation = true;
            }
        } else if (nbAddressLines == 2) {
            if (mxLEI != null) {
                Nm = (nameMx.length() > 33 ? "1/" + nameMx.substring(0, 33) + "+" : "1/" + nameMx);
                adrLine1 = (adrLines.get(0));
                adrLine2 = (adrLines.get(1));
                adrLine3 = (mxLEI);
                MTNameAndAddressTable.add(Nm);
                MTNameAndAddressTable.add(adrLine1);
                MTNameAndAddressTable.add(adrLine2);
                MTNameAndAddressTable.add(adrLine3);
            } else {
                if (nameMx.length() > 66) {
                    Nm = ("1/" + nameMx.substring(0, 33));
                    adrLine1 = ("1/" + nameMx.substring(33, 65) + "+");
                    MTNameAndAddressTable.add(Nm);
                    MTNameAndAddressTable.add(adrLine1);
                } else if (nameMx.length() > 33) {
                    Nm = ("1/" + nameMx.substring(0, 33));
                    adrLine1 = ("1/" + nameMx.substring(33));
                    MTNameAndAddressTable.add(Nm);
                    MTNameAndAddressTable.add(adrLine1);
                } else {
                    Nm = ("1/" + nameMx);
                    MTNameAndAddressTable.add(Nm);
                }
                for (int h = 0; h < adrLines.size(); h++) {
                    MTNameAndAddressTable.add(adrLines.get(h));
                }
            }
        } else {
            if (nameMx.length() > 66) {
                Nm = ("1/" + nameMx.substring(0, 33));
                adrLine1 = ("1/" + nameMx.substring(33, 65) + "+");
                MTNameAndAddressTable.add(Nm);
                MTNameAndAddressTable.add(adrLine1);
            } else if (nameMx.length() > 33) {
                Nm = ("1/" + nameMx.substring(0, 33));
                adrLine1 = ("1/" + nameMx.substring(33));
                MTNameAndAddressTable.add(Nm);
                MTNameAndAddressTable.add(adrLine1);
            } else {
                Nm = ("1/" + nameMx);
                MTNameAndAddressTable.add(Nm);
            }
            MTNameAndAddressTable.add(adrLines.get(0));

            if (mxLEI != null) {
                MTNameAndAddressTable.add(mxLEI);
            }
        }

        // Handle birth information
        if (MTNameAndAddressTable.size() < 3 && mxParty.getId() != null && mxParty.getId().getPrvtId() != null &&
                mxParty.getId().getPrvtId().getDtAndPlcOfBirth() != null) {
            StringBuilder birthDate = new StringBuilder();
            StringBuilder birthPlace = new StringBuilder();
            String[] ans = MX_To_MTBirthInformation(mxParty);
            mtBirthDate = ans[0];
            mtBirthPlace = ans[1];
            MTNameAndAddressTable.add(mtBirthDate);
            MTNameAndAddressTable.add(mtBirthPlace);
        }

        // FATF Identification
        if (mxPartyAccount == null) {
            String ans[] = MX_To_MTFATFIdentification(mxParty);
            mtPartyIdentifier = ans[0];
            mtCode8 = ans[1];

            if (mtCode8 != null && !mtCode8.trim().isEmpty()) {
                if (mtCode8.length() > 35) {
                    mtCode8 = mtCode8.substring(0, 34) + "+";
                }
            }
        }

        /* Extract information for 6/CUST or 7/NIDN if not present in MTPartyIdentifier */
        if (MTNameAndAddressTable.size() < 4 && mxParty.getId().getPrvtId() != null && mxParty.getId().getPrvtId().getOthr() != null && !mxParty.getId().getPrvtId().getOthr().isEmpty()) {
            String ans[] = MX_To_MTFATFID_CUST_NIDN(mxParty, mxPartyAccount, mtPartyIdentifier);
            MTCode6 = new StringBuilder(ans[0]);
            MTCode7 = new StringBuilder(ans[1]);
            if (!MTCode6.isEmpty()) {
                MTNameAndAddressTable.add(ans[0]);
            }

            if (MTNameAndAddressTable.size() < 4 && !MTCode7.isEmpty()) {
                MTNameAndAddressTable.add(ans[1]);
            }
        }

        if (mtCode8 != null && MTNameAndAddressTable.size() < 4 && mtCode8.length() > 0) {
            MTNameAndAddressTable.add(mtCode8.toString());
        }

        String ans = "";
        for (int i = 0; i < MTNameAndAddressTable.size(); i++) {
            if (!ans.isEmpty())
                ans += "\n";
            ans += MTNameAndAddressTable.get(i);
        }
        return ans;
    }

    public static String[] MX_To_MTFATFIdentification(PartyIdentification135 mxPartyIdentification) {
        String mtPartyIdentifier = "";
        String mtCode8 = "";
        boolean successfulFATF = false;
        String mxCode = "";
        String mxIssuer = null;
        String mtIssuer = null;
        String mtFaTfId = null;
        String mtIdentifier = "";
        String mtIdentifier2 = "";
        String mtCountryCode = "";
        String mtSchemaCode = "";
        String mtSchemaCode2 = "";
        int issuerLength = 0;
        boolean structuredAddressIndicator = false;
        List<String> adr = mxPartyIdentification.getPstlAdr().getAdrLine();
//     boolean isCountryCode = isCountryCode(mxIssuer.substring(0, 2));
        List<GenericOrganisationIdentification1> othrList = (List<GenericOrganisationIdentification1>) mxPartyIdentification
                .getId().getOrgId().getOthr();
        List<GenericPersonIdentification1> othrList2 = (List<GenericPersonIdentification1>) mxPartyIdentification
                .getId().getPrvtId().getOthr();
        // String othr=mxPartyIdentification.getId().getOrgId().getOthr().toString();
        List<String> countrieCodes = Helper.getCOUNTRYCODEList().stream().map(COUNTRYCODE::getCodeValue).toList();
//     if (othrList != null && !othrList.isEmpty()) {
        // case1
        /* search first for Codes GS1G, DUNS or TXID */
        List<String> orgIdSchemeName1ChoiceCode = Helper.getExternalOrganisationidcodelist().stream().map(ExternalOrganisationIdentification1Code::getCodeValue).toList();

        for (int i = 0; othrList != null && i < othrList.size(); i++) {
            mxCode = othrList.get(i).getSchmeNm().getCd();
            mxIssuer = othrList.get(i).getIssr();
            mtIdentifier = othrList.get(i).getId();

            if (!mxIssuer.isEmpty() && countrieCodes.contains(mxCode) && mxIssuer.length() == 2) {
                mtCountryCode = mxIssuer;
                mxIssuer = "";
            } else if (countrieCodes.contains(mxCode) && mxIssuer.substring(2, 3) == "/" && mxIssuer.length() > 3) {
                mtCountryCode = mxIssuer.substring(0, 2);
                mxIssuer = mxIssuer.substring(3);
            }
            if (mxCode.contains("GS1G") || mxCode.contains("DUNS")) {
                mtSchemaCode = "CUST";
                if (!mxIssuer.isEmpty()) {
                    mtIssuer = mxCode + " " + mxIssuer;
                } else {
                    mtIssuer = mxCode;
                }

                if (!mtCountryCode.isEmpty()) {
                    successfulFATF = true;
                    break;
                }
            } else if (mxCode.contains("TXID")) {
                mtSchemaCode = mxCode;
                mtIssuer = "";
                if (!mtCountryCode.isEmpty() && !mtPartyIdentifier.equals("NOTPROVIDED")) {
                    successfulFATF = true;
                    break;
                }
            }
        }
        // case 2
        if (!successfulFATF) {

            for (int i = 0; othrList != null && i < othrList.size(); i++) {
                mxCode = othrList.get(i).getSchmeNm().getCd();
                mxIssuer = othrList.get(i).getIssr();
                mtIdentifier = othrList.get(i).getId();
                if (!mxIssuer.isEmpty() && countrieCodes.contains(mxIssuer) && mxIssuer.length() == 2) {
                    mtCountryCode = mxIssuer;
                    mxIssuer = "";
                } else if (countrieCodes.contains(mxIssuer.substring(0, 2)) && mxIssuer.substring(2, 3).equals("/") && mxIssuer.length() > 3) {
                    mtCountryCode = mxIssuer.substring(0, 2);
                    mxIssuer = mxIssuer.substring(3);
                }
                // objet ISO LIST: ExternalOrganisationIdentification1Code
                if (orgIdSchemeName1ChoiceCode.contains(mxCode) && !mxCode.contains("CUST")
                        && !mxCode.contains("EMPL") && !mxCode.contains("TXID")) {
                    mtSchemaCode = "CUST";
                    if (mxIssuer.length() > 0) {
                        mtIssuer = mxCode + " " + mxIssuer;
                    } else {
                        mtIssuer = mxCode;
                    }
                    if (!mtCountryCode.isEmpty()) {
                        successfulFATF = true;
                        break;
                    }
                } else if (mxCode.contains("CUST") || mxCode.contains("EMPL")) {
                    mtSchemaCode = mxCode;
                    if (mxIssuer.isEmpty()) {
                        mtIssuer = "NOTPROVIDED";
                    } else {
                        mtIssuer = mxIssuer;
                    }
                    if (!mtCountryCode.isEmpty()) {
                        successfulFATF = true;
                        break;
                    }
                } else if (mxCode.contains("TXID")) {
                    mtSchemaCode = mxCode;
                    mtIssuer = "";
                    if (!mtCountryCode.isEmpty() && !Objects.equals(mtIdentifier, "NOTPROVIDED")) {
                        successfulFATF = true;
                        break;
                    }
                }
//                mxCode2 = othrList.get(othrList.size()).getSchmeNm().getCd();
//                mtIdentifier2 = othrList.get(othrList.size()).getId();
            }
            if (!successfulFATF) {
                if (mxCode.contains("TXID") && mtIdentifier.contains("NOTPROVIDED")) {
                    // Pas de traduction
                    System.out.println("No translation needed.");
                } else if (orgIdSchemeName1ChoiceCode.contains(mxCode)) {
                    if (mxPartyIdentification.getPstlAdr() != null && mxPartyIdentification.getPstlAdr().getCtry() != null && !mxPartyIdentification.getPstlAdr().getCtry().isEmpty()) {
                        mtCountryCode = mxPartyIdentification.getPstlAdr().getCtry();
                        successfulFATF = true;
                    }
                    if (mxPartyIdentification.getPstlAdr() != null && mxPartyIdentification.getPstlAdr().getAdrLine() != null && !mxPartyIdentification.getPstlAdr().getAdrLine().isEmpty()) {
                        structuredAddressIndicator = MX_To_MTAddressLineType(mxPartyIdentification);
                        if (structuredAddressIndicator) {
                            for (int j = 0; j < adr.size(); j++) {
                                if (mxPartyIdentification.getPstlAdr().getAdrLine().get(j).substring(0, 2)
                                        .startsWith("3/")) {
                                    mtCountryCode = mxPartyIdentification.getPstlAdr().getAdrLine().get(j)
                                            .substring(2, 4);
                                    successfulFATF = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }

//     }
//     if (othrList2 != null && !othrList2.isEmpty()) {

        List<String> personIdSchemeNameCd = Helper.getEXTERNALPERSONIDCODELIST().stream().map(ExternalPersonIdentification1Code::getCodeValue).toList();
        for (int i = 0; othrList2 != null && i < othrList2.size(); i++) {
            mtSchemaCode = othrList2.get(i).getSchmeNm().getCd();
            mtIssuer = othrList2.get(i).getIssr();
            mtIdentifier = othrList2.get(i).getId();
//personIdSchemeNameCd.contains(mtSchemaCode)
            if (personIdSchemeNameCd.contains(mtSchemaCode)) {
//                mtIssuer.length() == 2 && countrieCodes.contains(mtIssuer)
                if (mtIssuer.length() == 2 && countrieCodes.contains(mtIssuer)) {
                    mtCountryCode = mtIssuer;
                    mtIssuer = "";
                    successfulFATF = true;
                    break;
                } else if (mtIssuer.length() > 3 && mtIssuer.substring(2, 3).equals("/") && countrieCodes.contains(mtIssuer.substring(0, 2))) {
                    mtCountryCode = mtIssuer.substring(0, 2);
                    mtIssuer = mtIssuer.substring(3);
                    successfulFATF = true;
                    break;
                }
            }
//            mtSchemaCode2 = othrList2.get(othrList2.size()).getSchmeNm().getCd();
        }
        if (!successfulFATF && personIdSchemeNameCd.contains(mtSchemaCode)) {
            if (mxPartyIdentification.getPstlAdr() != null && mxPartyIdentification.getPstlAdr().getCtry() != null && !mxPartyIdentification.getPstlAdr().getCtry().isEmpty()) {
                mtCountryCode = mxPartyIdentification.getPstlAdr().getCtry();
                successfulFATF = true;
            } else if (mxPartyIdentification.getPstlAdr() != null && mxPartyIdentification.getPstlAdr().getAdrLine() != null && !mxPartyIdentification.getPstlAdr().getAdrLine().isEmpty()) {
                structuredAddressIndicator = MX_To_MTAddressLineType(mxPartyIdentification);
                if (structuredAddressIndicator) {
                    for (int k = 0; k < adr.size(); k++) {
                        if (adr.get(k).substring(0, 2) == "3/") {
                            mtCountryCode = adr.get(k).substring(2, 4);
                            successfulFATF = true;
                            break;
                        }
                    }
                }
            } else if (mxPartyIdentification.getCtryOfRes() != null && !mxPartyIdentification.getCtryOfRes().isEmpty()) {
                mtCountryCode = mxPartyIdentification.getCtryOfRes();
                successfulFATF = true;
            }
        }
        if (!personIdSchemeNameCd.contains(mtSchemaCode)) {
            successfulFATF = false;
        }

        if (mtSchemaCode.contains("ARNU") || mtSchemaCode.contains("CCPT") || mtSchemaCode.contains("NIDN")
                || mtSchemaCode.contains("SOSE") || mtSchemaCode.contains("TXID")) {
            mtIssuer = "";
        }
        if (personIdSchemeNameCd.contains(mtSchemaCode)
                && (!mtSchemaCode.contains("ARNU") && !mtSchemaCode.contains("CCPT")
                && !mtSchemaCode.contains("CUST") && !mtSchemaCode.contains("DRLC")
                && !mtSchemaCode.contains("EMPL") && !mtSchemaCode.contains("NIDN")
                && !mtSchemaCode.contains("SOSE") && !mtSchemaCode.contains("TXID"))) {
            if (!mtIssuer.isEmpty()) {
                mtIssuer = mtSchemaCode + " " + mtIssuer;
            } else {
                mtIssuer = mtSchemaCode;
            }
            mtSchemaCode = "CUST";
        }
        if (mtSchemaCode.contains("CUST") || mtSchemaCode.contains("DRLC") || mtSchemaCode.contains("EMPL")) {
            if (mtIssuer.isEmpty()) {
                mtIssuer = "NOTPROVIDED";
            }
        }
//     }
        if (!successfulFATF) {
            mtPartyIdentifier = "/NOTPROVIDED";
        } else {
            if (mtIssuer.isEmpty()) {
                mtFaTfId = mtSchemaCode + "/" + mtCountryCode + "/" + mtIdentifier;
            } else if (mtIssuer.equals("NOTPROVIDED")) {
                mtIssuer = "";
                mtFaTfId = mtSchemaCode + "/" + mtCountryCode + "/" + mtIssuer + "/" + mtIdentifier;
            } else {
                mtFaTfId = mtSchemaCode + "/" + mtCountryCode + "/" + mtIssuer + "/" + mtIdentifier;
            }

            if (mtSchemaCode.contains("EMPL") || mtSchemaCode.contains("CUST") || mtSchemaCode.contains("DRLC")) {
                if (mtFaTfId.length() > 68) {
                    issuerLength = 59 - mtIdentifier.length();
                    mtIssuer = mtIssuer.substring(0, issuerLength - 1) + "+";
                    mtFaTfId = mtSchemaCode + "/" + mtCountryCode + "/" + mtIssuer + "/" + mtIdentifier;
                }
            }
            if (mtFaTfId.length() > 35) {
                mtPartyIdentifier = mtFaTfId.substring(0, 35);
                mtCode8 = "/8" + mtFaTfId.substring(35);
            } else {
                mtPartyIdentifier = mtFaTfId;
            }
        }
        return new String[]{mtPartyIdentifier, mtCode8};
    }

    public static boolean MX_To_MTAddressLineType(PartyIdentification135 mxParty) {
        boolean structedIndicator = false;
        int j = 0;
        String mxCountryCode = mxParty.getPstlAdr().getCtry();
        boolean isCountryCode = true;
//                isCountryCode(mxCountryCode);
        List<String> adr = mxParty.getPstlAdr().getAdrLine();
        if (!adr.isEmpty()) {
            structedIndicator = true;
            for (int i = 0; i < adr.size() && structedIndicator; i++) {
                if (!mxParty.getPstlAdr().getAdrLine().get(i).startsWith("2/")
                        && !mxParty.getPstlAdr().getAdrLine().get(i).startsWith("3/")) {
                    return false;
                }
            }
            for (int i = 0; i < adr.size() && structedIndicator; i++) {
                if (mxParty.getPstlAdr().getAdrLine().get(i).startsWith("3/")) {
                    j = i + 1;
                    while (j < adr.size()) {
                        if (!mxParty.getPstlAdr().getAdrLine().get(j).startsWith("3/")) {
                            return false;
                        }
                        j++;
                    }

                }
            }
            List<String> countries = Helper.getCOUNTRYCODEList().stream().map(COUNTRYCODE::getCodeValue).toList();
            for (int i = 0; i < adr.size(); i++) {
                if (adr.get(i).startsWith("3/")) {
                    if (!countries.contains(adr.get(i).substring(2, 4))) {
                        return false;
                    } else if (!mxParty.getPstlAdr().getAdrLine().get(i).substring(2)
                            .matches("^[A-Z]{2}/.*$"))
                        return false;
                }
            }
            int nb2 = 0, nb3 = 0;
            for (int i = 0; i < adr.size(); i++) {
                if (adr.get(i).startsWith("/2"))
                    nb2++;
                if (adr.get(i).startsWith("/3"))
                    nb3++;
            }
            if (nb2 > 2 || nb3 > 2)
                return false;
            return true;
        }
        return false;
    }


    public static String AppendComplexMT72(int NumberOfEmptyLines, String MTInstruction, String MT72) {
        int MTInstuctionLength = 0;
        String MTTemp72 = "";
        MTInstuctionLength = MTInstruction.length();
        if (MTInstuctionLength < 36) {
            MT72 += MTInstruction;
        } else if (MTInstuctionLength < 69) {
            if (NumberOfEmptyLines > 1) {
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (!MT72.isEmpty())
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else {
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTInstruction.substring(0, 34) + "+";
            }
        } else if (MTInstuctionLength < 102) {
            if (NumberOfEmptyLines > 2) {
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else {
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTInstruction.substring(0, 34) + "+";
            }
        } else if (MTInstuctionLength < 135) {
            if (NumberOfEmptyLines > 3) {
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else if (NumberOfEmptyLines > 1) {
                int NumberOfChar = NumberOfEmptyLines * 35 - (NumberOfEmptyLines - 1) * 2;
                MTInstruction = MTInstruction.substring(0, NumberOfChar - 1) + "+";
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else {
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTInstruction.substring(0, 34) + "+";
            }
        } else if (MTInstuctionLength < 168) {
            if (NumberOfEmptyLines > 4) {
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else if (NumberOfEmptyLines > 1) {
                int NumberOfChar = NumberOfEmptyLines * 35 - (NumberOfEmptyLines - 1) * 2;
                MTInstruction = MTInstruction.substring(0, NumberOfChar) + "+";
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else {
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTInstruction.substring(0, 34) + "+";
            }
        } else if (MTInstuctionLength < 201) {
            if (NumberOfEmptyLines > 5) {
                MTTemp72 = SplitInLines(MTInstruction, 35, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else if (NumberOfEmptyLines > 1) {
                int NumberOfChar = NumberOfEmptyLines * 35 - (NumberOfEmptyLines - 1) * 2;
                MTInstruction = MTInstruction.substring(0, 34) + "+";
                MTTemp72 = SplitInLines(MTInstruction, NumberOfChar - 1, "//");
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTTemp72;
            } else {
//                if (MT72 != "")
//                    MT72 += "\n";
                MT72 += MTInstruction.substring(0, 34) + "+";
            }
        } else {
            int NumberOfChar = NumberOfEmptyLines * 35 - (NumberOfEmptyLines - 1) * 2;
            MTInstruction = MTInstruction.substring(0, 34) + "+";
            MTTemp72 = SplitInLines(MTInstruction, NumberOfChar - 1, "//");
//            if (MT72 != "")
//                MT72 += "\n";
            MT72 += MTTemp72;
        }
        return MT72;
    }

    public static String MX_To_MT72Or79REJT(StatusReasonInformation12 mxStatusInfo, PaymentTransaction110 transactionInfo,
                                            String fieldType) {
//     updated by mortadha saidani
        List<String> MTLine = new ArrayList<>(6);
        StringBuilder MT72_79 = new StringBuilder();

        // Initialize lines
        for (int i = 0; i < 6; i++) {
            MTLine.add(""); // Initialize lines
        }

        int lineLength = fieldType.equals("72") ? 35 : 50;

        // Extract MX information
        String MXReasonCode = extractReasonCode(mxStatusInfo);
        String MXAdditionalInformation = extractAdditionalInformation(mxStatusInfo);

        // Build MTLine 1
        MTLine.set(0, "/REJT/99");

        // Build MTLine 2 (Reason Code)
        String MTFixedCode = "/XT99/"; // Initialize with fixed code if needed
        String mtReasonCode = "";
        if (mxStatusInfo.getRsn() != null) {
            mtReasonCode = SubfunbctionReasonCodeTranslation(MXReasonCode);
            MTLine.set(1, mtReasonCode);
        } else {
            MTLine.set(1, MTFixedCode + MXReasonCode + "/");
        }

        // Build MTLine 3 (Additional Information)

//     handleAdditionalInformation(MXAdditionalInformation, MTLine, lineLength);

        // Build MTLine 4 (End to End ID)
        String endToEndId = transactionInfo.getOrgnlEndToEndId();
        String MTId = "";
        if (endToEndId != null && !endToEndId.equals("NOTPROVIDED")) {
            MTId = SubfunctionIDTruncation(endToEndId, false);
            MTLine.set(3, "/TREF/" + MTId);
        } else {
            MTLine.set(3, "");
        }

        String xtt = "";

        if (fieldType.equals("72")) {
            xtt = transactionInfo.getOrgnlInstrId();
        } else {
            xtt = transactionInfo.getOrgnlGrpInf().getOrgnlMsgId();
        }
        MTId = SubfunctionIDTruncation(xtt, true);
        MTLine.set(2, "/MREF/" + MTId);
        String NarrativeLeft = "";
        if (MXAdditionalInformation.length() > lineLength - MTLine.get(1).length()) {
            MTLine.set(1, MTLine.get(1) + MXAdditionalInformation.substring(0, lineLength - MTLine.get(1).length()));
            NarrativeLeft = MXAdditionalInformation.substring(lineLength - MTLine.get(1).length());
        } else {
            MTLine.set(1, MTLine.get(1) + MXAdditionalInformation);
        }

        if (!NarrativeLeft.isEmpty()) {
            MTLine.set(5, "/TEXT/" + NarrativeLeft);
        }

        // Append to MT72_79
        for (String line : MTLine) {
            if (!line.isEmpty()) {
                MT72_79.append(line).append("\n");
            }
        }

        int maxNumberOfLines = 0;
        if (fieldType.equals("72")) {
            maxNumberOfLines = 6;
        } else {
            maxNumberOfLines = 35;
        }

        int numberOfEmptyLines = maxNumberOfLines - ReturnFirstLineEmpty(String.valueOf(MT72_79), maxNumberOfLines) - 1;
        MT72_79 = new StringBuilder(AppendComplexMT72(numberOfEmptyLines, String.valueOf(MTLine.get(5)), String.valueOf(MT72_79)));
        // Handle UETR if applicable
        String UETRCodeWord = "/UETR/";
        if (fieldType.equals("79") && transactionInfo.getOrgnlUETR() != null) {
            if (MT72_79.toString().split("\n").length < 5) {
                String uetr = "/TEXT/" + UETRCodeWord + transactionInfo.getOrgnlUETR();
                MT72_79.append(uetr).append("\n");
            } else {
                MT72_79.append("//" + UETRCodeWord + transactionInfo.getOrgnlUETR());
            }
        }

        return MT72_79.toString().trim(); // Return the final message
    }

    private static String extractReasonCode(StatusReasonInformation12 mxStatusInfo) {
        if (mxStatusInfo.getRsn() != null) {
            if (mxStatusInfo.getRsn().getCd() != null) {
                return mxStatusInfo.getRsn().getCd();
            } else if (mxStatusInfo.getRsn().getPrtry() != null) {
                return mxStatusInfo.getRsn().getPrtry();
            }
        }
        return null;
    }

    private static String extractAdditionalInformation(StatusReasonInformation12 mxStatusInfo) {
//     update by mortadha
        String addInfo = "";
        if (mxStatusInfo.getAddtlInf() != null && !mxStatusInfo.getAddtlInf().isEmpty()) {
            addInfo = mxStatusInfo.getAddtlInf().get(0);
            if (mxStatusInfo.getAddtlInf().size() > 1) {
                if (mxStatusInfo.getAddtlInf().get(0).length() > 104) {
                    addInfo += mxStatusInfo.getAddtlInf().get(1);
                } else {
                    addInfo += " " + mxStatusInfo.getAddtlInf().get(1);
                }
            }
        }

        return addInfo;

//     return mxStatusInfo.getAddtlInf() != null && !mxStatusInfo.getAddtlInf().isEmpty()
//           ? mxStatusInfo.getAddtlInf().get(0)
//           : "";
    }

    public static String MX_To_MTRate(String mxRate) {
        String rate = mxRate;
        if (mxRate.startsWith("+") || mxRate.startsWith("-")) {
            rate = mxRate.substring(1);
        }

        rate = rate.replaceAll("\\.", ",");

        if (rate.contains(",")) {
            rate = trimLeft(rate, '0');
            rate = trimRight(rate, '0');
            if (rate.startsWith(","))
                rate = "0" + rate;
        } else {
            rate = trimLeft(rate, '0');
            rate = rate + ",";
        }
        return rate;
    }

    public static String MX_To_MTPartyNameAndAddressLEI2(PartyIdentification135 party) {
        List<String> MTNameAndAddressTable = new ArrayList<>();
        int AddressLineNumberOfOccurrences = 0, index, i, Number3Occurrences;
        String MXName = "", MXLEI = "", MXCountryCode = "", MTLEI = "";
        Number3Occurrences = 0;
        if (party.getNm().isEmpty()) {
            MXName = "NOTPROVIDED";
        } else {
            MXName = party.getNm();
        }

        if (party.getPstlAdr() != null && party.getPstlAdr().getAdrLine() != null && !party.getPstlAdr().getAdrLine().isEmpty()) {
            AddressLineNumberOfOccurrences = party.getPstlAdr().getAdrLine().size();
        }

        for (i = 0; i < AddressLineNumberOfOccurrences; i++) {
            if (party.getPstlAdr().getAdrLine().get(i).startsWith("3/")) {
                Number3Occurrences++;
            }
        }

        List<String> countryCodes = Helper.getCOUNTRYCODEList().stream().map(COUNTRYCODE::getCodeValue).toList();
        if (party.getId() != null && party.getId().getOrgId() != null && party.getId().getOrgId().getLei() != null && party.getId().getOrgId().getLei().length() > 0) {
            if (Number3Occurrences < 2) {
                MXLEI = party.getId().getOrgId().getLei();

                for (index = 0; i < AddressLineNumberOfOccurrences; index++) {
                    if (party.getPstlAdr().getAdrLine().get(i).startsWith("3/")) {
                        if (countryCodes.contains(party.getPstlAdr().getAdrLine().get(i).substring(2, 4))) {
                            MXCountryCode = party.getPstlAdr().getAdrLine().get(i).substring(2, 4);
                            break;
                        }
                    }
                }

                if (MXCountryCode.isEmpty()) {
                    MXCountryCode = "CH";
                }

                MTLEI = "3/" + MXCountryCode + "/LEIC/" + MXLEI;
            }
        }

        if (AddressLineNumberOfOccurrences == 3) {
            if (MXName.length() > 33) {
                MTNameAndAddressTable.add("1/" + MXName.substring(0, 32) + "+");
            } else {
                MTNameAndAddressTable.add("1/" + MXName);
            }

            for (i = 0; i < AddressLineNumberOfOccurrences; i++) {
                MTNameAndAddressTable.add(party.getPstlAdr().getAdrLine().get(i));
            }
        } else if (AddressLineNumberOfOccurrences == 2) {
            if (!MXLEI.isEmpty()) {
                if (MXName.length() > 33) {
                    MTNameAndAddressTable.add("1/" + MXName.substring(0, 32) + "+");
                } else {
                    MTNameAndAddressTable.add("1/" + MXName);
                }

                for (i = 0; i < AddressLineNumberOfOccurrences; i++) {
                    MTNameAndAddressTable.add(party.getPstlAdr().getAdrLine().get(i));
                }
                MTNameAndAddressTable.add(MTLEI);
            } else {
                if (MXName.length() > 66) {
                    MTNameAndAddressTable.add("1/" + MXName.substring(0, 33));
                    MTNameAndAddressTable.add("1/" + MXName.substring(33, 66) + "+");
                } else if (MXName.length() > 33) {
                    MTNameAndAddressTable.add("1/" + MXName.substring(0, 33));
                    MTNameAndAddressTable.add("1/" + MXName.substring(33));
                } else {
                    MTNameAndAddressTable.add("1/" + MXName);
                }
            }

            for (i = 0; i < AddressLineNumberOfOccurrences; i++) {
                MTNameAndAddressTable.add(party.getPstlAdr().getAdrLine().get(i));
            }
        } else if (AddressLineNumberOfOccurrences == 1) {
            if (MXName.length() > 66) {
                MTNameAndAddressTable.add("1/" + MXName.substring(0, 33));
                MTNameAndAddressTable.add("1/" + MXName.substring(33, 66) + "+");
            } else if (MXName.length() > 33) {
                MTNameAndAddressTable.add("1/" + MXName.substring(0, 33));
                MTNameAndAddressTable.add("1/" + MXName.substring(33));
            } else {
                MTNameAndAddressTable.add("1/" + MXName);
            }

            for (i = 0; i < AddressLineNumberOfOccurrences; i++) {
                MTNameAndAddressTable.add(party.getPstlAdr().getAdrLine().get(i));
            }

            if (!MXLEI.isEmpty()) {
                MTNameAndAddressTable.add(MTLEI);
            }
        }

        String MTNameAndAddress = "";
        for (i = 0; i < MTNameAndAddressTable.size(); i++) {
            if (MTNameAndAddress.isEmpty()) {
                MTNameAndAddress += MTNameAndAddressTable.get(i);
            } else {
                MTNameAndAddress += "\n" + MTNameAndAddressTable.get(i);
            }
        }

        return MTNameAndAddress;
    }

    public static String MX_To_MTPartyNameAndAddressLEI1(PartyIdentification135 party) {
        String MXCountryCode = "", MTLEI = "", MXLEI = "";
        if (party.getId() != null && party.getId().getOrgId() != null && party.getId().getOrgId().getLei() != null && !party.getId().getOrgId().getLei().isEmpty()) {
            MXLEI = party.getId().getOrgId().getLei();
            if (party.getPstlAdr() != null && party.getPstlAdr().getCtry() != null) {
                MXCountryCode = party.getPstlAdr().getCtry();
            } else {
                MXCountryCode = "CH";
            }

            MTLEI = "3/" + MXCountryCode + "/LEIC/" + MXLEI;
        }

        String MTNameAndAddress = "";
        if (!MXLEI.isEmpty()) {
            MTNameAndAddress = MX_To_MTPartyNameAndStructuredAddress1(party);
        } else {
            MTNameAndAddress = MX_To_MTPartyNameAndStructuredAddress(party).toString();
        }

        if (ReturnFirstLineEmpty(MTNameAndAddress, 4) == 0 && !MXLEI.isEmpty()) {
            return MTNameAndAddress;
        }
        if (MXLEI.length() > 0)
            return MTNameAndAddress + "\n" + MXLEI;

        return MTNameAndAddress;
    }

    public static String MX_To_MTRemittanceInformation(String MXEndToEndId, PartyIdentification135 MXUltimateCreditor, PartyIdentification135 MXUltimateDebtor, String MXRemittanceId, RemittanceInformation16 MXRemittanceInfo, Purpose2Choice MXPurpose, List<String> related, List<String> related2) {
        String MTUltimateCreditor, MTUltimateDebtor, MTROC = "", MTPurpose = "", MXCountry, MXTownName, MXName, MXUnstructuredRemittance, MXStructuredRemittanceInformation, MXRelId, MT70FullString = "";
        boolean UDIndicator = false, UCIndicator = false, PURPIndicator = false, ROCIndicator = false, RELID1Indicator = false, ROCUnstructuredIndicator = false;
        boolean Flag_MissingInformation = false;
        MT70FullString = "";
        int RemainingLine = 0;
        List<String> MTRemittanceInfo = new ArrayList<>();
//        PART 1

        /* Fill in information from Ultimate Parties * /

         */
        if (MXUltimateCreditor != null) {
            MTUltimateCreditor = MX_To_MTUltimateParty(MXUltimateCreditor);
            if (MTUltimateCreditor != "") {
                UCIndicator = true;
                MTUltimateCreditor = "/ULTB/" + MTUltimateCreditor;
                if (MTUltimateCreditor.length() > 140) {
                    MT70FullString = MTUltimateCreditor.substring(0, 139) + "+";

                } else {
                    MT70FullString = MTUltimateCreditor;
                }
            }/* IF Length(MTULtimateCreditor) > 0  */
        }/* MXUltimateCreditor IsPresent  */

        if (MXUltimateDebtor != null) {
            MTUltimateDebtor = MX_To_MTUltimateParty(MXUltimateDebtor);
            if (MTUltimateDebtor.length() > 0) {
                UDIndicator = true;

                /* Next Concatenation starting with “///ULTD/”,  */
                if (UCIndicator) {
                    RemainingLine = 140 - MT70FullString.length() - 8;
                    if (RemainingLine > 0) {
                        if (MTUltimateDebtor.length() > RemainingLine) {
                            MT70FullString = MT70FullString + "///ULTD/" + MTUltimateDebtor.substring(0, RemainingLine - 1) + "+";
                        } else {
                            MT70FullString = MT70FullString + "///ULTD/" + MTUltimateDebtor;
                        }
                    } else {
                        /*no partial data can be copied */
                        Flag_MissingInformation = true;
                    }
                } else {
                    /* Next Concatenation starting with “/ULTD/”,  */
                    int RemaingLine = 140 - MT70FullString.length() - 6;
                    if (RemaingLine > 0) {
                        if (MTUltimateDebtor.length() > RemaingLine) {
                            MT70FullString = " / ULTD /" + MTUltimateDebtor.substring(0, RemaingLine - 1) + "+";
                        } else
                            MT70FullString = " / ULTD /" + MTUltimateDebtor;
                    } else {
                        /* RemainingLine  = 0 */
                        /*no partial data can be copied */
                        Flag_MissingInformation = true;
                    }
                }
            }
            /* LENGTH(MTUltimateDebtor) > 0  */
        }/* MXUltimateDebtor IsPresent   */

        /* Add  Payment Purpose if there is still room left */

        if (MXPurpose != null) {
            if (MXPurpose.getPrtry() != null && !MXPurpose.getPrtry().isEmpty() && MXPurpose.getPrtry().matches(":26T:[A-Z0-9]{3}")) {
//                 Do not enter the DO section below. No Purpose to translate in RemittanceInformation. This is done elsewhere */
            } else {
                PURPIndicator = true;
//                MTPurpose = MXPurpose;

                if (UCIndicator || UDIndicator) {
                    /* Concatenation must start with “///PURP/” */
                    int RemaingLine = 140 - MT70FullString.length() - 8;
                    if (RemaingLine > 0) {
                        if (MTPurpose.length() > RemaingLine) {
                            MT70FullString += "///PURP/" + MTPurpose.substring(0, RemaingLine - 1) + "+";
                        }
                    }
                } else {
                    RemainingLine = 140 - MT70FullString.length() - 6;
                    if (RemainingLine > 0) {
                        if (MTPurpose.length() > RemainingLine) {
                            MT70FullString = "/PURP/" + MTPurpose.substring(0, RemainingLine - 1) + "+";
                        } else {
                            MT70FullString = "/PURP/" + MTPurpose;
                        }
                    }
                }
            }
        }

        if (MXRemittanceInfo != null && MXRemittanceInfo.getUstrd() != null && !MXRemittanceInfo.getUstrd().isEmpty() && MXRemittanceInfo.getUstrd().startsWith("/ROC/") && MXRemittanceInfo.getUstrd().length() > 5) {
            ROCUnstructuredIndicator = true;
        } else {
            ROCUnstructuredIndicator = false;
        }

        if (MXEndToEndId != null && !MXEndToEndId.equals("NOTPROVIDED") && !ROCUnstructuredIndicator) {
            MTROC = MXEndToEndId;
            ROCIndicator = true;

            if (UCIndicator || UDIndicator || PURPIndicator) {
                RemainingLine = 140 - MT70FullString.length() - 7;

                if (RemainingLine > 0) {
                    if (MTROC.length() > RemainingLine) {
                        MT70FullString = MT70FullString + "///ROC/" + MTROC.substring(0, RemainingLine - 1) + "+";
                    } else {
                        MT70FullString = MT70FullString + "///ROC/" + MTROC;
                    }
                }
            } else {
                RemainingLine = 140 - MT70FullString.length() - 5;
                if (RemainingLine > 0) {
                    if (MTROC.length() > RemainingLine) {
                        MT70FullString = "/ROC/" + MTROC.substring(0, RemainingLine - 1) + "+";
                    } else {
                        MT70FullString = "/ROC/" + MTROC;
                    }
                }
            }
        }


        if (MT70FullString.length() > 105) {
            MTRemittanceInfo.add(MT70FullString.substring(0, 35));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(70, 105));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(105));
        } else if (MT70FullString.length() > 70) {
            MTRemittanceInfo.add(MT70FullString.substring(0, 35));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(70));
        } else if (MT70FullString.length() > 35) {
            MTRemittanceInfo.add(MT70FullString.substring(0, 35));
            MTRemittanceInfo.add("\n" + MT70FullString.substring(35));
        } else {
            MTRemittanceInfo.add(MT70FullString);
        }
        if (MXRemittanceId != null) {
            RELID1Indicator = true;

            if (UCIndicator || UDIndicator) {
                RemainingLine = 140 - MT70FullString.length() - 9;
                if (RemainingLine > 0) {
                    if (MXRemittanceId.length() > RemainingLine) {
                        MT70FullString += "/// RELID /" + MXRemittanceId.substring(0, RemainingLine - 1) + "+";
                    } else {
                        MT70FullString += "/// RELID /" + MXRemittanceId;
                    }
                }
            } else {
                RemainingLine = 140 - MT70FullString.length() - 7;
                if (RemainingLine > 0) {
                    if (MXRemittanceId.length() > RemainingLine) {
                        MT70FullString += "/RELID /" + MXRemittanceId.substring(0, RemainingLine - 1) + "+";
                    } else {
                        MT70FullString += "/RELID /" + MXRemittanceId;
                    }
                }
            }

            if (MT70FullString.length() > 105) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(70, 105));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(105));
            } else if (MT70FullString.length() > 70) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(70));
            } else if (MT70FullString.length() > 35) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35));
            } else {
                MTRemittanceInfo.add(MT70FullString);
            }
        }

        if (MXRemittanceInfo != null && MXRemittanceInfo.getUstrd() != null) {
            if (!MT70FullString.isEmpty()) {
                RemainingLine = 140 - MT70FullString.length() - 7;
                if (RemainingLine > 0) {
                    if (MXRemittanceInfo.getUstrd().length() > RemainingLine) {
                        MT70FullString = MT70FullString + "///URI/" + MXRemittanceInfo.getUstrd().substring(0, RemainingLine - 1) + "+";
                    } else {
                        MT70FullString = MT70FullString + "///URI" + MXRemittanceInfo.getUstrd();
                    }
                }
            } else {
                RemainingLine = 140 - MT70FullString.length();
                if (MXRemittanceInfo.getUstrd().length() > RemainingLine) {
                    MT70FullString += MXRemittanceInfo.getUstrd().substring(0, RemainingLine - 1) + "+";
                } else {
                    MT70FullString = MXRemittanceInfo.getUstrd();
                }
            }

            if (MT70FullString.length() > 105) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(70, 105));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(105));
            } else if (MT70FullString.length() > 70) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35, 70));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(70));
            } else if (MT70FullString.length() > 35) {
                MTRemittanceInfo.add(MT70FullString.substring(0, 35));
                MTRemittanceInfo.add("\n" + MT70FullString.substring(35));
            } else {
                MTRemittanceInfo.add(MT70FullString);
            }
        }

        if (MXRemittanceInfo != null && MXRemittanceInfo.getStrd() != null) {
            if (MT70FullString.isEmpty()) {
                RemainingLine = 140 - MT70FullString.length() - 8;
                if (RemainingLine > 0) {
                    MT70FullString += "///SRI/+";
                }
            } else {
                MT70FullString = "/SRI/+";
            }
        }
        String ans = "";
        for (int i = 0; i < MTRemittanceInfo.size(); i++) {
            ans += MTRemittanceInfo.get(i);
        }
        return ans;
    }


    private String subfunctionIDTruncation(String mrefId, String isInstructionID) {
        // Implement your truncation logic here
        return mrefId.length() <= 15 ? mrefId : mrefId.substring(0, 15); // Example logic
    }

    private void handleAdditionalInformation(String additionalInfo, List<String> MTLine, int lineLength) {
        if (additionalInfo.length() > lineLength - MTLine.get(1).length()) {
            MTLine.set(1, MTLine.get(1) + additionalInfo.substring(0, lineLength - MTLine.get(1).length()));
            String narrativeLeft = additionalInfo.substring(lineLength - MTLine.get(1).length());
            if (!narrativeLeft.isEmpty()) {
                MTLine.set(5, "/TEXT/" + narrativeLeft);
            }
        } else {
            MTLine.set(1, MTLine.get(1) + additionalInfo);
        }
    }

    public CurrencyAmountObject currencyAmountObject(ActiveOrHistoricCurrencyAndAmount currencyAndAmount) {

        if (currencyAndAmount == null || currencyAndAmount.getCurrency() == null
                || currencyAndAmount.getAmount() == null) {

            return null;

        }

        String currency = currencyAndAmount.getCurrency();
        BigDecimal amount = currencyAndAmount.getAmount();

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setDecimalSeparator(',');
        symbols.setGroupingSeparator('\0');

        DecimalFormat formatter = new DecimalFormat("0.00", symbols);
        String formattedAmount = formatter.format(amount);

        return new CurrencyAmountObject(currency, formattedAmount);

    }

    public static String MX_To_MT72FullField2(BranchAndFinancialInstitutionIdentification6 MXIntermediaryAgent2, BranchAndFinancialInstitutionIdentification6 MXIntermediaryAgent3, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent1, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent2, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent3, List<InstructionForCreditorAgent2> instruction, List<InstructionForNextAgent1> InstructionForNextAgent, CategoryPurpose1Choice category, String sttelement, BranchAndFinancialInstitutionIdentification6 MXDebtorAgent, String BICFIFROM, String BICFITO, RemittanceInformation16 remittance, PaymentTypeInformation28 payment, Purpose2Choice purpose, boolean exist) {
        String MT72 = "";
        if (MXIntermediaryAgent2 != null || MXIntermediaryAgent3 != null) {
            if (MXIntermediaryAgent2 != null)
                MT72 = SubfunctionIntermediaryAgents(MXIntermediaryAgent2, "");
            if (MXIntermediaryAgent3 != null)
                MT72 = SubfunctionIntermediaryAgents(MXIntermediaryAgent3, MT72);
        }

        if (payment != null && payment.getSvcLvl() != null) {
            MT72 = SubfunctionServiceLevel(payment.getSvcLvl(), MT72);
        }

        if (payment != null && payment.getLclInstrm() != null) {
            MT72 = SubfunctionLocalInstrument(payment.getLclInstrm(), MT72);
        }

        if (payment != null && payment.getCtgyPurp() != null) {
            MT72 = SubfunctionCategoryPurpose(payment.getCtgyPurp(), MT72);
        }

        if (instruction != null && !instruction.isEmpty()) {
            MT72 = SubfunctionInstructionForCreditorAgent(instruction, MT72);
        }
        if (purpose != null) {
            MT72 = SubfunctionPurpose(purpose, MT72);
        }

        if (InstructionForNextAgent != null && !InstructionForNextAgent.isEmpty()) {
//            SubfunctionInstructionForNextAgent(List<InstructionForNextAgent1> InstructionForNextAgent, String MT72, String method, String BICFITo, String BICIFrom, CashAccount38 cash)
            MT72 = SubfunctionInstructionForNextAgent(InstructionForNextAgent, MT72, sttelement, BICFITO, BICFIFROM, exist);
        }
        if (MXDebtorAgent != null) {
            MT72 = SubfunctionDebtorAgent(MXDebtorAgent, MT72);
        }

        if (MXPreviousInstructingAgent1 != null || MXPreviousInstructingAgent2 != null || MXPreviousInstructingAgent3 != null) {
            if (MXPreviousInstructingAgent1 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent1, MT72);

            if (MXPreviousInstructingAgent2 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent2, MT72);

            if (MXPreviousInstructingAgent3 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent3, MT72);
        }

        if (remittance != null) {
            MT72 = SubfunctionRemittanceInformation(remittance, MT72);
        }
        return MT72;
    }

    private static String SubfunctionRemittanceInformation(RemittanceInformation16 remittance, String mt72) {
        String mxRemittanceInfo = remittance.getUstrd();
        List<Instruction> codes = new ArrayList<>();
        boolean bnfIndicator = false;
        if (mxRemittanceInfo.contains("/BNF/")) {
            String TempInformation = extractBetweenPattern(mxRemittanceInfo,"/BNF/", "/TSU/");

            if (!TempInformation.isEmpty()) {
                codes.add(new Instruction("/BNF/", TempInformation));
                bnfIndicator = true;
            }
            mxRemittanceInfo = deletePattern(mxRemittanceInfo, "/BNF/" + TempInformation);
        }

        if (mxRemittanceInfo.contains("/TSU/")) {
            String TempInformation = extractBetweenPattern(mxRemittanceInfo,"/TSU/", "/BNF/");
            if (!TempInformation.isEmpty()) {
                codes.add(new Instruction("/TSU/", TempInformation));
            }
            mxRemittanceInfo = deletePattern(mxRemittanceInfo, "/TSU/" + TempInformation);
        }

        if (!mxRemittanceInfo.isEmpty()) {
            if (!bnfIndicator) {
                codes.add(new Instruction("/BNF/", mxRemittanceInfo));
            }
        }

        for (int i = 0; i < codes.size(); i++) {
            int numberOfEmptyLines = ReturnFirstLineEmpty(mt72, 6);
            if (numberOfEmptyLines != 0) {
                numberOfEmptyLines = 6 - numberOfEmptyLines + 1;
                String tempInformation = codes.get(i).getInstructionCode() + codes.get(i).getAdditionalInformation();
                if (!mt72.isEmpty())
                    mt72 += "\n";
                mt72 = AppendComplexMT72(numberOfEmptyLines, tempInformation, mt72);
            }
        }
        return mt72;
    }

    private static String SubfunctionPurpose(Purpose2Choice purpose, String mt72) {
        String mxPurpose = "";
        if (purpose.getPrtry() != null) {
            mxPurpose = purpose.getPrtry();
        } else {
            mxPurpose = purpose.getCd();
        }

        if (!mxPurpose.isEmpty()) {
            int numberOfEmptyLines = ReturnFirstLineEmpty(mt72, 6);
            if (numberOfEmptyLines != 0) {
                mxPurpose = "/PURP/" + mxPurpose;
            }

            numberOfEmptyLines = 6 - numberOfEmptyLines + 1;
            if (!mt72.isEmpty())
                mt72 += "\n";
            mt72 = AppendComplexMT72(numberOfEmptyLines, mxPurpose, mt72);
        }
        return mt72;
    }

    public static String MX_To_MT72FullField(BranchAndFinancialInstitutionIdentification6 MXIntermediaryAgent2, BranchAndFinancialInstitutionIdentification6 MXIntermediaryAgent3, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent1, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent2, BranchAndFinancialInstitutionIdentification6 MXPreviousInstructingAgent3, List<InstructionForCreditorAgent2> instruction, List<InstructionForNextAgent1> InstructionForNextAgent, CategoryPurpose1Choice category, List<ServiceLevel8Choice> service, LocalInstrument2Choice local, BranchAndFinancialInstitutionIdentification6 MXCreditorAgent, String sttelement, BranchAndFinancialInstitutionIdentification6 MXDebtorAgent, String BICFIFROM, String BICFITO, boolean exist) {
        String MT72 = "";
        if (MXIntermediaryAgent2 != null || MXIntermediaryAgent3 != null) {
            if (MXIntermediaryAgent2 != null)
                MT72 = SubfunctionIntermediaryAgents(MXIntermediaryAgent2, "");
            if (MXIntermediaryAgent3 != null) {
                MT72 = SubfunctionIntermediaryAgents(MXIntermediaryAgent3, MT72);
            }
        }

        if (service != null) {
            MT72 = SubfunctionServiceLevel2(service, MT72);
        }

        if (local != null && (local.getCd() != null || (local.getPrtry() != null && !local.getPrtry().equals("CRED") && !local.getPrtry().equals("CRTS") && !local.getPrtry().equals("SPAY") && !local.getPrtry().equals("SPRI") && !local.getPrtry().equals("SSTD")))) {
            MT72 = SubfunctionLocalInstrument(local, MT72);
        }

        if (category != null && ((category.getPrtry() != null && !category.getPrtry().equals("INTC CORT")) || (category.getCd() != null && !category.getCd().equals("INTC") && !category.getCd().equals("CORT")))) {
            MT72 = SubfunctionCategoryPurpose(category, MT72);
        }

        if (instruction != null || (MXCreditorAgent != null || MXCreditorAgent.getBrnchId() != null)) {
            MT72 = SubfunctionInstructionforCreditorAgentAndJP(MXCreditorAgent, instruction, MT72);
        }

        if (InstructionForNextAgent != null) {
//        SubfunctionInstructionForNextAgent
            MT72 = SubfunctionInstructionForNextAgent(InstructionForNextAgent, MT72, sttelement, BICFITO, BICFIFROM, exist);
        }
//
//        if (MXDebtorAgent != null) {
//            MT72 = SubfunctionDebtorAgent(MXDebtorAgent, MT72);
//        }

        if (MXPreviousInstructingAgent1 != null || MXPreviousInstructingAgent2 != null || MXPreviousInstructingAgent3 != null) {
            if (MXPreviousInstructingAgent1 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent1, MT72);

            if (MXPreviousInstructingAgent2 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent2, MT72);

            if (MXPreviousInstructingAgent3 != null)
                MT72 = SubfunctionPreviousInstructingAgent(MXPreviousInstructingAgent3, MT72);
        }
        return MT72;
    }

    public static String SubfunctionDebtorAgent(BranchAndFinancialInstitutionIdentification6 agent, String MT72) {
        String MTAgent = MX_To_MTBICNameAgent(agent, 210);
        if (!MTAgent.isEmpty()) {
            MTAgent = "/INS/" + MTAgent;
            int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
            if (numberOfEmptyLines != 0) {
                if (!MT72.isEmpty())
                    MT72 += "\n";
                return AppendComplexMT72(6 - numberOfEmptyLines, MTAgent, MT72);
            }
        }
        return MT72;
    }

    public static String SubfunctionInstructionForNextAgent(List<InstructionForNextAgent1> InstructionForNextAgent, String MT72, String method, String BICFITo, String BICIFrom, boolean exist) {
        String MTInstructionForNextAgent = "";
        if (InstructionForNextAgent.size() > 1) {
            MTInstructionForNextAgent = InstructionForNextAgent.get(0).getInstrInf();
            for (int i = 1; i < InstructionForNextAgent.size(); i++) {
                if (InstructionForNextAgent.get(i - 1).getInstrInf().length() < 35 && !InstructionForNextAgent.get(i).getInstrInf().startsWith(".*\\/[A-Z]{1,8}\\/.*")) {
                    MTInstructionForNextAgent += "/TempREC/" + InstructionForNextAgent.get(i).getInstrInf();
                } else {
                    MTInstructionForNextAgent += InstructionForNextAgent.get(i).getInstrInf();
                }
            }
        }
        String MtInstructionTemp = "";
        if (MTInstructionForNextAgent.contains("/FIN53/")) {
            List<String> temp = new ArrayList<>();
            temp.add("/[A-Z]{1,8}/");
            temp.add("/TempREC/");
            MtInstructionTemp = extractBetweenPattern(MTInstructionForNextAgent, "/FIN53/", temp);
            if (isBIC(MtInstructionTemp) && (method.equals("INGA") || method.equals("INDA"))) {
                if (exist|| (!exist && (BICFITo.substring(0, 6).equals(MtInstructionTemp.substring(0, 6)) || BICIFrom.substring(0, 6).equals(MtInstructionTemp.substring(0, 6))))) {
                    MtInstructionTemp = "/FIN53/" + MtInstructionTemp;
                    MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll(MtInstructionTemp, "");
                }
            }

        }

        if (!MTInstructionForNextAgent.isEmpty()) {
//            1 search for pattern
            List<Instruction> instructions = new ArrayList<>();
            List<String> temp = new ArrayList<>();
            temp.add("(/[A-Z]{1,8}/)");
            temp.add("/TempREC/");
            boolean existRec = false;
            while(!MTInstructionForNextAgent.isEmpty() && (MTInstructionForNextAgent.contains("/REC/") || MTInstructionForNextAgent.contains("/INT/") || MTInstructionForNextAgent.contains("/FIN53/") || MTInstructionForNextAgent.matches(".*\\/[A-Z]{1,8}\\/.*"))) {
                Instruction instr = new Instruction();
                String info = "";
                if (MTInstructionForNextAgent.contains("/REC/")) {
                    instr.setInstructionCode("/REC/");
                    info = extractBetweenPattern(MTInstructionForNextAgent, "/REC/", temp);
                    instr.setAdditionalInformation(info);
                    info = "/REC/" + info;
                    MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll(info, "");
                    instructions.add(instr);
                    existRec = true;
                } else if (MTInstructionForNextAgent.contains("/INT/")) {
                    instr.setInstructionCode("/INT/");
                    info = extractBetweenPattern(MTInstructionForNextAgent, "/INT/", temp);
                    instr.setAdditionalInformation(info);
                    info = "/INT/" + info;
                    MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll(info, "");
                    instructions.add(instr);
                } else if (MTInstructionForNextAgent.contains("/FIN53/")) {
                    instr.setInstructionCode("/FIN53/");
                    info = extractBetweenPattern(MTInstructionForNextAgent, "/FIN53/", temp);
                    instr.setAdditionalInformation(info);
                    instructions.add(instr);
                    info = "/FIN53/" + info;
                    MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll(info, "");
                } else if (MTInstructionForNextAgent.matches(".*\\/[A-Z]{1,8}\\/.*")) {
                    Pattern pattern = Pattern.compile("^(\\/[A-Z]{1,8}\\/)");
                    Matcher fromMatcher = pattern.matcher(MTInstructionForNextAgent);
                    fromMatcher.find();
                    String code = fromMatcher.group(1);
                    instr.setInstructionCode(code);
                    info = extractBetweenPattern(MTInstructionForNextAgent, code, temp);
                    instr.setAdditionalInformation(info);
                    info = code + info;
                    MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll(info, "");
                    instructions.add(instr);
                }
            }
            if (!existRec && !MTInstructionForNextAgent.isEmpty()) {
                MTInstructionForNextAgent = MTInstructionForNextAgent.replaceAll("/TempREC/", "");
                instructions.add(new Instruction("/REC/", MTInstructionForNextAgent));
            }

            for (Instruction instruction : instructions) {
                int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
                if (numberOfEmptyLines != 0) {
                    numberOfEmptyLines = 6 - numberOfEmptyLines + 1;
                    if (!MT72.isEmpty())
                        MT72 += "\n";
                    String MTinstruction = instruction.getInstructionCode() + instruction.getAdditionalInformation();
                    MT72 = AppendComplexMT72(numberOfEmptyLines, MTinstruction, MT72);
                } else {
                    break;
                }
            }
        }
//     not completed
        return MT72;
    }

    public static String SubfunctionInstructionforCreditorAgentAndJP(BranchAndFinancialInstitutionIdentification6 creditor, List<InstructionForCreditorAgent2> instructions, String MT72) {
        List<String> codeTable = new ArrayList<>();
        codeTable.add("/HOLD/");
        codeTable.add("/CHQB/");
        codeTable.add("/PHQB/");
        codeTable.add("/PHOB/");
        codeTable.add("/TELB/");
        codeTable.add("/TempAcc/");
        String mxJpInstruction = "";
        String mxInstruction = "";
        if (creditor.getBrnchId().getId() != null && (creditor.getFinInstnId().getBICFI() != null || (creditor.getFinInstnId().getPstlAdr() != null && creditor.getFinInstnId().getPstlAdr().getCtry() != null))) {
            if (creditor.getFinInstnId().getBICFI().substring(4, 6).equals("JP") || creditor.getFinInstnId().getPstlAdr().getCtry().equals("JP")) {
                mxJpInstruction = creditor.getBrnchId().getId();
            }
        }
        String temp = "";
        List<String> AccTable = new ArrayList<>();
        if (instructions != null && instructions.size() > 2 && instructions.get(0).getCd() == null && instructions.get(1).getCd() == null) {
            SubfunctionAnalyse2OccurrencesNoCode(instructions, codeTable, AccTable);
        } else if (instructions != null) {
            SubfunctionAnalysePer1Occurrence(instructions, codeTable, AccTable);
        }

        if (AccTable.size() > 0) {
            mxInstruction = AccTable.get(0);
            for (int m = 1; m < AccTable.size(); m++) {
                mxInstruction += " " + AccTable.get(m);
            }
        }

        if (!mxInstruction.isEmpty()) {
            if (mxJpInstruction.matches("//d*")) {
                mxInstruction = mxJpInstruction + " " + mxInstruction;
            }
        } else {
            if (!mxJpInstruction.isEmpty())
                mxInstruction = mxJpInstruction;
        }
        String mtInstrction = "";
        if (!mxInstruction.isEmpty()) {
            mtInstrction = "/ACC/" + mxInstruction;
            int numberOfEmptyLines = 6 - ReturnFirstLineEmpty(MT72, 6);
            return AppendComplexMT72(numberOfEmptyLines, mtInstrction, MT72);
        }
        return MT72;
    }

    public static void SubfunctionAnalysePer1Occurrence(List<InstructionForCreditorAgent2> list, List<String> codeList, List<String> accs) {
        String mxInstruction = "", instructionCode = "";
        List<String> accTable1 = new ArrayList<>(), accTable2 = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getInstrInf() != null) {
                mxInstruction = list.get(i).getInstrInf();
                if (list.get(i).getCd() != null) {
                    instructionCode = list.get(i).getCd();
                }
                SubfunctionExtractACC(instructionCode, codeList, mxInstruction, accs);
                if (i == 1) {
                    accTable1 = new ArrayList<>();
                    for (int k = 0; k < accs.size(); k++) {
                        accTable1.add(accs.get(k));
                    }
                } else {
                    accTable2 = new ArrayList<>();
                    for (int k = 0; k < accs.size(); k++)
                        accs.add(accs.get(i));
                }
            }
        }

        accs = new ArrayList<>();

        for (int i = 0; i < accTable1.size(); i++) {
            accs.add(accTable1.get(i));
        }

        for (int i = 0; i < accTable2.size(); i++) {
            accs.add(accTable2.get(i));
        }
    }

    public static void SubfunctionAnalysePer1Occurrence2(List<InstructionForCreditorAgent2> list, List<String> codeList, List<Instruction> accs) {
        String mxInstruction = "", instructionCode = "";
        List<Instruction> accTable1 = new ArrayList<>(), accTable2 = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getInstrInf() != null) {
                mxInstruction = list.get(i).getInstrInf();
                if (list.get(i).getCd() != null) {
                    instructionCode = list.get(i).getCd();
                } else {
                    instructionCode = "";
                }
                SubfunctionExtractCode(instructionCode, codeList, mxInstruction, accs);
//                subfunctionExtractC(instructionCode, codeList, mxInstruction, accs);
            } else {
                accs.add(new Instruction(list.get(i).getCd(), ""));
            }

            if (i == 0) {
                for (int j = 0; j < accs.size(); j++) {
                    accTable1.add(new Instruction(accs.get(0).getInstructionCode(), accs.get(0).getAdditionalInformation()));
                }
            } else {
                for (int j = 0; j < accs.size(); j++) {
                    accTable2.add(new Instruction(accs.get(0).getInstructionCode(), accs.get(0).getAdditionalInformation()));
                }
            }
            accs = new ArrayList<>();
        }

        accs = new ArrayList<>();

        for (int i = 0; i < accTable1.size(); i++) {
            accs.add(accTable1.get(i));
        }

        for (int i = 0; i < accTable2.size(); i++) {
            accs.add(accTable2.get(i));
        }
    }


    public static void SubfunctionAnalyse2OccurrencesNoCode(List<InstructionForCreditorAgent2> instructions, List<String> codeList, List<String> AccTable) {
        String mxInstruction = "";
        if (instructions.get(0).getInstrInf().length() < 140 && codeList.contains(instructions.get(1).getInstrInf().substring(0, 5))) {
            mxInstruction = instructions.get(0).getInstrInf() + "/TempACC/" + instructions.get(1).getInstrInf();
        } else {
            mxInstruction = instructions.get(0).getInstrInf() + instructions.get(1).getInstrInf();
        }
        SubfunctionExtractACC("", codeList, mxInstruction, AccTable);
    }

    public static String SubfunctionInstructionForCreditorAgent(List<InstructionForCreditorAgent2> instructions, String MT72) {
        String mxInstruction = "";
        List<String> codeList = new ArrayList<>();
        codeList.add("/UDLC/");
        codeList.add("/PHOB/");
        codeList.add("/TELB/");
        List<String>CodeTable = new ArrayList<>();
        CodeTable.add("/UDLC/");
        CodeTable.add("/PHOB/");
        CodeTable.add("/TELB/");
        CodeTable.add("/TempAcc/");
        CodeTable.add("/UDLC/");
        List<Instruction>ACCTable = new ArrayList<>(), UDLCTable = new ArrayList<>(), PHOBTable = new ArrayList<>(),TELBTAble = new ArrayList<>();
        List<Instruction> table = new ArrayList<>();
        if (instructions.size() > 1 && (instructions.get(0).getCd() == null || instructions.get(0).getCd().isEmpty()) && (instructions.get(1).getCd() == null || instructions.get(1).getCd().isEmpty()) ) {
            if (instructions.get(0).getInstrInf() != null && instructions.get(0).getInstrInf().length() < 140 && ((instructions.get(1).getInstrInf().isEmpty() || !codeList.contains(instructions.get(1).getInstrInf().substring(0, 6))))) {
                mxInstruction = instructions.get(0).getInstrInf() + "/TempACC/" + instructions.get(1).getInstrInf();
            } else {
                mxInstruction = instructions.get(0).getInstrInf() + instructions.get(1).getInstrInf();
            }

            String instructionCode = "";
            SubfunctionExtractCode(instructionCode, CodeTable, mxInstruction, table);
        } else {
            SubfunctionAnalysePer1Occurrence2(instructions, codeList,table);
        }

        for (int i = 0; i < table.size(); i++) {
            if (table.get(i).getInstructionCode() == null || table.get(i).getInstructionCode().isEmpty() || table.get(i).getInstructionCode().equals("/TempAcc/")) {
                Instruction instruct = new Instruction("/ACC/", SubfunctionSameCodeInfoConcatenation(table.get(i).getAdditionalInformation(), ""));
                ACCTable.add(instruct);
            } else if (table.get(i).getInstructionCode().equals("/UDLC/")) {
                UDLCTable.add(new Instruction("/UDLC/", SubfunctionSameCodeInfoConcatenation(table.get(i).getAdditionalInformation(), "")));

            } else if (table.get(i).getInstructionCode().equals("/PHOB/")) {
                PHOBTable.add(new Instruction("/PHONBEN/", SubfunctionSameCodeInfoConcatenation(table.get(i).getAdditionalInformation(), "")));
            } else if (table.get(i).getInstructionCode().equals("/TELB/")) {
                PHOBTable.add(new Instruction("/TELEBEN/", SubfunctionSameCodeInfoConcatenation(table.get(i).getAdditionalInformation(), "")));
            }
        }

        table = new ArrayList<>();
        for (int i = 0; i < UDLCTable.size(); i++) {
            table.add(UDLCTable.get(i));
        }

        for (int i = 0; i < ACCTable.size(); i++) {
            table.add(ACCTable.get(i));
        }

        for (int i = 0; i < PHOBTable.size(); i++) {
            table.add(PHOBTable.get(i));
        }

        for (int i = 0; i < TELBTAble.size(); i++) {
            table.add(TELBTAble.get(i));
        }

        for (int i = 0; i < table.size(); i++) {
            int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
            if (numberOfEmptyLines != 0) {
                numberOfEmptyLines = 6 - numberOfEmptyLines + 1;
                String temp72 = table.get(i).getInstructionCode() + table.get(i).getAdditionalInformation();
                if (!MT72.isEmpty())
                    MT72 += "\n";
                MT72 = AppendComplexMT72(numberOfEmptyLines, temp72, MT72);
            }
        }
        return MT72;
    }

    public static String SubfunctionSameCodeInfoConcatenation(String extractedString, String text) {

        if (!extractedString.isEmpty()) {
            if (text != null && !text.isEmpty()) {
                text += " " + extractedString;
            } else {
                text = extractedString;
            }
        }
        return text;
    }

    public static void SubfunctionExtractCode(String instructionCode, List<String> CodeTable, String mxInstruction, List<Instruction> table) {
        String RemainingString = mxInstruction;
        for (int i = 0; i < CodeTable.size(); i++) {
            if (!RemainingString.isEmpty()) {
                if (RemainingString.contains(CodeTable.get(0))) {
                    List<String> temp = new ArrayList<>();
                    for (int h = 1; h < CodeTable.size(); h++) {
                        temp.add(CodeTable.get(h));
                    }

                    String mxText = extractBetweenPattern(RemainingString, CodeTable.get(0), temp);
                    Instruction instruc = new Instruction();
                    instruc.setInstructionCode(CodeTable.get(0));
                    instruc.setAdditionalInformation(mxText);
                    table.add(instruc);
                    String foundPattern = CodeTable.get(0) + mxText;
                    RemainingString = deletePattern(RemainingString, foundPattern);
                }

                String code0 = CodeTable.get(0);
                for (int t = 1; t < CodeTable.size(); t++) {
                    CodeTable.set(t - 1, CodeTable.get(t));
                }
                CodeTable.set(CodeTable.size() - 1, code0);
            }
        }

        if (!RemainingString.isEmpty() || !instructionCode.isEmpty()) {
            Instruction instrcut = new Instruction();
            instrcut.setInstructionCode(instructionCode);
            instrcut.setInstructionCode(RemainingString);
            table.add(instrcut);
        }
    }

    public static String SubfunctionCategoryPurpose(CategoryPurpose1Choice category, String MT72) {
        String MXCategory = "";

        if (category.getPrtry() != null)
            MXCategory = category.getPrtry();
        else
            MXCategory = category.getCd();

        int numberOfEmptyLines =  ReturnFirstLineEmpty(MT72, 6);
        if (numberOfEmptyLines != 0) {
            numberOfEmptyLines = 6 - numberOfEmptyLines;
            MXCategory = "/CATPURP/" + MXCategory;
            if (!MT72.isEmpty())
                MT72 += "\n";
            return AppendComplexMT72(numberOfEmptyLines, MXCategory, MT72);
        }
        return MT72;
    }

    public static void SubfunctionExtractACC(String instructionCode, List<String> code, String mxInstruction, List<String> accs) {
        String remainingString = mxInstruction;
        String mxText = "";
        List<String> codes = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        accs = new ArrayList<>();
        for (int k = 0; k < 5; k++) {
            if (remainingString.length() > 0) {
                if (remainingString.contains(code.get(0))) {
                    mxText = extractBetweenPattern(remainingString, code.get(0), List.of(code.get(1), code.get(2), code.get(3), code.get(4)));
                    codes.add(code.get(0));
                    texts.add(mxText);
                    String FoundPattern = code.get(0) + mxText;
                    remainingString = deletePattern(remainingString, FoundPattern);
                }
                String Temp = code.get(0);
                for (int t = 1; t < 5; t++)
                    code.set(t - 1, code.get(t));
                code.set(4, Temp);
            }
        }
        if (!codes.isEmpty()) {
            for (int k = 0; k < code.size(); k++) {
                if (codes.get(k).equals("/TempACC/") || codes.get(k).equals("/CHQB/")) {
                    if (!texts.get(k).isEmpty()) {
                        accs.add(texts.get(k));
                    }
                }
            }
        }

        if (!remainingString.isEmpty() && (instructionCode.isEmpty() || instructionCode.equals("CHQB"))) {
            accs.add(remainingString);
        }
    }

    public static void SubfunctionExtractCodeTable(String instructionCode, List<String> code, String mxInstruction, List<String> accs) {
        String remainingString = mxInstruction;
        String mxText = "";
        List<String> codes = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        accs = new ArrayList<>();
        for (int k = 0; k < 5; k++) {
            if (remainingString.length() > 0) {
                if (remainingString.contains(code.get(0))) {
                    mxText = extractBetweenPattern(remainingString, code.get(0), List.of(code.get(1), code.get(2), code.get(3), code.get(4)));
                    codes.add(code.get(0));
                    texts.add(mxText);
                    String FoundPattern = code.get(0) + mxText;
                    remainingString = deletePattern(remainingString, FoundPattern);
                }
                String Temp = code.get(0);
                for (int t = 1; t < 5; t++)
                    code.set(t - 1, code.get(t));
                code.set(4, Temp);
            }
        }
        if (!codes.isEmpty()) {
            for (int k = 0; k < code.size(); k++) {
                if (codes.get(k).equals("/TempACC/") || codes.get(k).equals("/CHQB/")) {
                    if (!texts.get(k).isEmpty()) {
                        accs.add(texts.get(k));
                    }
                }
            }
        }

        if (!remainingString.isEmpty() && (instructionCode.isEmpty() || instructionCode.equals("CHQB"))) {
            accs.add(remainingString);
        }
    }


    public static String SubfunctionLocalInstrument(LocalInstrument2Choice local, String MT72) {
        String mxLocal = "";
        if (local.getPrtry() != null)
            mxLocal = local.getPrtry();
        else
            mxLocal = local.getCd();

        int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
        if (numberOfEmptyLines == 0)
            return MT72;
        numberOfEmptyLines = 6 - numberOfEmptyLines;
        mxLocal = "/LOCINS/" + mxLocal;
        if (!MT72.isEmpty())
            MT72 += "\n";
        return AppendComplexMT72(numberOfEmptyLines, mxLocal, MT72);
    }

    public static String SubfunctionServiceLevel2(List<ServiceLevel8Choice> services, String MT72) {
        for (int i = 0; i < services.size(); i++) {
            if (services.get(i).getPrtry() != null || (services.get(i).getCd() != null && !services.get(i).getCd().equals("SDVA") && !services.get(i).getCd().matches("^G00[1-9]$"))) {
                int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
                if (numberOfEmptyLines != 0) {
                    String mxServiceLevel = "/SVCLVL/";
                    if (services.get(i).getPrtry() != null)
                        mxServiceLevel += services.get(i).getPrtry();
                    else
                        mxServiceLevel += services.get(i).getCd();
                    numberOfEmptyLines = 6 - numberOfEmptyLines;
                    if (!MT72.isEmpty())
                        MT72 += "\n";
                    return AppendComplexMT72(numberOfEmptyLines, mxServiceLevel, MT72);
                }
            }
        }
        return MT72;
    }

    public static String SubfunctionServiceLevel(List<ServiceLevel8Choice> services, String MT72) {
        String mxServiceLevel = "";
        for (int i = 0; i < services.size(); i++) {
            mxServiceLevel = "";
            if (services.get(i).getPrtry() != null) {
                mxServiceLevel = services.get(i).getPrtry();
            } else {
                if ((services.get(i).getCd() != null && !services.get(i).getCd().matches("^G00[1-9]$"))) {
                    mxServiceLevel = services.get(i).getCd();
                }
            }
            if (!mxServiceLevel.isEmpty()) {
                int numberOfEmptyLines = ReturnFirstLineEmpty(MT72, 6);
                if (numberOfEmptyLines != 0) {
                    mxServiceLevel = "/SVCLVL/" + mxServiceLevel;
                    numberOfEmptyLines = 6 - numberOfEmptyLines;
                    if (!MT72.isEmpty())
                        MT72 += "\n";
                    MT72 = AppendComplexMT72(numberOfEmptyLines, mxServiceLevel, MT72);
                }
            }
        }
        return MT72;
    }

    public static String SubfunctionPreviousInstructingAgent(BranchAndFinancialInstitutionIdentification6 PreviousInstructingAgent1, String MT72) {
        String MTAgent = "";
        int NumberOfEmptyLines = 0;
        int RequiredLength = 0;
        RequiredLength = 210;

        if (PreviousInstructingAgent1 != null) {
            MTAgent = MX_To_MTBICNameAgent(PreviousInstructingAgent1, RequiredLength);
            if (!MTAgent.isEmpty()) {
                MTAgent = "/INS/" + MTAgent;
                int nb = ReturnFirstLineEmpty(MT72, 6);
                if (nb != 0) {
                    NumberOfEmptyLines = 6 - nb;
                    /* Append info to Field 72 */
                    if (!MT72.isEmpty())
                        MT72 += "\n";
                    MT72 = AppendComplexMT72(NumberOfEmptyLines, MTAgent, MT72);
                }
            }
        }
        return MT72;
    }

    public static String MX_To_MTBICNameAgent(BranchAndFinancialInstitutionIdentification6 MxAgent, int MaxLength) {
        String MXBICFI, MXName;
        ClearingSystemMemberIdentification2 MXClearingID;
        MXBICFI = MxAgent.getFinInstnId().getBICFI();
        MXName = MxAgent.getFinInstnId().getNm();
        MXClearingID = MxAgent.getFinInstnId().getClrSysMmbId();
        String MTAgent = "";

        if (MXBICFI != null && !MXBICFI.isEmpty()) {
            MTAgent = MXBICFI;
        } else if (MXName != null && !MXName.isEmpty()) {
            if (MXName.length() > MaxLength) {
                MTAgent = MXName.substring(0, MaxLength) + "+";
            } else {
                MTAgent = MXName;
            }
        } else if (MXClearingID != null) {
            MTAgent = MXClearingID.getClrSysId().getCd() + MXClearingID.getMmbId();
            if (MTAgent.length() > MaxLength) {
                MTAgent = MTAgent.substring(0, MaxLength) + "+";
            }
        }

        return MTAgent;
    }

    public static String SubfunctionIntermediaryAgents(BranchAndFinancialInstitutionIdentification6 IntermediaryAgent2, String MT72) {
        BranchAndFinancialInstitutionIdentification6 MXagent;
        if (IntermediaryAgent2 != null) {
            MXagent = IntermediaryAgent2;
            String MTAgent = MX_To_MTAgent(IntermediaryAgent2, 6);
            if (MTAgent.length() > 0) {
                if (ReturnFirstLineEmpty(MT72, 6) != 0) {
                    MTAgent = "/INTA/" + MTAgent;
                    int NumberOfEmptyLines = 6 - ReturnFirstLineEmpty(MT72, 6) + 1;
                    if (!MT72.isEmpty())
                        MT72 += "\n";
                    MT72 = AppendComplexMT72(NumberOfEmptyLines, MTAgent, MT72);
                }
            }
        }
        return MT72;
    }

    public static String MX_To_MTAgent(BranchAndFinancialInstitutionIdentification6 mxAgent, int length) {
        String BICFI = mxAgent.getFinInstnId().getBICFI();
        String Name = mxAgent.getFinInstnId().getNm();
        String townName = mxAgent.getFinInstnId().getPstlAdr().getTwnNm();
        String Ctry = mxAgent.getFinInstnId().getPstlAdr().getCtry();
        String MtAgent = "";
        if (BICFI != null)
            return BICFI;

        if (Name != null) {
            if (Ctry != null) {
                if (Name.length() > length) {
                    MtAgent = Name.substring(0, length - 1) + "+";
                } else
                    MtAgent = Name;
                MtAgent = MtAgent + "(" + Ctry + "(" + townName;
            } else {
                if (Name.length() > length) {
                    MtAgent = Name.substring(0, length - 1) + "+";
                } else
                    MtAgent = Name;
            }
        } else if (mxAgent.getFinInstnId().getClrSysMmbId() != null) {
            return mxAgent.getFinInstnId().getClrSysMmbId().getClrSysId().getCd() + mxAgent.getFinInstnId().getClrSysMmbId().MmbId;
        }

        return MtAgent;
    }

    public static String MX_To_MT23E_BIS(ArrayList<InstructionForCreditorAgent2> inst) {
        List<Instruction> instructions = new ArrayList<>();
        Set<String> codeList = new HashSet<>();
        codeList.add("/CHQB/");
        codeList.add("/HOLD/");
        codeList.add("/PHOB/");
        codeList.add("/TELB/");
        String MXInstruction = "";
        if (inst.size() > 1 && inst.get(0).getCd() == null && inst.get(1).getCd() == null) {
            if (inst.get(0).getInstrInf().length() < 140 && !codeList.contains(inst.get(1).getInstrInf().substring(0, 6))) {
                MXInstruction = inst.get(0).getInstrInf() + "/TempACC/" + inst.get(1).getInstrInf();
            } else {
                MXInstruction = inst.get(0).getInstrInf() + inst.get(1).getInstrInf();
            }
        } else if (inst.size() > 0 && (inst.get(0).getCd() == null || inst.get(0).getCd() == "")) {
            MXInstruction = inst.get(0).getInstrInf();
        } else {
            return null;
        }

        ArrayList<String> codes = new ArrayList<>();
        codes.add("/CHQB/");
        codes.add("/HOLD/");
        codes.add("/PHOB/");
        codes.add("/TELB/");
        codes.add("/TempACC/");

        String RemainingString = MXInstruction;
        String MXText = "";
        String FoundPatternText = "";
        for (int i = 0; i < codes.size(); i++) {
            if (!RemainingString.isEmpty()) {
                if (RemainingString.contains(codes.get(0))) {
                    List<String> tempArray = new ArrayList<>();
                    for (int h = 1; h < codes.size(); h++)
                        tempArray.add(codes.get(h));
                    MXText = extractBetweenPattern(RemainingString, codes.get(0),tempArray);
                    Instruction instruction = new Instruction();
                    instruction.setInstructionCode(codes.get(0).substring(1, codes.get(0).length() - 1));
                    instruction.setAdditionalInformation(MXText);
                    FoundPatternText = codes.get(0) + MXText;
                    RemainingString = deletePattern(RemainingString, FoundPatternText);

                    if (codes.get(0).equals("/CHQB/") && !MXText.isEmpty()) {
                        instruction.setAdditionalInformation("");
                    }
                    instructions.add(instruction);
                    String Temp = codes.get(0);
                    for (int t = 1; t < codes.size(); t++) {
                        codes.set(t - 1, codes.get(t));
                    }
                    codes.set(4, Temp);
                }

            }
        }


        String ans = "";
        if (!instructions.isEmpty()) {
            for (int i = 0; i < instructions.size(); i++) {
                if (instructions.get(i).getInstructionCode().equals("TempACC")) {
                    continue;
                }
                if (instructions.get(i).getAdditionalInformation() != null && !instructions.get(i).getAdditionalInformation().isEmpty()) {
                    if (instructions.get(i).getAdditionalInformation().length() > 30) {
                        Instruction instruction = instructions.get(i);
                        instruction.setAdditionalInformation(instruction.getAdditionalInformation().substring(0, 29) + "+");
                        instructions.set(i, instruction);
                    }
                    if (!ans.isEmpty())
                        ans += "\n";
                    ans += instructions.get(i).getInstructionCode() + "/" + instructions.get(i).getAdditionalInformation();
                } else {
                    if (!ans.isEmpty())
                        ans += "\n";
                    ans += instructions.get(i).getInstructionCode();
                }
            }
        }
        return ans;
    }

    public static String MX_To_MT23E(ArrayList<InstructionForCreditorAgent2> inst) {
        String RemainingString = "";
        String MXText = "";
        String FoundPatternText =  "";
        ArrayList<Instruction> instructions = new ArrayList<>();
        /*Max 2 occurrences of InstructionForCreditorAgent */
        int i = -1;
        for (int j = 0; j < inst.size(); j++) {
            if (inst.get(j).getCd().equals("CHQB") || inst.get(j).getCd().equals("HOLD") || inst.get(j).getCd().equals("PHOB") || inst.get(j).getCd().equals("TELB")) {
                /* search for other codes and related instruction in InstructionForCreditorAgent[n].InstructionInformation */
                RemainingString = inst.get(j).getInstrInf();
                if (RemainingString.contains("/CHQB/")) {
                    i++;
                    Instruction instruction = new Instruction();
                    instruction.setInstructionCode("CHQB");
                    instructions.add(instruction);
                    ArrayList<String> pattern = new ArrayList<>();
                    pattern.add("/HOLD/");
                    pattern.add("/PHOB/");
                    pattern.add("/TELB/");
                    MXText = extractBetweenPattern(inst.get(j).getInstrInf(), "/CHQB/", pattern);
                    /* no additional information is expected with code “CHQB”, at least if the payment is originated in MT. If found, ignore it in this function. It is translated to Field 72 with code /ACC/ from SubfunctionInstructionforCreditorAgentAndJP called in MX_To_MT72FullField */

                    FoundPatternText = "/CHQB/" + MXText;
                    RemainingString = deletePattern(RemainingString,FoundPatternText);
                }/* ENDIF IsPresentPattern “/HOLD/”  */
                /* Reinitialise MXText for next search */
                MXText = "";
                if (RemainingString.contains("/HOLD/")) {
                    i++;
                    Instruction instruction = new Instruction();
                    instruction.setInstructionCode("HOLD");
                    ArrayList<String> pattern = new ArrayList<>();
                    pattern.add("/CHQB/");
                    pattern.add("/PHOB/");
                    pattern.add("/TELB/");
                    MXText = extractBetweenPattern(inst.get(j).getInstrInf(), "/HOLD/", pattern);
                    /* no additional information is expected with code “CHQB”, at least if the payment is originated in MT. If found, ignore it in this function. It is translated to Field 72 with code /ACC/ from SubfunctionInstructionforCreditorAgentAndJP called in MX_To_MT72FullField */
                    instruction.setAdditionalInformation(MXText);
                    instructions.add(instruction);
                    FoundPatternText = "/HOLD/" + MXText;
                    RemainingString = deletePattern(RemainingString,FoundPatternText);
                } /* ENDIF IsPresentPattern “/HOLD/”  */

                /* Reinitialise MXText for next search */
                MXText = "";
                if (RemainingString.contains("/PHOB/")) {
                    i++;
                    Instruction instruction = new Instruction();
                    instruction.setInstructionCode("PHOB");

                    ArrayList<String> pattern = new ArrayList<>();
                    pattern.add("/CHQB/");
                    pattern.add("/HOLD/");
                    pattern.add("/TELB/");
                    MXText = extractBetweenPattern(inst.get(j).getInstrInf(), "/PHOB/", pattern);
                    instruction.setAdditionalInformation(MXText);
                    instructions.add(instruction);

                    FoundPatternText = "/PHOB/" + MXText;
                    RemainingString = deletePattern(RemainingString,FoundPatternText);
                }

                MXText = "";
                if (RemainingString.contains("/TELB/")) {
                    i++;
                    Instruction instruction = new Instruction();
                    instruction.setInstructionCode("TELB");
                    ArrayList<String> pattern = new ArrayList<>();
                    pattern.add("/CHQB/");
                    pattern.add("/PHOB/");
                    pattern.add("/HOLD/");
                    MXText = extractBetweenPattern(inst.get(j).getInstrInf(), "/TELB/", pattern);
                    instruction.setAdditionalInformation(MXText);

                    FoundPatternText = "/TELB/" + MXText;
                    RemainingString = deletePattern(RemainingString,FoundPatternText);
                }
                i++;
                Instruction instruction = new Instruction();
                instruction.setInstructionCode(inst.get(j).getCd());

                if (!RemainingString.isEmpty()) {
                    /*Field 23E with code CHQB does not allow additional information – Information is translated to field 72 using the function MX_To_MT72FullField */
                    if (inst.get(j).getCd().equals("CHQB")) {
                        RemainingString = "";
                    }
                    instruction.setAdditionalInformation(RemainingString);
                }
                instructions.add(instruction);
            }
        }
        String ans = "";
        for (int j = 0; j < instructions.size(); j++) {
            String additionalInformation = "";
            if (instructions.get(j).getAdditionalInformation() != null) {
                additionalInformation = instructions.get(j).getAdditionalInformation();
                 if (instructions.get(j).getAdditionalInformation().length() > 30)
                     additionalInformation = additionalInformation.substring(0, 29) + "+";
            }
            if (!ans.isEmpty())
                ans += "\n";

            ans += instructions.get(j).getInstructionCode();
            if (!additionalInformation.isEmpty())
                ans += "/" + additionalInformation;
        }

        return ans;
    }

    public static String deletePattern(String text, String patternToDelete) {
        if (text == null || text.isEmpty() || patternToDelete == null || patternToDelete.isEmpty()) {
            return text;
        }
        return text.replaceFirst(Pattern.quote(patternToDelete), "");
    }

    public static String MX_To_MTEmptyLine(String tag, String value) {
        String temp[] = value.split("\r\n");
        for (int i = 0; i < temp.length; i++) {
            String line = temp[i];
            if (tag.equals("72") && line.startsWith("//")) {
                line = trimRight(line, ' ');
                line = line.substring(2);
                if (line.isEmpty())
                    temp[i] = "";
            } else if ((tag.equals("50F") || tag.equals("59F")) && (line.startsWith("2/"))) {
                line = trimRight(line, ' ');
                if (line.equals("2/")) {
                    temp[i] = "";
                }
            } else {
                line = trimRight(line, ' ');
                if (line.isEmpty()) {
                    temp[i] = "";
                }
            }
        }
        String ans = "";
        for (int i = 0; i < temp.length; i++) {
            if (!temp[i].isEmpty()) {
                if (!ans.isEmpty())
                    ans += "\n";
                ans += temp[i];
            }
        }
        return ans;
    }

}
