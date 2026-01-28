package com.example.swifv2.convFunc;


import com.example.swifv2.helper.Entities.*;
import com.example.swifv2.helper.Helper;
import com.example.swifv2.models.param.ConversionResult;
import com.example.swifv2.models.param.ScMappingMtToMx;
import com.example.swifv2.obectList.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ConvertionFunction {

    private static final Logger logger = LoggerFactory.getLogger(ConvertionFunction.class);

    /**
     * Main method with optional fromPosition (pass null to default to 0).
     */
    public static String extractFromPattern(String value, Integer fromPosition, String fromPattern) {

        if (value == null || fromPattern == null)
            return "";

        // Remove all CRLF

        String normalized = value.replaceAll("\\r\\n|\\n|\\r", "");

        // Default position if null

        int startPos = (fromPosition == null) ? 0 : fromPosition;

        // Make sure position is valid

        if (startPos < 0 || startPos >= normalized.length())
            return "";

        // Substring from startPos and search for pattern

        String sub = normalized.substring(startPos);

        int index = sub.indexOf(fromPattern);

        if (index == -1)
            return "";

        return sub.substring(index + fromPattern.length());

    }

    /**
     * Overload when no fromPosition is given.
     */

    public static String extractFromPattern(String value, String fromPattern) {

        return extractFromPattern(value, null, fromPattern);

    }

    public static String MT_To_MXOffset(String pOffset) {
        if (pOffset == null || pOffset.length() != 4) {
            return null; // ou tu peux throw une IllegalArgumentException ici
        }
        String hours = pOffset.substring(0, 2);
        String minutes = pOffset.substring(2, 4);
        return hours + ":" + minutes;
    }

    public static String MT_To_MXTimeOffset(String p_mt) {
        try {
            // Exemple d'entrée : "1230+0200" ou "0915-0500"
            String v_time = p_mt.substring(0, 4);
            String v_sign = p_mt.substring(4, 5);
            String v_offset = p_mt.substring(5, 9);
            String v_mx_time = MT_To_MXTime(v_time);
            String v_mx_offset = MT_To_MXOffset(v_offset);

            return v_mx_time + v_sign + v_mx_offset;

        } catch (Exception e) {
            System.err.println("Erreur MT_To_MXTimeOffset : " + e.getMessage());
            return null;
        }
    }

    public static String MT_To_MXTime(String pTime) {
        if (pTime == null || pTime.length() != 4) {
            return null; // ou tu peux lancer une exception si besoin
        }

        String hours = pTime.substring(0, 2);
        String minutes = pTime.substring(2, 4);

        return hours + ":" + minutes + ":00";
    }

    public static String MT_To_MXDate(String mtDate) {
        if (mtDate == null)
            return null;
        String year;
        String month;
        String day;
        if (mtDate.length() == 8) {
            // Format is YYYYMMDD
            year = mtDate.substring(0, 4);
            month = mtDate.substring(4, 6);
            day = mtDate.substring(6, 8);
        } else if (mtDate.length() == 6) {
            // Format is YYMMDD
            year = "20" + mtDate.substring(0, 2);
            month = mtDate.substring(2, 4);
            day = mtDate.substring(4, 6);
        } else {
            throw new IllegalArgumentException("MT_To_MXDate: Invalid date format (" + mtDate + ")");
        }
        String fullDate = year + month + day;
        if (!fullDate.matches("\\d{8}")) {
            throw new IllegalArgumentException("MT_To_MXDate: Date contains non-numeric characters.");
        }
        return year + "-" + month + "-" + day;
    }

    public static ActiveOrHistoricCurrencyAndAmount MT_To_MXCurrencyAmount(String currency, String amount) {
        if (currency == null || amount == null) {
            return new ActiveOrHistoricCurrencyAndAmount(currency, null);
        }
        try {
            // Step 1: Replace comma with dot
            String cleanedAmount = replacePattern(amount, ",", ".");
            // Step 2: Trim leading and trailing zeros
            cleanedAmount = trimLeft(cleanedAmount, '0');
            cleanedAmount = trimRight(cleanedAmount, '0');
            // Step 3: Remove dot if it's the last character
            if (!cleanedAmount.isEmpty() && cleanedAmount.charAt(cleanedAmount.length() - 1) == '.') {
                cleanedAmount = deletePattern(cleanedAmount, ".");
            }
            return new ActiveOrHistoricCurrencyAndAmount(currency, cleanedAmount);
        } catch (Exception e) {
            System.out.println("Erreur MT_To_MXCurrencyAmount : " + e.getMessage());
            return new ActiveOrHistoricCurrencyAndAmount(currency, null);
        }
    }

    private static String replacePattern(String value, String target, String replacement) {
        return value.replace(target, replacement);
    }

    private static String trimLeft(String value, char ch) {
        int i = 0;
        while (i < value.length() && value.charAt(i) == ch) {
            i++;
        }
        return value.substring(i);
    }

    private static String trimRight(String value, char ch) {
        int i = value.length() - 1;
        while (i >= 0 && value.charAt(i) == ch) {
            i--;
        }
        return value.substring(0, i + 1);
    }

    private static String deletePattern(String value, String pattern) {
        return value.replace(pattern, "");
    }

    public static String convert13C(String input) {

        if (input == null || !input.startsWith("/"))
            return "";

        String[] parts = input.split("/", 3); // résultat : ["", "CODE", "value"]

        if (parts.length < 3)
            return "";

        String code = parts[1];

        String value = parts[2];

        switch (code) {

            case "SNDTIME":
            case "RNCTIME":

                return "0001-01-01T" + MT_To_MXTimeOffset(value);

            case "CLSTIME":
            case "TILTIME":
            case "FROTIME":
            case "REJTIME":

                return MT_To_MXTimeOffset(value);

            default:

                return ""; // ou logger une alerte

        }

    }

    public static String convert32Adate(String input) {

        // Exemple d'entrée : "240424EUR100000000000000"
        String date = input.substring(0, 6);
        String currency = input.substring(6, 9);
        String amount = input.substring(9);

        String v_mx_date = MT_To_MXDate(date);

        return v_mx_date;
    }

    public static String convert32Aamount_currency(String input) {

        // Exemple d'entrée : "240424EUR100000000000000"
        String date = input.substring(0, 6);
        String currency = input.substring(6, 9);
        String amount = input.substring(9);

        ActiveOrHistoricCurrencyAndAmount v_mx_currency_amount = MT_To_MXCurrencyAmount(currency, amount);

        return "<IntrBkSttlmAmt Ccy=\"" + v_mx_currency_amount.getCcy() + "\">" + v_mx_currency_amount.getAmount()
                + "</IntrBkSttlmAmt>";
    }

    public static String copyRJCT(String input) {
        return "RJCT";
    }

    public static String TR007(String field72) {

        if (field72 != null && !field72.isEmpty()) {
            return field72;
        } else {
            // Valeur par défaut si vide
            return "NOTPROVIDED";
        }
    }

    public static String TR008(String field72) {

        if (field72 != null && !field72.isEmpty()) {
            return field72;
        } else {
            // Valeur par défaut si vide
            return "NOTPROVIDED";
        }
    }

    private static final Map<String, String> mtToMxErrorCodeMap = Map.ofEntries(Map.entry("9901", "AC01"), // Compte
            // inconnu
            Map.entry("9902", "AC04"), // Compte fermé
            Map.entry("9903", "BE04"), // RIB erroné
            Map.entry("9904", "BE05"), // Format incorrect
            Map.entry("9905", "FF01"), // Fonds insuffisants
            Map.entry("9906", "FF02") // Limite dépassée
            // Ajoute d'autres correspondances ici si nécessaire
    );

    public static StatusReasonInformation12 MT_To_MXReject72(String field72) {

        StatusReasonInformation12 status = new StatusReasonInformation12();
        StatusReason6Choice reason = new StatusReason6Choice();
        status.setRsn(reason);
// Découpe en sous-champs logiques "/TAG/VALUE"
        List<String> pseudoLines = new ArrayList<>();
        Matcher m = Pattern.compile("(/[^/]+/[^/]+)").matcher(field72);
        while (m.find()) {
            pseudoLines.add(m.group(1));
        }
        logger.info("Nombre de lignes logiques trouvées : {}", pseudoLines.size());
        for (int i = 0; i < pseudoLines.size(); i++) {
            logger.info("Ligne logique {} : {}", i + 1, pseudoLines.get(i));
        }
        if (pseudoLines.size() < 2) {
            logger.warn("Champ 72 ne contient pas assez de lignes logiques.");
            return status;
        }
        String line2 = pseudoLines.get(1).trim();
        String line6 = ExtractLines(field72, "/TEXT/", "//");
        ;
        logger.info("line2: {}", line2);
        logger.info("line6: {}", line6);
        String mxReasonCodeOrProp = "";
        String additionalInfo = "";
        int maxLength;
        if (line2.startsWith("/XT99/")) {

            String[] parts = line2.split("/");
            logger.info("parts.length = {}", parts.length);
            for (int i = 0; i < parts.length; i++) {
                logger.info("parts[{}] = '{}'", i, parts[i]);
            }
            if (parts.length >= 4) {
                mxReasonCodeOrProp = parts[2];
                additionalInfo = parts[3];
                maxLength = 35 - 6 - mxReasonCodeOrProp.length() - 1;
            } else {
                logger.warn("line2 does not have enough parts for /XT99/");
                maxLength = 29;
            }
        } else {
            Matcher matcher = Pattern.compile("/([A-Z0-9]{2}[0-9]{2})/").matcher(line2);
            if (matcher.find()) {
                String mtReason = matcher.group(1);
                additionalInfo = line2.substring(matcher.end()).trim();
                mxReasonCodeOrProp = mtReason;
            }
            maxLength = 29;
        }
        if (!line6.isEmpty()) {
            if (line6.startsWith("/TEXT/")) {
                line6 = line6.substring(6);
            }
            if (!additionalInfo.isEmpty()) {
                additionalInfo = additionalInfo.length() < maxLength ? additionalInfo + " " + line6
                        : additionalInfo + line6;
            } else {
                additionalInfo = line6;
            }
        }
        if (!additionalInfo.isEmpty()) {
            if (additionalInfo.length() > 210) {
                additionalInfo = additionalInfo.substring(0, 209) + "+";
            }
            if (additionalInfo.length() > 105) {
                status.addAdditionalInformation(additionalInfo.substring(0, 105));
                status.addAdditionalInformation(additionalInfo.substring(105));
            } else {
                status.addAdditionalInformation(additionalInfo);
            }
        }
        if (!mxReasonCodeOrProp.isEmpty()) {
            List<String> status_codeList = Helper.ExternalStatusReason1CodeList.stream()
                    .map(ExternalStatusReason1Code::getStatusCode).collect(Collectors.toUnmodifiableList());
            if (mxReasonCodeOrProp.length() == 4 && withinList(mxReasonCodeOrProp, status_codeList)) {
                reason.setCd(mxReasonCodeOrProp);
            } else if (status_codeList.contains(mxReasonCodeOrProp)) {
                reason.setCd(mxReasonCodeOrProp);
            } else {
                reason.setPrtry(mxReasonCodeOrProp);
            }
        }
        logger.info(String.valueOf(status.getAddtlInf()));
        logger.info(String.valueOf(status.getRsn()));
        return status;
    }

    private static boolean withinList(String value, List<String> codeList) {
        return codeList.contains(value);
    }

    public static BranchAndFinancialInstitutionIdentification6 MT_To_MXBICFI(String mtBicfi) {
        if (mtBicfi == null || mtBicfi.isEmpty())
            return null;
        BranchAndFinancialInstitutionIdentification6 mxAgent = new BranchAndFinancialInstitutionIdentification6();
        FinancialInstitutionIdentification18 finInst = new FinancialInstitutionIdentification18();
        finInst.setBICFI(mtBicfi);
        mxAgent.setFinInstnId(finInst);
        return mxAgent;
    }

    public static BranchAndFinancialInstitutionIdentification6 MT_To_MXClearingIdentifier(String MTPartyIdentifier) {
        BranchAndFinancialInstitutionIdentification6 ans = new BranchAndFinancialInstitutionIdentification6();
        String MTClearingSystem = "";
        String MTClearingCode = "";
        if (MTPartyIdentifier.substring(0, 6).startsWith("//RT//")) {
            MTClearingSystem = MTPartyIdentifier.substring(6, 11);
            MTClearingCode = MTPartyIdentifier.substring(11);
        } else {
            MTClearingSystem = MTPartyIdentifier.substring(2, 7);
            MTClearingCode = MTPartyIdentifier.substring(7);
        }

//        should be replaced with WithinList(MTClearingSystem, ExternalClearingSystemIdentification1Code)

        List<String> ExternalClearingSystemIdentification1Codes = Helper.ExternalClearingSystemIdentification1CodeList
                .stream().map(ExternalClearingSystemIdentification1Code::getCodeValue)
                .collect(Collectors.toUnmodifiableList());
        System.out.println("the size is " + ExternalClearingSystemIdentification1Codes.size()
                + " the value of MTClearingSystem " + MTClearingSystem + " code is " + MTClearingCode);
        if (ExtractPattern(MTClearingSystem, "[A-Z]{5}") != "" && MTClearingCode.length() > 0
                && withinList(MTClearingSystem, ExternalClearingSystemIdentification1Codes)) {
            ClearingSystemMemberIdentification2 csi = new ClearingSystemMemberIdentification2();
            ClearingSystemIdentification2Choice csiChoice = new ClearingSystemIdentification2Choice();
            csiChoice.setCd(MTClearingSystem);
//            csiChoice.setPrtry(MTClearingCode);
            csi.setClrSysId(csiChoice);
            csi.setMmbId(MTClearingCode);
            FinancialInstitutionIdentification18 temp = new FinancialInstitutionIdentification18();
            temp.setClrSysMmbId(csi);
            ans.setFinInstnId(temp);
            return ans;
        }

        if (MTPartyIdentifier.substring(0, 6).startsWith("//RT//")) {
            MTClearingSystem = MTPartyIdentifier.substring(6, 8);
            MTClearingCode = MTPartyIdentifier.substring(8);
        } else {
            MTClearingSystem = MTPartyIdentifier.substring(2, 4);
            MTClearingCode = MTPartyIdentifier.substring(4);
        }
//        should i replace it with WithinList(MTClearingSystem, MTClearingSystemList)
//     List<String> MTClearingSystemList = Helper.getCLEARINGSYSTEMCODEList().stream()
//           .map(CLEARINGSYSTEMCODE::getMTCLEARINGSYSTEMLIST).collect(Collectors.toUnmodifiableList());

        List<CLEARINGSYSTEMCODE> clearingsystemcodes = Helper.CLEARINGSYSTEMCODEList;
        boolean existInList = false;
        for (int i = 0; i < clearingsystemcodes.size(); i++) {
            if (clearingsystemcodes.get(i).getMTCLEARINGSYSTEMLIST().equals(MTClearingSystem)) {
                existInList = true;
                break;
            }
        }
//     for (String val : MTClearingSystemList)
//        System.out.println("xxxx " + val);
//     System.out.println("the list contains " + MTClearingSystemList.size() + " the mt clearing system is "
//           + MTClearingSystem + " mt clearing code is " + MTClearingCode);
        if (MTClearingCode.length() > 0 && existInList) {
            System.out.println("it exists");
            if (MTClearingSystem.equals("SW") && MTClearingCode.length() > 5) {
                MTClearingSystem = "CHSIC";
            } else if (MTClearingSystem.equals("SW")) {
                MTClearingSystem = "CHBCC";
            } else {

                String MTClearingSystemFinal = MTClearingSystem;

                MTClearingSystem = Helper.CLEARINGSYSTEMCODEList.stream()
                        .filter(x -> x.getMTCLEARINGSYSTEMLIST().equals(MTClearingSystemFinal))
                        .map(CLEARINGSYSTEMCODE::getMXCLEARING_SYSTEMLIST).collect(Collectors.toUnmodifiableList())
                        .get(0);
            }

            ClearingSystemMemberIdentification2 csi = new ClearingSystemMemberIdentification2();
            ClearingSystemIdentification2Choice csiChoice = new ClearingSystemIdentification2Choice();
            csiChoice.setCd(MTClearingSystem);
//            csiChoice.setPrtry(MTClearingCode);
            csi.setClrSysId(csiChoice);
            csi.setMmbId(MTClearingCode);
            FinancialInstitutionIdentification18 temp = new FinancialInstitutionIdentification18();
            temp.setClrSysMmbId(csi);
            ans.setFinInstnId(temp);
            return ans;
        }
        return null;
    }

    public static CashAccount38 MT_To_MXFinancialInstitutionAccount(String p_MTPartyIdentifier) {
        String v_Account = null;
        boolean v_CUIDIndicator = false;
        CashAccount38 v_CashAccount38 = new CashAccount38();
//        v_CashAccount38.setId(new AccountIdentification4Choice());

        if (p_MTPartyIdentifier != null && p_MTPartyIdentifier.startsWith("//CH")) {
            v_Account = p_MTPartyIdentifier.substring(4);
            v_CUIDIndicator = true;
        } else if (p_MTPartyIdentifier != null
                && (p_MTPartyIdentifier.startsWith("/C/") || p_MTPartyIdentifier.startsWith("/D/"))) {
            v_Account = p_MTPartyIdentifier.substring(3);
        } else if (p_MTPartyIdentifier != null
                && (p_MTPartyIdentifier.startsWith("/C") || p_MTPartyIdentifier.startsWith("/D"))
                && p_MTPartyIdentifier.length() == 2) {
// case where only the debit/credit indicator is used without account identification.
            v_Account = "";
// T11008 -- Consider logging or raising an exception
// Log.warning("Only debit/credit indicator found without account identification.");
        } else {
            v_Account = p_MTPartyIdentifier.substring(1);
        }

// Populate MX Account
        if (v_Account.length() > 0) {
            AccountIdentification4Choice acc = new AccountIdentification4Choice();
            if (true) {
// if (IsIBAN(v_Account)) {
// Assuming AccountIdentification4Choice has a field to hold the IBAN string directly

                acc.setIban(v_Account);
                v_CashAccount38.setId(acc); // Assuming a setIban(String iban) method exists
            } else {
                GenericAccountIdentification1 generic = new GenericAccountIdentification1();
                generic.setId(v_Account);
                if (v_CUIDIndicator) {
                    AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
                    scheme.setCd("CUID");
                    generic.setSchmeNm(scheme);
                }
                acc.setOthr(generic);
                v_CashAccount38.setId(acc);
            }
        }

        return v_CashAccount38;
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

    public static BranchAndFinancialInstitutionIdentification6 MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
            String MTNameAndAddress) {
        String[] parts = MTNameAndAddress.split("\n");
        FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
        BranchAndFinancialInstitutionIdentification6 ans = new BranchAndFinancialInstitutionIdentification6();
        PostalAddress24 pstlAdr = new PostalAddress24();
        if (parts.length >= 4) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1], parts[2], parts[3]));
        } else if (parts.length >= 3) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1], parts[2]));
        } else if (parts.length >= 2) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1]));
        }

        if (pstlAdr.getAdrLine().size() == 0) {
            pstlAdr.setAdrLine(Arrays.asList("NOTPROVIDED"));
        }
        fin.setPstlAdr(pstlAdr);
        fin.setNm(parts[0]);
        ans.setFinInstnId(fin);
        return ans;
    }

    public static CashAccount38 MT_To_MXPartyAccount(String mtAccount) {
        CashAccount38 account = new CashAccount38();
        AccountIdentification4Choice accountId = new AccountIdentification4Choice();
        if (mtAccount.startsWith("//CH")) {
            String cuid = mtAccount.substring(4); // Skip "//CH"
            if (!cuid.isEmpty()) {
                GenericAccountIdentification1 other = new GenericAccountIdentification1();
                other.setId(cuid); // Scheme = CUID
                AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
                scheme.setCd("CUID");
                other.setSchmeNm(scheme);
                accountId.setOthr(other);
                account.setId(accountId);
            }
        } else {
            String cleaned = mtAccount.startsWith("/") ? mtAccount.substring(1) : mtAccount;
            if (!cleaned.isEmpty()) {
//              if (IsIBAN(cleaned)) {
                if (true) {
                    accountId.setIban(cleaned);
                    account.setId(accountId);
                } else {
                    if (cleaned.startsWith("/")) {
                        cleaned = "." + cleaned.substring(1); // Warn: starts with slash
                    }
                    GenericAccountIdentification1 other = new GenericAccountIdentification1();
                    other.setId(cleaned);
                    accountId.setOthr(other);
                    account.setId(accountId);
                }
            }
        }
        return account;
    }

    public static PartyIdentification135 MT_To_MXFATFIdentification(String mtPartyIdentifier, List<String> mtNameAndAddress) {
        PartyIdentification135 party = new PartyIdentification135();
        PersonIdentification13 privateId = new PersonIdentification13();
        OrganisationIdentification29 orgId = new OrganisationIdentification29();

        ArrayList<GenericPersonIdentification1> othrPrivList = new ArrayList<>();
        ArrayList<GenericOrganisationIdentification1> othrOrgList = new ArrayList<>();

        PersonIdentificationSchemeName1Choice schemeNamePriv = new PersonIdentificationSchemeName1Choice();
        OrganisationIdentificationSchemeName1Choice schemeNameOrg = new OrganisationIdentificationSchemeName1Choice();
        Party38Choice partyChoice = new Party38Choice();
        List<String> code_valueList = Helper.ExternalOrganisationIdentification1CodeList.stream().map(ExternalOrganisationIdentification1Code::getCodeValue).toList();

        String mtCode8 = extractLineStartingWith(mtNameAndAddress, "8/");

        boolean flagOrgId = false;
        boolean flagPrivId = false;

        // Process full identifier
        String mtFullId = mtPartyIdentifier;
        if (mtPartyIdentifier.length() == 35 && mtCode8 != null) {
            mtFullId += mtCode8.substring(2);  // Append code after "8/"
        }

        String mtFATFCode = mtFullId.substring(0, 4);
        String mtFATFId = mtFullId.substring(5);

        String mtCountry = "";
        String mtIssuer = "";
        String mtId = "";
        String mxOrgSchemeCode = "";
        String mxPrivSchemeCode = "";

        // Handle CUST, EMPL, DRLC codes
        if (Arrays.asList("CUST", "EMPL", "DRLC").contains(mtFATFCode)) {
            mtCountry = mtFATFId.substring(0, 2);
            String rest = mtFATFId.substring(3); // Skip country + slash

            if (rest.contains("/")) {
                String[] parts = rest.split("/", 2);
                mtIssuer = parts[0];
                mtId = parts.length > 1 && !parts[1].isEmpty() ? parts[1] : "NOTPROVIDED";

                if ("CUST".equals(mtFATFCode)) {
                    String codeNamePrefix = mtIssuer.substring(0, 4);
                    if (
                            !Arrays.asList("CUST", "TXID", "EMPL").contains(codeNamePrefix) && withinList(codeNamePrefix, code_valueList)) {
                        mxOrgSchemeCode = codeNamePrefix;
                        mtIssuer = mtIssuer.length() > 5 ? mtIssuer.substring(5) : "";
                        flagOrgId = true;
                    } else if (
                            !Arrays.asList("CUST", "TXID", "EMPL", "ARNU", "CCPT", "DRLC", "NIDN", "SOSE").contains(codeNamePrefix) && withinList(codeNamePrefix, code_valueList)) {
                        mxPrivSchemeCode = codeNamePrefix;
                        mtIssuer = mtIssuer.length() > 5 ? mtIssuer.substring(5) : "";
                        flagPrivId = true;
                    }
                }
            } else {
                mtId = rest.isEmpty() ? "NOTPROVIDED" : rest;
            }

            if (mtId.length() > 35) {
                mtId = mtId.substring(0, 34) + "+";
            }

        } else {
            // Default Processing for Other Codes
            mtCountry = mtFATFId.substring(0, 2);
            mtId = mtFATFId.length() > 3 ? mtFATFId.substring(3) : "NOTPROVIDED";

            if (mtId.length() > 35) {
                mtId = mtId.substring(0, 34) + "+";
            }
        }

        // === Build Output Structure ===
        if ("CUST".equals(mtFATFCode)) {
            if (!flagOrgId && !flagPrivId) {
                GenericPersonIdentification1 priv = new GenericPersonIdentification1();
                priv.setId(mtId);
                schemeNamePriv.setCd("CUST");
                priv.setSchmeNm(schemeNamePriv);
                priv.setIssr(mtIssuer.isEmpty() ? mtCountry : mtCountry + "/" + mtIssuer);
                othrPrivList.add(priv);

                privateId.setOthr(othrPrivList);
                partyChoice.setPrvtId(privateId);
                party.setId(partyChoice);

            } else if (flagOrgId) {
                GenericOrganisationIdentification1 org = new GenericOrganisationIdentification1();
                org.setId(mtId);
                schemeNameOrg.setCd(mxOrgSchemeCode);
                org.setSchmeNm(schemeNameOrg);
                org.setIssr(mtIssuer.isEmpty() ? mtCountry : mtCountry + "/" + mtIssuer);
                othrOrgList.add(org);
                orgId.setOthr(othrOrgList);
                partyChoice.setOrgId(orgId);
                party.setId(partyChoice);

            } else if (flagPrivId) {
                GenericPersonIdentification1 priv = new GenericPersonIdentification1();
                priv.setId(mtId);
                schemeNamePriv.setCd(mxPrivSchemeCode);
                priv.setSchmeNm(schemeNamePriv);
                priv.setIssr(mtIssuer.isEmpty() ? mtCountry : mtCountry + "/" + mtIssuer);
                othrPrivList.add(priv);
                privateId.setOthr(othrPrivList);
                partyChoice.setPrvtId(privateId);
                party.setId(partyChoice);
            }
        } else if (Arrays.asList("ARNU", "CCPT", "DRLC", "EMPL", "NIDN", "SOSE", "TXID").contains(mtFATFCode)) {
            GenericPersonIdentification1 priv = new GenericPersonIdentification1();
            priv.setId(mtId);
            schemeNamePriv.setCd(mtFATFCode);
            priv.setSchmeNm(schemeNamePriv);
            priv.setIssr(mtIssuer.isEmpty() ? mtCountry : mtCountry + "/" + mtIssuer);
            othrPrivList.add(priv);

            privateId.setOthr(othrPrivList);
            partyChoice.setPrvtId(privateId);
            party.setId(partyChoice);
        }
        return party;
    }


    public static PartyIdentification135 MT_To_MXFATFNameAndAddress(String mtField) {
        PartyIdentification135 party = new PartyIdentification135();
        PersonIdentification13 personId = new PersonIdentification13();
        List<GenericPersonIdentification1> othrList = new ArrayList<>();

        String[] lines = mtField.split("\\r?\\n");

        // Traitement de la ligne d'en-tête :50F:ARNU/BE/12598766233
        if (lines.length > 0 && lines[0].startsWith(":50F:")) {
            String header = lines[0].substring(5); // supprime ":50F:"
            String[] parts = header.split("/", 3);
            if (parts.length == 3) {
                GenericPersonIdentification1 arnu = new GenericPersonIdentification1();
                arnu.setId(parts[2]);
                PersonIdentificationSchemeName1Choice schme = new PersonIdentificationSchemeName1Choice();
                schme.setCd(parts[0]);
                arnu.setSchmeNm(schme);
                arnu.setIssr(parts[1]);
                othrList.add(arnu);
            }
        }

        // Map des lignes 1/, 6/, etc.
        Map<String, String> linesMap = new HashMap<>();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            int slashIndex = line.indexOf('/');
            if (slashIndex > 0) {
                String key = line.substring(0, slashIndex).trim();
                String value = line.substring(slashIndex + 1).trim();
                linesMap.put(key, value);
            }
        }

        // Ligne 1 — Nom
        String name = linesMap.get("1");
        if (name != null) {
            party.setNm(name);
        }

        // Ligne 2 et 3 — Adresse postale libre
        List<String> adrLines = new ArrayList<>();
        if (linesMap.containsKey("2")) {
            adrLines.add("2/" + linesMap.get("2"));
        }
        if (linesMap.containsKey("3")) {
            adrLines.add("3/" + linesMap.get("3"));
        }
        if (!adrLines.isEmpty()) {
            PostalAddress24 adr = new PostalAddress24();
            adr.setAdrLine(adrLines);
            party.setPstlAdr(adr);
        }

        // Ligne 4 : date de naissance AAAAMMJJ à convertir en AAAA-MM-JJ
        if (linesMap.containsKey("4")) {
            String birthDateRaw = linesMap.get("4");
            if (birthDateRaw.length() == 8) {
                String birthDateFormatted = birthDateRaw.substring(0, 4) + "-" + birthDateRaw.substring(4, 6) + "-" + birthDateRaw.substring(6, 8);
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date birthDate = sdf.parse(birthDateFormatted);
                    DateAndPlaceOfBirth1 dob = new DateAndPlaceOfBirth1();
                    dob.setBirthDt(birthDate);

                    if (linesMap.containsKey("5")) {
                        String[] parts = linesMap.get("5").split("/", 2);
                        if (parts.length == 2) {
                            dob.setCtryOfBirth(parts[0]);
                            dob.setCityOfBirth(parts[1]);
                        }
                    }
                    personId.setDtAndPlcOfBirth(dob);
                } catch (ParseException e) {
                    e.printStackTrace(); // Gérer l'erreur de parsing si besoin
                }
            }
        }

        // Gestion de la ligne 6 avec possibilité de concaténer ligne 7 et 8
        boolean line7UsedInLine6 = false;
        if (linesMap.containsKey("6")) {
            String line6 = linesMap.get("6");
            String[] parts = line6.split("/", 4);
            if (parts.length == 3) {
                String countryCode = parts[0].trim(); // BE
                String schemeCode = parts[1].trim(); // FvW
                String id = parts[2].trim(); // ABC1234567

                // Vérifier si ligne 7 existe et n'a pas de slash => continuation
                if (linesMap.containsKey("7") && !linesMap.get("7").contains("/")) {
                    id += linesMap.get("7").trim();
                    line7UsedInLine6 = true;
                }
                // Ajouter ligne 8 si présente (toujours concaténée)
                if (linesMap.containsKey("8")) {
                    id += linesMap.get("8").trim();
                }

                GenericPersonIdentification1 cust = new GenericPersonIdentification1();
                cust.setId(id);
                PersonIdentificationSchemeName1Choice schme = new PersonIdentificationSchemeName1Choice();
                schme.setCd("CUST"); // code fixe CUST
                cust.setSchmeNm(schme);
                cust.setIssr(countryCode + "/" + schemeCode);
                othrList.add(cust);
            }
        }

        // Ligne 7 — identification NIDN (seulement si non utilisée par la ligne 6)
        if (linesMap.containsKey("7") && !line7UsedInLine6) {
            String line7 = linesMap.get("7");
            String[] parts = line7.split("/", 2);
            if (parts.length == 2) {
                GenericPersonIdentification1 othr = new GenericPersonIdentification1();
                othr.setId(parts[1]);
                PersonIdentificationSchemeName1Choice schme = new PersonIdentificationSchemeName1Choice();
                schme.setCd("NIDN");
                othr.setSchmeNm(schme);
                othr.setIssr(parts[0]);
                othrList.add(othr);
            }
        }

        // Ligne 8 est déjà prise en compte dans la ligne 6 si applicable, pas d'ajout supplémentaire ici
        personId.setOthr(new ArrayList<>(othrList));
        Party38Choice partyIdChoice = new Party38Choice();
        partyIdChoice.setPrvtId(personId);
        party.setId(partyIdChoice);
        return party;
    }

    public static PartyIdentification135 MT_To_MXPartyNameAndAddress(String MTNameAndAddress) {
        String[] parts = MTNameAndAddress.split("\n");
        PostalAddress24 pstlAdr = new PostalAddress24();
        if (parts.length >= 4) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1], parts[2], parts[3]));
        } else if (parts.length >= 3) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1], parts[2]));
        } else if (parts.length >= 2) {
            pstlAdr.setAdrLine(Arrays.asList(parts[1]));
        }

        if (pstlAdr.getAdrLine().size() == 0) {
            pstlAdr.setAdrLine(Arrays.asList("NOTPROVIDED"));
        }
        PartyIdentification135 ans = new PartyIdentification135();
        ans.setNm(parts[0]);
        ans.setPstlAdr(pstlAdr);
        return ans;
    }

    public static boolean isMTClearingSystemCodeInList(String mtPartyIdentifier) {
        if (mtPartyIdentifier == null || mtPartyIdentifier.isEmpty()) {
            return false; // Handle null or empty input
        }

        String mtClearingSystem = "";
        String mtClearingCode = "";

        // Cas spécial: 5 char ISO dans MT
        if (mtPartyIdentifier.startsWith("//RT//")) {
            if (mtPartyIdentifier.length() >= 12) {
                mtClearingSystem = mtPartyIdentifier.substring(6, 11);
                mtClearingCode = mtPartyIdentifier.substring(11);
            } else if (mtPartyIdentifier.length() > 6) {
                mtClearingSystem = mtPartyIdentifier.substring(6);
            }

//            "ExternalClearingSystemIdentification1Code"
            List<String> ExternalClearingSystemIdentification1Codes = Helper.ExternalClearingSystemIdentification1CodeList
                    .stream().map(ExternalClearingSystemIdentification1Code::getCodeValue)
                    .collect(Collectors.toUnmodifiableList());
            if (mtClearingSystem.matches("[A-Z]{5}") && mtClearingCode.length() > 0
                    && withinList(mtClearingSystem, ExternalClearingSystemIdentification1Codes)) { // Corrected usage
                return true;
            }
        }

        // Cas classique: 2 char ISO
        if (mtPartyIdentifier.startsWith("//RT//")) {
            if (mtPartyIdentifier.length() >= 9) {
                mtClearingSystem = mtPartyIdentifier.substring(6, 8);
                mtClearingCode = mtPartyIdentifier.substring(8);
            } else if (mtPartyIdentifier.length() > 6) {
                mtClearingSystem = mtPartyIdentifier.substring(6);
            }
        } else {
            if (mtPartyIdentifier.length() >= 5) {
                mtClearingSystem = mtPartyIdentifier.substring(2, 4);
                mtClearingCode = mtPartyIdentifier.substring(4);
            } else if (mtPartyIdentifier.length() > 2) {
                mtClearingSystem = mtPartyIdentifier.substring(2);
            }
        }

//        "MTClearingSystemList"
        List<String> MTClearingSystemList = Helper.CLEARINGSYSTEMCODEList.stream()
                .map(CLEARINGSYSTEMCODE::getMTCLEARINGSYSTEMLIST).collect(Collectors.toUnmodifiableList());
        if (mtClearingSystem.length() > 0 && mtClearingCode.length() > 0
                && withinList(mtClearingSystem, MTClearingSystemList)) {
            return true;
        }

        return false;
    }

    public static BranchAndFinancialInstitutionIdentification6 MT_To_MXClearingSystemToNameAndAddressLine(
            String MTPartyIdentifier) {
        String MTClearingSystemMemberIdentificationString = "";
        BranchAndFinancialInstitutionIdentification6 MXParty = null;
        if (MTPartyIdentifier.substring(0, 6).startsWith("//RT//")) {
            MTClearingSystemMemberIdentificationString = MTPartyIdentifier.substring(6);
        } else {
            MTClearingSystemMemberIdentificationString = MTPartyIdentifier.substring(2);
        }
        if (MTClearingSystemMemberIdentificationString.length() > 0
                && !MTClearingSystemMemberIdentificationString.equals("RT")) {
            MXParty = new BranchAndFinancialInstitutionIdentification6();
            FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
            fin.setNm("//" + MTClearingSystemMemberIdentificationString);
            PostalAddress24 adrLine = new PostalAddress24();
            adrLine.setAdrLine(Arrays.asList("//" + MTClearingSystemMemberIdentificationString));
            fin.setPstlAdr(adrLine);
            MXParty.setFinInstnId(fin);
        } else {
            MXParty = new BranchAndFinancialInstitutionIdentification6();
            FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
            fin.setNm("NOTPROVIDED");
            PostalAddress24 adrLine = new PostalAddress24();
            adrLine.setAdrLine(Arrays.asList("NOTPROVIDED"));
            fin.setPstlAdr(adrLine);
        }
        return MXParty;
    }

    public static String MT_To_MXRate(String mtRate) {

        if (mtRate == null)
            return null;

        try {

            // Replace comma with decimal point

            String rate = replacePattern(mtRate, ",", ".");

            // Trim leading zeros

            rate = trimLeft(rate, '0');

            // If there's a decimal point, trim trailing zeros

            if (rate.contains(".")) {

                rate = trimRight(rate, '0');

                // Case: ends with ".", e.g., "1."

                if (rate.endsWith(".")) {

                    rate = rate + "0";

                }

                // Case: starts with ".", e.g., ".1245"

                if (rate.startsWith(".")) {

                    rate = "0" + rate;

                }

            }

            return rate;

        } catch (Exception e) {

            System.out.println("Erreur MT_To_MXRate : " + e.getMessage());

            return null;

        }

    }

    public static String MT70ROC_To_MX35Text(String mt70) {
        // Combine all lines of MT70 into a single string
        String mt70SingleLine = mt70.replace("\r\n", "").replace("\n", "");
        String rocValue = null;

        int rocIndex = mt70SingleLine.indexOf("/ROC/");
        if (rocIndex != -1) {
            int start = rocIndex + 5; // Length of "/ROC/" is 5
            int end = mt70SingleLine.length();
            int nextCodeIndex = mt70SingleLine.indexOf("///", start);

            if (nextCodeIndex != -1) {
                rocValue = mt70SingleLine.substring(start, nextCodeIndex);
            } else {
                rocValue = mt70SingleLine.substring(start);
            }

            if (rocValue.length() > 35) {
                return rocValue.substring(0, 34) + "+";
            } else {
                return rocValue;
            }
        } else {
            return ""; // Or handle the case where /ROC/ is not found differently
        }
    }

    public static void MT72INS_To_MXAgent(String mt72Text,
                                          List<BranchAndFinancialInstitutionIdentification6> mxAgents) {
        String fullText = mt72Text.replace("//", " ").replace("\r\n", "\n");

        Pattern pattern = Pattern.compile("/INS/(.*?)(?=(/INS/|$))");
        Matcher matcher = pattern.matcher(fullText);
        int agentCount = 0;

        while (matcher.find()) {
            String insValue = matcher.group(1).trim();
            agentCount++;
            BranchAndFinancialInstitutionIdentification6 agent = null;

//            if (isBIC(insValue)) {
            if (isBIC(insValue)) {
                agent = new BranchAndFinancialInstitutionIdentification6();
                FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();
                finInstnId.setBICFI(insValue);
                agent.setFinInstnId(finInstnId);
            } else if (!insValue.isEmpty()) {
                String agentName = insValue;
                if (agentName.length() > 140) {
                    agentName = agentName.substring(0, 139) + "+";
                }
                agent = new BranchAndFinancialInstitutionIdentification6();
                FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();
                finInstnId.setNm(agentName);
                finInstnId.setPstlAdr(new PostalAddress24("NOTPROVIDED", null, null, null, null, null, null, null, null,
                        null, null, null, null, null, null));
                agent.setFinInstnId(finInstnId);
            }

            if (agentCount <= 3 && agent != null) {
                mxAgents.add(agent);
            }
        }

        if (agentCount > 3) {
            System.out.println("Warning: More than 3 /INS/ occurrences in field 72, extra ignored.");
        }
    }

    public static String MT_To_MxDate(String mtDate) {
        if (mtDate == null)
            return null;
        String year;
        String month;
        String day;
        if (mtDate.length() == 8) {
            // Format is YYYYMMDD
            year = mtDate.substring(0, 4);
            month = mtDate.substring(4, 6);
            day = mtDate.substring(6, 8);
        } else if (mtDate.length() == 6) {
            // Format is YYMMDD
            year = "20" + mtDate.substring(0, 2);
            month = mtDate.substring(2, 4);
            day = mtDate.substring(4, 6);
        } else {
            throw new IllegalArgumentException("MT_To_MXDate: Invalid date format (" + mtDate + ")");
        }
        String fullDate = year + month + day;
        if (!fullDate.matches("\\d{8}")) {
            throw new IllegalArgumentException("MT_To_MXDate: Date contains non-numeric characters.");
        }
        return year + "-" + month + "-" + day;
    }

    public static PartyIdentification135 MT_To_MXPartyNameAndStructuredAddress(String mtNameAndAddress) {
        PartyIdentification135 mxParty = new PartyIdentification135();
        Party38Choice party38Choice = new Party38Choice();
        mxParty.setId(party38Choice);

        String mxName = null;
        List<String> mxAddress = new ArrayList<>();
        String mxLEI = null;
        int addressIndex = 0;

        String[] lines = mtNameAndAddress != null ? mtNameAndAddress.split("\n") : new String[0];

        for (String line : lines) {
            if (line != null && line.length() >= 3 && line.charAt(1) == '/') {
                String prefix = line.substring(0, 2);
                String information = line.substring(2);

                switch (prefix) {
                    case "1/":
                        if (mxName == null) {
                            mxName = information;
                        } else {
                            mxName += " " + information;
                        }
                        break;
                    case "2/":
                        if (addressIndex < 3) {
                            mxAddress.add(information);
                            addressIndex++;
                        }
                        break;
                    case "3/":
                        if (information.length() >= 10 && information.substring(0, 8).matches("^[A-Z]{2}/LEIC/")) {
                            String potentialLEI = information.substring(9);
                            if (potentialLEI.matches("^[A-Z0-9]{18}[0-9]{2}$")) {
                                mxLEI = potentialLEI;
                                OrganisationIdentification29 orgId = new OrganisationIdentification29();
//                                ArrayList<GenericOrganisationIdentification1> Othr = new ArrayList<>();
//                                GenericOrganisationIdentification1 genericOrgId = new GenericOrganisationIdentification1();
//                                genericOrgId.setId(mxLEI);
                                orgId.setLEI(mxLEI);
//                                genericOrgId.setSchmeNm(new OrganisationIdentificationSchemeName1Choice("LEI", line));
//                                Othr.add(genericOrgId);
//                                orgId.setOthr(Othr);
//                                mxParty.getId().setOrgId(orgId);
                                mxParty.getId().setOrgId(orgId);
                            } else {
                                if (addressIndex < 3) {
                                    mxAddress.add(information);
                                    addressIndex++;
                                }
                            }
                        } else {
                            if (addressIndex < 3) {
                                mxAddress.add(information);
                                addressIndex++;
                            }
                        }
                        break;
                }
            }
        }

        if (mxName != null) {
            mxParty.setNm(mxName.trim().substring(0, Math.min(mxName.trim().length(), 140)));
        }

        if (!mxAddress.isEmpty()) {
            PostalAddress24 postalAddress = new PostalAddress24();
            postalAddress.setAdrLine(mxAddress);
            mxParty.setPstlAdr(postalAddress);
        }
        return mxParty;
    }

    public static void convertTag53D_202(String element, List<ConversionResult> results,
                                         List<ScMappingMtToMx> mappings) {
        String partyIdentifier = element.split("\n")[0].substring(5);
        if (!partyIdentifier.startsWith("/"))
            partyIdentifier = "";
        ConversionResult temp = new ConversionResult();
        if (!partyIdentifier.isEmpty() && isAccount(partyIdentifier)) {
            ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
            if (partyIdentifier.startsWith("/C")) {
                temp = new ConversionResult(val.getMxPath(), "INGA", val.getNiveau());
                results.add(temp);
            } else {
                temp = new ConversionResult(val.getMxPath(), "INDA", val.getNiveau());
                results.add(temp);
            }
            CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
            writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "");
        }
    }

    public static void convertTag53BSttlmAcct(String element, List<ConversionResult> results,
                                              List<ScMappingMtToMx> mappings) {
        String partyIdentifier = element.split("\n")[0].substring(5);
        if (!partyIdentifier.startsWith("/")) {
            partyIdentifier = "";
        }
        ConversionResult temp = new ConversionResult();
        ScMappingMtToMx val = getMappingByAttributeAndTag("SttlmMtd", mappings, "53B");
        if (!partyIdentifier.isEmpty() && isAccount(partyIdentifier)) {
            if (partyIdentifier.startsWith("/C")) {
                temp = new ConversionResult(val.getMxPath(), "INGA", val.getNiveau());
            } else {
                temp = new ConversionResult(val.getMxPath(), "INDA", val.getNiveau());
            }

            results.add(temp);
            CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);

            writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53B");
        } else {
            temp = new ConversionResult(val.getMxPath(), "INDA", val.getNiveau());
            results.add(temp);
        }
    }

    public static void writeMT_To_MXFinancialInstitutionAccount(CashAccount38 data, List<ConversionResult> results,
                                                                List<ScMappingMtToMx> mappings, String tag) {
        ConversionResult ans = new ConversionResult();
        if (data.getId().getOthr() != null) {
            ScMappingMtToMx val;
            val = getMappingByAttributeAndTag("AccountOthr", mappings, tag);
            ans = new ConversionResult(val.getMxPath(), data.getId().getOthr().getId(), val.getNiveau());
        } else {
            ScMappingMtToMx val = getMappingByAttributeAndTag("AccountIBAN", mappings, tag);
            ans = new ConversionResult(val.getMxPath(), data.getId().getIban(), val.getNiveau());
        }

        results.add(ans);
        if (data.getId() != null && data.getId().getOthr() != null && data.getId().getOthr().getSchmeNm() != null) {
            ScMappingMtToMx val = getMapping("schmeNmCd", mappings);
            ans = new ConversionResult(val.getMxPath(), data.getId().getOthr().getSchmeNm().getCd(), val.getNiveau());
            results.add(ans);
        }
    }

    public static void convertTag53A(String element, String TempSender, String TempReceiver,
                                     List<ConversionResult> results, List<ScMappingMtToMx> mappings, String msgType) {
        String partyIdentifier = element.split("\n")[0].substring(5);
        String BIC = "";


        if (partyIdentifier.startsWith("/")) {
            if (element.split("\n").length > 1)
                BIC = element.split("\n")[1];
        } else {
            BIC = partyIdentifier;
            partyIdentifier = "";
        }
        String IdentifierCode = BIC;
        ConversionResult temp = new ConversionResult();
        ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
        if (!partyIdentifier.isEmpty() && isAccount(partyIdentifier)) {
            if (partyIdentifier.startsWith("/C")) {
                temp = new ConversionResult(val.getMxPath(), "INGA", val.getNiveau());

            } else {
                temp = new ConversionResult(val.getMxPath(), "INDA", val.getNiveau());
            }

            results.add(temp);
            if (!partyIdentifier.isEmpty()) {
                CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
                writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
            }
//            verify with haithem we should have this path in mapping "Document/GrpHdr/SttlmInf/InstrForNxtAgt/InstrInf"
            val = getMapping("InstrInf", mappings);
            temp = new ConversionResult(val.getMxPath(), "/FIN53/" + BIC, val.getNiveau());
            results.add(temp);
        } else {
            if (IdentifierCode.substring(0, 6).equals(TempSender.substring(0, 6))
                    || IdentifierCode.substring(0, 6).equals(TempReceiver.substring(0, 6))) {
                val = getMapping("SttlmMtd", mappings);
                temp = new ConversionResult(val.getMxPath(), "INDA", val.getNiveau());
                results.add(temp);

                val = getMapping("InstrInf", mappings);
                temp = new ConversionResult(val.getMxPath(), "/FIN53/" + BIC, val.getNiveau());

                results.add(temp);

            } else {
                if (msgType.equals("103")) {
                    val = getMapping("SttlmMtd", mappings);
                    temp = new ConversionResult(val.getMxPath(), "COVE", val.getNiveau());
                    results.add(temp);
//                sttlmMtd.setTextContent("COVE");
                    if (!partyIdentifier.isEmpty()) {
                        convertTag53ARmbrsmntAgt(partyIdentifier, results, mappings);
                        val = getMapping("Bic", mappings);
                        temp = new ConversionResult(val.getMxPath(), BIC, val.getNiveau());
                        results.add(temp);
                    }
                }
            }
        }

    }

    public static void convertTag53ARmbrsmntAgt(String partyIdentifier, List<ConversionResult> results,
                                                List<ScMappingMtToMx> mappings) {
        if (!partyIdentifier.isEmpty() && (!partyIdentifier.startsWith("//") || !partyIdentifier.endsWith("//CH"))) {
            BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
            writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
//            Element RmbrsmntAgt = document.createElement("InstgRmbrsmntAgt");
//            RmbrsmntAgt.appendChild(Fi);
//            return RmbrsmntAgt;
        }
//        return null;
    }

    public static void writeMXClearingIdentifier(ClearingSystemMemberIdentification2 data,
                                                 List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        ScMappingMtToMx val = getMapping("ClrSysMmbIdCD", mappings);
        ConversionResult ans = new ConversionResult(val.getMxPath(), data.getClrSysId().getCd(), val.getNiveau());

        results.add(ans);
        val = getMapping("ClrSysMmbIdMmbId", mappings);
        ans = new ConversionResult(val.getMxPath(), data.getMmbId(), val.getNiveau());

        results.add(ans);
    }


    public static void convertTag53DInstgRmbrsmntAgt(String partyIdentifier, List<ConversionResult> results,
                                                     List<ScMappingMtToMx> mappings) {
        BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
        writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
//        Element InstgRmbrsmntAgt = document.createElement("InstgRmbrsmntAgt");
//        InstgRmbrsmntAgt.appendChild(FinInstnId);
//        return InstgRmbrsmntAgt;
    }

    public static void convertTag54D(String element, List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
        results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));
        String partyIdentifier = element.split("\n")[0].substring(5);
        String OtherInfo = "";

        if (!partyIdentifier.startsWith("/")) {
            OtherInfo = element.substring(5);
            partyIdentifier = "";
        } else {
            OtherInfo = element.substring(partyIdentifier.length() + 6);
        }
        if (!partyIdentifier.isEmpty() && partyIdentifier.startsWith("//") && !partyIdentifier.startsWith("//CH")) {
            convertTag54DInstgRmbrsmntAgt(partyIdentifier, results, mappings);
        } else if (!partyIdentifier.isEmpty() && (!partyIdentifier.startsWith("//") || partyIdentifier.startsWith("//CH"))) {
            convertTag54DInstgRmbrsmntAgtAcct(partyIdentifier, results, mappings);
        }

        BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
                OtherInfo);
        writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results, mappings);
    }

    public static void convertTag53ARmbrsmntAgtAcct(String partyIdentifier, List<ConversionResult> results,
                                                    List<ScMappingMtToMx> mappings) {
        CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
        writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "");
    }

    public static void convertTag53AIntructingReimbursementAgent(String PartyIdentifier53A,
                                                                 List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(PartyIdentifier53A);
        writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
    }

    public static void convertTag53AIntructingReimbursementAgentAccount(String PartyIdentifier53A,
                                                                        List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        writeMT_To_MXFinancialInstitutionAccount(MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A), results,
                mappings, "53A");
    }

    public static void writeMT5XBToMXPostalAddressHandler(String partyIdentifier, String location,
                                                          List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        boolean AddressLine1Indicator = false;
        if (isMTClearingSystemCodeInList(partyIdentifier)) {
            BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
            writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
        } else {
            BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingSystemToNameAndAddressLine(
                    partyIdentifier);
            writeMT_To_MXClearingSystemToNameAndAddressLine(ans, results, mappings);
            AddressLine1Indicator = true;
        }

        if (location != null && !location.isEmpty()) {
            ScMappingMtToMx val = getMapping("AdressLine", mappings);
            results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));

        }

        if (!AddressLine1Indicator) {
            ScMappingMtToMx val = getMapping("Name", mappings);
            results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
            val = getMapping("AdressLine", mappings);
            if (location == null && location.isEmpty()) {
                results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
            }
        }
    }

    public static void writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
            FinancialInstitutionIdentification18 fid, List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        ScMappingMtToMx val = getMapping("Name", mappings);

        results.add(new ConversionResult(val.getMxPath(), fid.getNm(), val.getNiveau()));

        val = getMapping("AdressLine", mappings);
        for (int h = 0; h < fid.getPstlAdr().getAdrLine().size(); h++) {
            results.add(new ConversionResult(val.getMxPath(), fid.getPstlAdr().getAdrLine().get(h), val.getNiveau()));
        }
    }

    public static void convertTag55AIntructingReimbursementAgent(String PartyIdentifier55A,
                                                                 List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(PartyIdentifier55A);
        writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
    }

    public static void convertTag55AIntructingReimbursementAgentAccount(String PartyIdentifier55A,
                                                                        List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        CashAccount38 data = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55A);
        writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "");
    }

    public static void convertTag55BThrdReimbursementAgentAcct(String PartyIdentifier55B, String Location,
                                                               List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        writeMT_To_MXFinancialInstitutionAccount(MT_To_MXFinancialInstitutionAccount(PartyIdentifier55B), results,
                mappings, "");
        ScMappingMtToMx val = getMapping("Name", mappings);
        results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

        val = getMapping("AdressLine", mappings);
        if (!Location.isEmpty()) {
            results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
        } else {
            results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
        }
    }

    public static void convertTag54DInstgRmbrsmntAgt(String partyIdentifier, List<ConversionResult> results,
                                                     List<ScMappingMtToMx> mappings) {
        BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
        writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
    }

    public static void convertTag54DInstgRmbrsmntAgtAcct(String partyIdentifier, List<ConversionResult> results,
                                                         List<ScMappingMtToMx> mappings) {
        CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
        writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "54D");
    }

    public static void convertTag54BInstgRmbrsmntAgtAcct(String partyIdentifier, String location,
                                                         List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
        writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "");
        ScMappingMtToMx val = getMapping("Name", mappings);
        results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
        val = getMapping("AdressLine", mappings);
        if (location != null && !location.isEmpty()) {
            results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
        } else {
            results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
        }
    }

    public static void convertTag54B(String element, List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
        results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));

        String partyIdentifier = element.split("\n")[0].substring(5);
        String location = "";

        if (!partyIdentifier.startsWith("/")) {
            location = partyIdentifier;
            partyIdentifier = "";
        } else {
            if (element.split("\n").length > 1) {
                location = element.split("\n")[1];
            }
        }

        if (!partyIdentifier.isEmpty() && partyIdentifier.startsWith("//") && !partyIdentifier.startsWith("//CH")) {
            convertTag54BInstgRmbrsmntAgt(partyIdentifier, location, results, mappings);
        } else if (partyIdentifier.isEmpty() && !location.isEmpty()) {
            val = getMapping("Name", mappings);
            results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
            val = getMapping("AdressLine", mappings);
            results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));

        } else if (partyIdentifier.isEmpty() && (!partyIdentifier.startsWith("//") || partyIdentifier.startsWith("//CH"))) {
            convertTag54BInstgRmbrsmntAgtAcct(partyIdentifier, location, results, mappings);
        }
    }

    public static void convertTag54BInstgRmbrsmntAgt(String partyIdentifier, String location,
                                                     List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        boolean AddressLine1Indicator = false;
        if (isMTClearingSystemCodeInList(partyIdentifier)) {
            BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
            writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
        } else {
            BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingSystemToNameAndAddressLine(
                    partyIdentifier);
            writeMT_To_MXClearingSystemToNameAndAddressLine(ans, results, mappings);
            AddressLine1Indicator = true;
        }

        if (location != null && !location.isEmpty()) {
            ScMappingMtToMx val = getMapping("AdressLine", mappings);
            results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
        }

        if (!AddressLine1Indicator) {
            ScMappingMtToMx val = getMapping("Name", mappings);
            results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

            if (location == null || location.isEmpty()) {
                val = getMapping("AdressLine", mappings);
                results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
            }
        }
    }

    public static void writeMT_To_MXClearingSystemToNameAndAddressLine(BranchAndFinancialInstitutionIdentification6 ans,
                                                                       List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        ScMappingMtToMx val = getMapping("Name", mappings);

        results.add(new ConversionResult(val.getMxPath(), ans.getFinInstnId().getNm(), val.getNiveau()));
        val = getMapping("AdressLine", mappings);
        for (int i = 0; i < ans.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {

            results.add(new ConversionResult(val.getMxPath(), ans.getFinInstnId().getPstlAdr().getAdrLine().get(i),
                    val.getNiveau()));
        }
    }

    public static void convertTag54A(String element, String TempSender, String TempReceiver,
                                     List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        String partyIdentifier = element.split("\n")[0].substring(5);
        String BIC = "";

        if (!partyIdentifier.startsWith("/")) {
            BIC = partyIdentifier;
            partyIdentifier = "";
        } else {
            if (element.split("\n").length > 1) {
                BIC = element.split("\n")[1];
            }
        }
        if (!BIC.substring(0, 8).equals(TempSender) && !BIC.substring(0, 8).equals(TempReceiver)) {

            ScMappingMtToMx val = getMapping("SttlmMtd", mappings);

            results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));

            if (!partyIdentifier.isEmpty() && partyIdentifier.startsWith("//") && !partyIdentifier.startsWith("//CH")) {
                convertTag54ARmbrsmntAgt(partyIdentifier, results, mappings);

            }

            if (!partyIdentifier.isEmpty() && (!partyIdentifier.startsWith("//") || partyIdentifier.startsWith("//CH"))) {
                CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
                writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "54A");
            }

            val = getMapping("Bic", mappings);
            results.add(new ConversionResult(val.getMxPath(), BIC, val.getNiveau()));

        } else {
            ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
            results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
        }
    }

    public static void convertTag54ARmbrsmntAgt(String partyIdentifier, List<ConversionResult> results,
                                                List<ScMappingMtToMx> mappings) {
        BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier);
        writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
    }

    public static void convertTag53D(String element, List<ConversionResult> results, List<ScMappingMtToMx> mappings) {
        String partyIdentifier = element.split("\n")[0].substring(5);
        if (!partyIdentifier.startsWith("/")) {
            partyIdentifier = "";
        }
        if (!partyIdentifier.isEmpty() && isAccount(partyIdentifier)) {
            ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
            if (partyIdentifier.startsWith("/C")) {
                results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
            } else {
                results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
            }
            CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
            writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "");
        } else {
            ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
            results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
        }
    }

    public static UltimatePartyRecord MT_To_MXUltimateParty(String mtField70) {
        UltimatePartyRecord result = new UltimatePartyRecord();

        List<String> patternList = Arrays.asList("/ULTB/", "/ULTD/", "/PURP/", "/ROC/", "/URI/", "/RELID/", "/SRI/",
                "/INV/", "/IPI/", "/RFB/", "/TSU/");

        String creditorPattern = "/ULTB/";
        String debtorPattern = "/ULTD/";
        String toDeletePattern = "//";

        // Extraction
        String creditorString = extractBetweenPattern(mtField70, creditorPattern, patternList);
        creditorString = trimRight(creditorString, creditorPattern, mtField70, toDeletePattern, patternList);

        String debtorString = extractBetweenPattern(mtField70, debtorPattern, patternList);
        debtorString = trimRight(debtorString, debtorPattern, mtField70, toDeletePattern, patternList);

        // Traitement Ultimate Creditor
        if (!creditorString.isEmpty()) {
            MXPartyInformation info = extractInformation(creditorString);
            PartyIdentification135 creditor = new PartyIdentification135();

            if (info.getBic() != null) {
                Party38Choice id = new Party38Choice();
                OrganisationIdentification29 orgId = new OrganisationIdentification29();
                orgId.setAnyBIC(info.getBic());
                id.setOrgId(orgId);
                creditor.setId(id);
            } else {
                creditor.setNm(truncate(info.getName(), 140));

                if (isValidISOCountryCode(info.getCountry())) {
                    PostalAddress24 address = new PostalAddress24();
                    address.setCtry(info.getCountry());

                    if (info.getTownName() != null) {
                        address.setTwnNm(truncate(info.getTownName(), 35));
                    }
                    creditor.setPstlAdr(address);
                } else if (info.getOtherId() != null) {
                    Party38Choice id = new Party38Choice();
                    PersonIdentification13 prvtId = new PersonIdentification13();
                    GenericPersonIdentification1 othr = new GenericPersonIdentification1();
                    othr.setId(truncate(info.getOtherId(), 35));
                    prvtId.setOthr((ArrayList<GenericPersonIdentification1>) List.of(othr));
                    id.setPrvtId(prvtId);
                    creditor.setId(id);
                }
            }
            result.setUltimateCreditor(creditor);
        }

        // Traitement Ultimate Debtor
        if (!debtorString.isEmpty()) {
            MXPartyInformation info = extractInformation(debtorString);
            PartyIdentification135 debtor = new PartyIdentification135();

            if (info.getBic() != null) {
                Party38Choice id = new Party38Choice();
                OrganisationIdentification29 orgId = new OrganisationIdentification29();
                orgId.setAnyBIC(info.getBic());
                id.setOrgId(orgId);
                debtor.setId(id);
            } else {
                debtor.setNm(truncate(info.getName(), 140));

                if (isValidISOCountryCode(info.getCountry())) {
                    PostalAddress24 address = new PostalAddress24();
                    address.setCtry(info.getCountry());

                    if (info.getTownName() != null) {
                        address.setTwnNm(truncate(info.getTownName(), 35));
                    } else {
                        address.setTwnNm("NOTPROVIDED");
                    }
                    debtor.setPstlAdr(address);
                } else if (info.getOtherId() != null) {
                    Party38Choice id = new Party38Choice();
                    PersonIdentification13 prvtId = new PersonIdentification13();
                    GenericPersonIdentification1 othr = new GenericPersonIdentification1();
                    othr.setId(truncate(info.getOtherId(), 35));
                    prvtId.setOthr((ArrayList<GenericPersonIdentification1>) List.of(othr));
                    id.setPrvtId(prvtId);
                    debtor.setId(id);
                }
            }
            result.setUltimateDebtor(debtor);
        }

        return result;
    }

    public static ScMappingMtToMx getMapping(String attribute, List<ScMappingMtToMx> mappings) {
        for (ScMappingMtToMx val : mappings) {
            if (val.getAttribut().equals(attribute))
                return val;
        }
        return null;
    }

    public static boolean isAccount(String account) {
        if (account == null || account.isEmpty())
            return false;
        if (account.startsWith("//CH"))
            return true;
        if (!account.startsWith("//"))
            return true;
        return false;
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
                Pattern toRegex = Pattern.compile(Pattern.quote(toPattern));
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

    private static MXPartyInformation extractInformation(String partyString) {
        MXPartyInformation partyInfo = new MXPartyInformation();
        if (partyString == null || partyString.isEmpty()) {
            return partyInfo;
        }

        // Case 1: Search for valid BIC
        if (isBIC(partyString)) {
            partyInfo.setBic(partyString);
            return partyInfo;
        }

        // Case 2: Search for pattern "Name/Country/TownName"
        String patternNameCountryTownName = "^([^/]+)/([A-Z]{2})/(.+)$";
        Pattern rNameCountryTownName = Pattern.compile(patternNameCountryTownName);
        Matcher mNameCountryTownName = rNameCountryTownName.matcher(partyString);

        if (mNameCountryTownName.find()) {
            partyInfo.setName(mNameCountryTownName.group(1));
            String countryCode = mNameCountryTownName.group(2);
            if (isValidISOCountryCode(countryCode)) {
                partyInfo.setCountry(countryCode);
                partyInfo.setTownName(mNameCountryTownName.group(3));
            } else {
                // If the second part is not a valid country code, consider it part of OtherId
                partyInfo.setOtherId(countryCode + "/" + mNameCountryTownName.group(3));
            }
            return partyInfo;
        }

        // Case 3: Search for pattern "Name/Other" or "Name/Country"
        String patternNameOtherOrCountry = "^([^/]+)/(.+)$";
        Pattern rNameOtherOrCountry = Pattern.compile(patternNameOtherOrCountry);
        Matcher mNameOtherOrCountry = rNameOtherOrCountry.matcher(partyString);

        if (mNameOtherOrCountry.find()) {
            partyInfo.setName(mNameOtherOrCountry.group(1));
            String otherPart = mNameOtherOrCountry.group(2);
            if (isValidISOCountryCode(otherPart)) {
                partyInfo.setCountry(otherPart);
            } else {
                partyInfo.setOtherId(otherPart);
            }
            return partyInfo;
        }

        // Case 4: If no specific pattern is found, assume the entire string is the Name
        partyInfo.setName(partyString);
        return partyInfo;
    }

    private static boolean isValidISOCountryCode(String code) {
        return code != null && code.matches("^[A-Z]{2}$") && Arrays.asList(Locale.getISOCountries()).contains(code);
    }

    private static boolean isBIC(String str) {
        return str != null && str.matches("^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$");
    }

    private static String trimRight(String value, String fromPattern, String searchInString, String toDeletePattern,
                                    List<String> patternTable) {
        if (value == null) {
            return null;
        }
        String extractedString = extractFromPattern(searchInString, fromPattern);
        boolean toTrimRight = false;
        if (extractedString != null && !extractedString.isEmpty()) {
            for (String pattern : patternTable) {
                if (extractedString.contains(pattern)) {
                    toTrimRight = true;
                    break;
                }
            }
        }

        if (toTrimRight && value.length() >= 2 && value.substring(value.length() - 2).equals(toDeletePattern)) {
            return value.substring(0, value.length() - 2);
        }
        return value;
    }

    private static String truncate(String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            return value.substring(0, maxLength - 1) + "+";
        }
        return value;
    }

    private static String convertMTReasonToMX(String mtReason) {
        // Simulate the lookup table (replace with your actual mapping)
        Map<String, String> reasonCodeMap = new HashMap<>();
        reasonCodeMap.put("AC03", "BE03");
        reasonCodeMap.put("AC05", "AC07");
        reasonCodeMap.put("AC04", "AC04");

        Pattern bilateralPattern = Pattern.compile("^[A-Z][A-Z0-9][0-9]{2}$");
        if (bilateralPattern.matcher(mtReason).matches() && mtReason.startsWith("X")) {
            return "NARR";
        }

        return reasonCodeMap.getOrDefault(mtReason, "NARR");
    }

    private static String extractLineStartingWith(List<String> lines, String prefix) {

        if (lines == null)
            return null;

        for (String line : lines) {

            if (line != null && line.startsWith(prefix))
                return line;

        }

        return null;

    }

    public static String getTagOption(String mtMessage, String tagPrefix) {

        String block4 = extractBlock(mtMessage, "4");

        if (block4 == null)
            return null;

        String[] lines = block4.split("\\r?\\n");

        for (String line : lines) {

            if (line.startsWith(":" + tagPrefix)) {

                if (line.length() == tagPrefix.length() + 2 && line.charAt(tagPrefix.length() + 1) == ':') {

                    // Exemple : ":71:"

                    return "No Letter";

                }

                if (line.length() >= tagPrefix.length() + 3 && line.charAt(tagPrefix.length() + 2) == ':') {

                    // Exemple : ":71A:"

                    return String.valueOf(line.charAt(tagPrefix.length() + 1)); // renvoie "A"

                }

            }

        }

        return null;

    }

    private static String extractBlock(String text, String blockNumber) {

        String start = "{" + blockNumber + ":";

        int startIndex = text.indexOf(start);

        if (startIndex != -1) {

            int endIndex = text.indexOf("}", startIndex);

            if (endIndex != -1) {

                return text.substring(startIndex + start.length(), endIndex);

            }

        }

        return null;

    }

    public static ScMappingMtToMx getMappingByAttributeAndTag(String Attribute, List<ScMappingMtToMx> mappings,
                                                              String tag) {
        for (ScMappingMtToMx val : mappings) {
            if (!tag.isEmpty()) {
                if (val.getAttribut().equals(Attribute) && val.getMtTag().equals(tag))
                    return val;
            } else {
                if (val.getAttribut().equals(Attribute) && val.getMtTag() == null)
                    return val;
            }
        }
        return null;
    }

    public static TransformationResult MT_To_MXRegulatoryReporting(String mtRegulatoryReporting) {
        RegulatoryReporting3 mxRegulatoryReporting = null;
        PartyIdentification135 mxDebtor = new PartyIdentification135();
        PartyIdentification135 mxCreditor = new PartyIdentification135();
        List<String> mtLines = new ArrayList<>();

        if (mtRegulatoryReporting != null) {
            String[] lines = mtRegulatoryReporting.split("\n");
            for (String line : lines) {
                mtLines.add(line.trim()); // Trim each line to remove leading/trailing whitespace
            }
        }

        String creditorLine = extractPattern(String.join("", mtLines), "/BENEFRES/[A-Z]{2}");
        String debtorLine = extractPattern(String.join("", mtLines), "/ORDERRES/[A-Z]{2}");

        if (!creditorLine.isEmpty() && creditorLine.length() >= 12) {
            String countryCode = creditorLine.substring(10, 12);
            if (isValidISOCountryCode(countryCode)) {
                mxCreditor.setCtryOfRes(countryCode);
            }
        }

        if (!debtorLine.isEmpty() && debtorLine.length() >= 12) {
            String countryCode = debtorLine.substring(10, 12);
            if (isValidISOCountryCode(countryCode)) {
                mxDebtor.setCtryOfRes(countryCode);
            }
        }

        List<String> informationList = new ArrayList<>();
        informationList.addAll(mtLines);

        if (!informationList.isEmpty()) {
            List<StructuredRegulatoryReporting3> structuredDetailsList = new ArrayList<>();
            StructuredRegulatoryReporting3 singleStructuredDetail = new StructuredRegulatoryReporting3();
            singleStructuredDetail.setInf(informationList);
            mxRegulatoryReporting = new RegulatoryReporting3();
            mxRegulatoryReporting.setDtls(structuredDetailsList);
        }

        return new TransformationResult(mxRegulatoryReporting, mxDebtor, mxCreditor);
    }

    public static PartyIdentification135 MT_To_MXRegulatoryReporting2(String mtRegulatoryReporting) {
        if (mtRegulatoryReporting == null || mtRegulatoryReporting.isEmpty()) {
            return new PartyIdentification135();
        }

        // Nettoyage des retours à la ligne
        String fullText = mtRegulatoryReporting.replaceAll("\\r?\\n", "");

        // Regex patterns
        Pattern benefresPattern = Pattern.compile("/BENEFRES/([A-Z]{2})");
        Pattern orderresPattern = Pattern.compile("/ORDERRES/([A-Z]{2})");

        // Vérifier BENEFRES (Creditor)
        Matcher benefMatcher = benefresPattern.matcher(fullText);
        if (benefMatcher.find()) {
            String countryCode = benefMatcher.group(1);
            if (isValidISOCountryCode(countryCode)) {
                PartyIdentification135 mxCreditor = new PartyIdentification135();
                mxCreditor.setCtryOfRes(countryCode);
                return mxCreditor;
            }
        }

        // Vérifier ORDERRES (Debtor)
        Matcher orderMatcher = orderresPattern.matcher(fullText);
        if (orderMatcher.find()) {
            String countryCode = orderMatcher.group(1);
            if (isValidISOCountryCode(countryCode)) {
                PartyIdentification135 mxDebtor = new PartyIdentification135();
                mxDebtor.setCtryOfRes(countryCode);
                return mxDebtor;
            }
        }

        // Aucun code valide trouvé
        return new PartyIdentification135();
    }

    public static int countTagOccurrences(String mtMessage, String tag) {
        if (mtMessage == null || tag == null || tag.isEmpty()) {
            return 0;
        }
        // Étape 1 : Extraire le bloc 4 du message
        String block4 = extractBlock(mtMessage, "4");
        if (block4 == null)
            return 0;
        // Étape 2 : Compter les lignes qui commencent par :<tag>:
        int count = 0;
        String[] lines = block4.split("\\r?\\n");
        String tagPattern = ":" + tag + ":";
        for (String line : lines) {
            if (line.startsWith(tagPattern)) {
                count++;
            }
        }
        return count;
    }

    public static String extractPattern(String value, String pattern) {
        if (value == null || pattern == null) {
            return "";
        }

        // Handle multi-line values by removing CRLF
        String singleLineValue = value.replace("\r\n", "");

        // If the pattern is enclosed in quotes, treat it as a literal string
        if (pattern.startsWith("\"") && pattern.endsWith("\"") && pattern.length() >= 2) {
            String literalPattern = pattern.substring(1, pattern.length() - 1);
            int index = singleLineValue.indexOf(literalPattern);
            if (index != -1) {
                return singleLineValue.substring(index, index + literalPattern.length());
            } else {
                return "";
            }
        } else {
            // Treat the pattern as a regular expression
            try {
                Pattern regex = Pattern.compile(pattern);
                Matcher matcher = regex.matcher(singleLineValue);
                if (matcher.find()) {
                    return matcher.group();
                } else {
                    return "";
                }
            } catch (java.util.regex.PatternSyntaxException e) {
                // Handle potential errors in the regular expression
                System.err.println("Invalid regular expression pattern: " + pattern);
                return "";
            }
        }
    }

    public static String TR006(String mtMessage) {
        // Extraire le bloc 4 du message MT (où sont les tags)
        String block4 = extractBlock(mtMessage, "4");
        if (block4 == null)
            return null;
        // Tags à analyser
        String[] tagsToCheck = {"56A", "56D", "57A", "57D", "58A", "58D"};
        String[] rawLines = block4.split("\\r?\\n");
        for (String tag : tagsToCheck) {
            boolean inTag = false;
            for (String line : rawLines) {
                if (line.startsWith(":" + tag + ":")) {
                    inTag = true;
                    String content = line.substring((":" + tag + ":").length());
                    if (content.startsWith("//RT") || content.startsWith("//FW")) {
                        return "RTGS";
                    }
                } else if (inTag && !line.startsWith(":")) {
                    // ligne du même tag, on vérifie aussi
                    if (line.startsWith("//RT") || line.startsWith("//FW")) {
                        return "RTGS";
                    }
                } else if (line.startsWith(":")) {
                    // nouveau tag : on sort du tag précédent
                    inTag = false;
                }
            }
        }
        return null; // Aucun tag trouvé
    }

    private static String ExtractLines(String Value, String FromPattern, String ContinuationPattern) {
        String[] lines = Value.split("\n");
        int startIndex = -1;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith(FromPattern)) {
                startIndex = i;
                break;
            }
        }
        if (startIndex == -1) {
            return "";
        }
        String extractedLines = lines[startIndex] + "\n";
        if (ContinuationPattern.isEmpty()) {
            for (int i = startIndex + 1; i < lines.length; i++) {
                extractedLines += lines[i] + "\n";
            }
        } else {
            for (int i = startIndex + 1; i < lines.length; i++) {
                if (lines[i].startsWith(ContinuationPattern)) {
                    extractedLines += lines[i] + "\n";
                } else
                    break;
            }
        }
        String[] temp = extractedLines.split("\n");
        String ans = "";
        if (temp.length > 1) {
            for (int i = 0; i < temp.length - 1; i++) {
                if (temp[i].length() < 35) {
                    ans += temp[i] + temp[i + 1].replace(ContinuationPattern, " ");
                } else {
                    ans += temp[i] + temp[i + 1].replace(ContinuationPattern, "");
                }
            }
        } else {
            ans += temp[0];
        }
        return ans;
    }

    private static String ExtractLinesAsIs(String Value, String FromPattern, String ContinuationPattern) {
        String[] lines = Value.split("\n");
        int startIndex = -1;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith(FromPattern)) {
                startIndex = i;
                break;
            }
        }
        if (startIndex == -1) {
            return "";
        }
        String extractedLines = lines[startIndex] + "\n";
        if (ContinuationPattern.isEmpty()) {
            for (int i = startIndex + 1; i < lines.length; i++) {
                extractedLines += lines[i] + "\n";
            }
        } else {
            for (int i = startIndex + 1; i < lines.length; i++) {
                if (lines[i].startsWith(ContinuationPattern)) {
                    extractedLines += lines[i] + "\n";
                } else
                    break;
            }
        }
        String[] temp = extractedLines.split("\n");
        String ans = "";
        if (temp.length > 1) {
            for (int i = 0; i < temp.length - 1; i++) {
                if (temp[i].length() < 35) {
                    ans += temp[i] + temp[i + 1];
                } else {
                    ans += temp[i] + temp[i + 1].replace(ContinuationPattern, "");
                }
            }
        } else {
            ans += temp[0];
        }
        return ans;
    }

    public static void TR0066(String content, List<ScMappingMtToMx> mappings, List<ConversionResult> results) {
        String block4 = "";

        for (int i = content.indexOf("{4:") + 3; i < content.length(); i++) {
            if (content.charAt(i) == '{') {
                break;
            }
            block4 += content.charAt(i);
        }

//
        Pattern pattern = Pattern.compile(":(\\d{2}[A-Z]?):(.*?)(?=:\\d{2}[A-Z]?:|$)", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(content);
        ArrayList<String> contentFileArray = new ArrayList<>();
        while (matcher.find()) {
            String tag1 = matcher.group(1); // e.g., "20", "53B"
            String value1 = matcher.group(2); // e.g., "REFERENCE", multiline data
//            System.out.println("Tag: " + tag + ", Value: " + value.trim());
            contentFileArray.add(":" + tag1 + ":" + value1);
        }
        String info56A = "";
        String info56D = "";
        String info58A = "";
        String info58D = "";
        String info57A = "";
        String info57D = "";
        for (String element : contentFileArray) {
            if (element.matches("(?s)^:56.{1}:.*")) {
                if (element.startsWith(":56A:")) {
                    info56A = element;
                }
                if (element.startsWith(":56D:")) {
                    info56D = element;
                }
            }

            if (element.matches("(?s)^:57.{1}:.*")) {
                if (element.startsWith(":57A:")) {
                    info57A = element;
                }
                if (element.startsWith(":57D:")) {
                    info57D = element;
                }
            }

            if (element.matches("(?s)^:58.{1}:.*")) {
                if (element.startsWith(":58A:")) {
                    info58A = element;
                }
                if (element.startsWith(":58D:")) {
                    info58D = element;
                }
            }

        }

        ScMappingMtToMx val;

        if (!info56A.isEmpty()) {
            String partyIdentifier56A = info56A.split(":56A:")[0].substring(5);
            if (partyIdentifier56A.startsWith("//RT") || partyIdentifier56A.startsWith("//RW")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }

        if (!info56D.isEmpty()) {
            String partyIdentifier56D = info56D.split(":56D:")[0].substring(5);
            if (partyIdentifier56D.startsWith("//RT")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }

        if (!info57A.isEmpty()) {
            String partyIdentifier57A = info57A.split(":57A:")[0].substring(5);
            if (partyIdentifier57A.startsWith("//RT") || partyIdentifier57A.startsWith("//RW")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }

        if (!info57D.isEmpty()) {
            String partyIdentifier57D = info57D.split(":57D:")[0].substring(5);
            if (partyIdentifier57D.startsWith("//RT")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }

        if (!info58A.isEmpty()) {
            String partyIdentifier58A = info58A.split(":58A:")[0].substring(5);
            if (partyIdentifier58A.startsWith("//RT") || partyIdentifier58A.startsWith("//RW")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }

        if (!info58D.isEmpty()) {
            String partyIdentifier58D = info58D.split(":58D:")[0].substring(5);
            if (partyIdentifier58D.startsWith("//RT")) {
                val = getMapping("ClearingChannel", mappings);
                results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
            }
        }
    }

    public static String TR009(String mtMessage) {
        // Extraire le bloc 4 du message MT (où sont les tags)
        String block4 = extractBlock(mtMessage, "4");
        if (block4 == null)
            return null;
        // Tags à analyser
        String[] tagsToCheck = {"56A", "56C", "56D", "57A", "57C", "57D"};
        String[] rawLines = block4.split("\\r?\\n");
        for (String tag : tagsToCheck) {
            boolean inTag = false;
            for (String line : rawLines) {
                if (line.startsWith(":" + tag + ":")) {
                    inTag = true;
                    String content = line.substring((":" + tag + ":").length());
                    if (content.startsWith("//RT") || content.startsWith("//FW")) {
                        return "RTGS";
                    }
                } else if (inTag && !line.startsWith(":")) {
                    // ligne du même tag, on vérifie aussi
                    if (line.startsWith("//RT") || line.startsWith("//FW")) {
                        return "RTGS";
                    }
                } else if (line.startsWith(":")) {
                    // nouveau tag : on sort du tag précédent
                    inTag = false;
                }
            }
        }
        return null; // Aucun tag trouvé
    }


    public static PaymentReturnReason6 MTToMXReturn72(String field72) {
        PaymentReturnReason6 returnInfo = new PaymentReturnReason6();
        String additionalInformation = "";
        String mxReasonCode = "";
        String line2 = field72.split("\n")[1];

        if (field72 != null && field72.startsWith("/RETN/")) {
            String[] lines = field72.split("\n");
            line2 = lines.length > 1 ? lines[1] : "";
            String line6 = "";

            // Extract information from Line 2
            if (line2.contains("/XT99/")) {
                Pattern pattern = Pattern.compile("/XT99/([^/]*)(?:/(.*))?");
                Matcher matcher = pattern.matcher(line2);
                if (matcher.find()) {
                    mxReasonCode = matcher.group(1);
                    additionalInformation = matcher.group(2) != null ? matcher.group(2) : "";
                    int maxLength = 35 - 6 - mxReasonCode.length() - 1;
                    if (additionalInformation.length() > maxLength && maxLength > 0) {
                        additionalInformation = additionalInformation.substring(0, maxLength);
                    }
                }
            } else {
                Pattern pattern = Pattern.compile("/([A-Z][A-Z0-9][0-9]{2})/(.*)");
                Matcher matcher = pattern.matcher(line2);
                if (matcher.find()) {
                    String mtReason = matcher.group(1);
                    additionalInformation = matcher.group(2);
                    mxReasonCode = convertMTReasonToMX(mtReason);
                    if (mxReasonCode.equals("NARR")) {
                        if (!additionalInformation.isEmpty()) {
                            additionalInformation = mtReason + "/" + additionalInformation;
                        } else {
                            additionalInformation = mtReason;
                        }
                    }
                } else {
                    Pattern simpleReasonPattern = Pattern.compile("/([A-Z][A-Z0-9][0-9]{2})/");
                    Matcher simpleReasonMatcher = simpleReasonPattern.matcher(line2);
                    if (simpleReasonMatcher.find()) {
                        String mtReason = simpleReasonMatcher.group(1);
                        mxReasonCode = convertMTReasonToMX(mtReason);
                        if (mxReasonCode.equals("NARR")) {
                            additionalInformation = mtReason;
                        }
                    } else if (line2.startsWith("/")) {
                        additionalInformation = line2.substring(1);
                    } else {
                        additionalInformation = line2;
                    }
                }
            }

            // Search for narrative text following codeword "/TEXT/"
            for (String line : lines) {
                if (line.startsWith("/TEXT/")) {
                    String textPart = line.substring(6).replace("//", "\n");
                    if (!line6.isEmpty()) {
                        line6 += " " + textPart;
                    } else {
                        line6 = textPart;
                    }
                }
            }

            // Concatenate narrative information
            if (!line6.isEmpty()) {
                if (!additionalInformation.isEmpty()) {
                    int maxLength = 29; // Max length after MT code in Line 2
                    if (additionalInformation.length() < maxLength) {
                        additionalInformation = additionalInformation + " " + line6;
                    } else {
                        additionalInformation = additionalInformation + line6;
                    }
                } else {
                    additionalInformation = line6;
                }
            }

            // Set the MX Reason Code
            ReturnReason5Choice reasonChoice = new ReturnReason5Choice();
            List<String> returnReasonCodes = Helper.ExternalReturnReason1CodeList.stream().map(ExternalReturnReason1Code::getValue).toList();
            if (mxReasonCode.length() == 4 && withinList(mxReasonCode, returnReasonCodes)) {
                reasonChoice.setCd(mxReasonCode);
            } else {

                String MTReason = ExtractPattern(line2, "/[0-9A-Z]{2}[0-9]{2}/");
                MTReason = trimLeft(MTReason, '/');
                MTReason = trimRight(MTReason, '/');
                mxReasonCode = "NARR";


                List<ReasonCode> reasonCodes = Helper.REASONCODEList;
                boolean MXEquivalent = false;
                for (int i = 0; i < reasonCodes.size(); i++) {
                    if (reasonCodes.get(i).getMTCode() != null && reasonCodes.get(i).getIsMXErrorCodePresent() != null && reasonCodes.get(i).getMTCode().equals(MTReason) && reasonCodes.get(i).getIsMXErrorCodePresent().equals("VRAI")) {
                        mxReasonCode = reasonCodes.get(i).getISOCode();
                        MXEquivalent = true;
                        break;
                    }
                }

                reasonChoice.setCd(mxReasonCode);
                if (!MXEquivalent) {
                    if (!additionalInformation.isEmpty()) {
                        additionalInformation = MTReason + "/" + additionalInformation;
                    } else {
                        additionalInformation = MTReason;
                    }
                }

            }
            returnInfo.setRsn(reasonChoice);

            // Handle additional information length
            if (!additionalInformation.isEmpty()) {
                if (additionalInformation.length() > 210) {
                    additionalInformation = additionalInformation.substring(0, 209) + "+";
                }
                if (additionalInformation.length() > 105) {
                    returnInfo.setAddtlInf(additionalInformation.substring(0, 105) + "\n" + additionalInformation.substring(105));
                } else {
                    returnInfo.setAddtlInf(additionalInformation);
                }
            }
        }

        return returnInfo;
    }

    public static boolean isReturnCode(String code) {
        Set<String> knownReturnCodes = Set.of("AC04", "MS03", "NARR", "CNOR", "MD07", "AM04", "AC01", "AC06");
        return knownReturnCodes.contains(code);
    }

    public static String MT_To_MXRemittanceInformation(String mt70) {
        String[] lines = mt70.split("\n");
        String MXRemittanceInformation = "";
        if (lines.length > 0)
            MXRemittanceInformation = lines[0];
        for (int i = 1; i < lines.length; i++) {
            if (lines[i - 1].length() < 35) {
                MXRemittanceInformation = MXRemittanceInformation + " " + lines[i];
            } else {
                MXRemittanceInformation += lines[i];
            }
        }
        return MXRemittanceInformation;
    }


    public static String MT72_To_MXText(String mt72, String mtCode, int length) {
        String MT72Extract = ExtractLines(mt72, mtCode, "//");

        int position = mtCode.length() + 1;

        String MXText = MT72Extract.substring(position);

        if (MXText.length() > length) {
            MXText = MXText.substring(0, length) + "+";
        }
        return MXText;
    }

    public static List<InstructionForCreditorAgent1> MT_To_MXInstructionForCreditorAgent(
            List<String> mt23EFields,
            String mt72
    ) {
        List<InstructionForCreditorAgent1> instructions = new ArrayList<>();
        int CodeNumber = 0;
        boolean First = true;
        for (int i = 0; i < mt23EFields.size(); i++) {
            String info = mt23EFields.get(i).substring(5);
            if (info.startsWith("HOLD") || info.startsWith("PHOB") || info.startsWith("CHQB") || info.startsWith("TELB")) {
                CodeNumber++;
            }
        }
        List<BranchAndFinancialInstitutionIdentification6> temp = new ArrayList<>();
        if (mt72.contains("/ACC/")) {
            MT72INS_To_MXAgent(mt72, temp);
        }
        String ConfigIndicator = "";
        if (!temp.isEmpty()) {
            if (CodeNumber > 0) {
                ConfigIndicator = "ACCCode";
            } else {
                ConfigIndicator = "ACCOnly";
            }
        } else {
            if (CodeNumber > 0) {
                ConfigIndicator = "CodeOnly";
            } else {
                return  null;
            }
        }

        String MXText = "";
        if (ConfigIndicator.equals("ACCOnly")) {
            MXText = MT72_To_MXText(mt72, "/ACC/", 205);
            InstructionForCreditorAgent1 agent1 = new InstructionForCreditorAgent1();
            agent1.setInstrInf(MXText.substring(0, 140));
            instructions.add(agent1);
            InstructionForCreditorAgent1 agent2 = new InstructionForCreditorAgent1();
            agent2.setInstrInf(MXText.substring(140, Math.min(280, MXText.length())));
            instructions.add(agent2);
        }

        if (ConfigIndicator.equals("ACCCode")) {
            MXText = MT72_To_MXText(mt72, "/ACC/", 140);
            InstructionForCreditorAgent1 agent1 = new InstructionForCreditorAgent1();
            agent1.setInstrInf(MXText);
            instructions.add(agent1);

            for (int i = 0; i < mt23EFields.size(); i++) {
                InstructionForCreditorAgent1 agent2 = new InstructionForCreditorAgent1();
                String info = mt23EFields.get(i).substring(5);
                if (info.startsWith("HOLD") || info.startsWith("PHOB") || info.startsWith("CHQB") || info.startsWith("TELB")) {
                    if (First) {
                        agent2.setCd(info.substring(0, 4));
                        info = info.substring(4);
                        if (!info.isEmpty()) {
                            agent2.setInstrInf(info.substring(1, Math.min(30, info.length())));
                        }
                        First = false;
                    } else {
                        String instructionInfo = agent2.getInstrInf();
                        instructionInfo += "/" + info.substring(0, 4);

                        info = info.substring(4);
                        if (!info.isEmpty()) {
                            instructionInfo += info.substring(1, Math.min(30, info.length()));
                        }
                        agent2.setInstrInf(instructionInfo);
                    }
                }

                instructions.add(agent2);
            }
        }

        if (ConfigIndicator.equals("CodeOnly")) {
            for (int i = 0; i < mt23EFields.size(); i++) {
                InstructionForCreditorAgent1 agent2 = new InstructionForCreditorAgent1();
                String info = mt23EFields.get(i).substring(5);
                if (info.startsWith("HOLD") || info.startsWith("PHOB") || info.startsWith("CHQB") || info.startsWith("TELB")) {
                    if (First) {
                        agent2.setCd(info.substring(0, 4));
                        info = info.substring(4);
                        if (!info.isEmpty()) {
                            agent2.setInstrInf(info.substring(1, Math.min(30, info.length())));
                        }
                        First = false;
                        instructions.add(agent2);
                    } else {
                        if (instructions.size() < 2) {
                            agent2 = new InstructionForCreditorAgent1();
                            agent2.setCd(info.substring(0, 4));

                            info = info.substring(4);
                            if (!info.isEmpty()) {
                                agent2.setInstrInf(info.substring(1, Math.min(30, info.length())));
                            }

                            instructions.add(agent2);
                        } else {
                            String instructionInfo = instructions.get(1).getInstrInf();
                            instructionInfo += "/" + instructions.get(1).getCd() + "/";
                            info = info.substring(4);
                            if (!info.isEmpty()) {
                                instructionInfo += info.substring(1, Math.min(30, info.length()));
                            }

                            instructions.get(1).setInstrInf(instructionInfo);
                        }
                    }
                }
            }
        }

        return instructions;
    }


    public static BranchAndFinancialInstitutionIdentification6 MT_To_MXIntermediaryAgent(String MTAgent) {
        BranchAndFinancialInstitutionIdentification6 mxAgent = new BranchAndFinancialInstitutionIdentification6();
        FinancialInstitutionIdentification18 finInst = new FinancialInstitutionIdentification18();
        mxAgent.setFinInstnId(finInst);

        if (MTAgent == null || MTAgent.isEmpty()) {
            return mxAgent;
        }

        // Case 1: valid BIC
        if (MTAgent.matches("[A-Z0-9]{8}([A-Z0-9]{3})?")) {
            finInst.setBICFI(MTAgent);
            return mxAgent;
        }

        // Case 2: Clearing System Member Identification
        if (MTAgent.length() > 5) {
            String clearingCode = MTAgent.substring(0, 5);
            if (clearingCode.matches("[A-Z]{5}")) {
                ClearingSystemMemberIdentification2 csmi = new ClearingSystemMemberIdentification2(null, clearingCode);
                csmi.setClrSysId(new ClearingSystemIdentification2Choice(clearingCode, clearingCode));
                String memberId = MTAgent.substring(5);
                if (memberId.length() > 28) {
                    memberId = memberId.substring(0, 27) + "+";
                }
                csmi.setMmbId(memberId);
                finInst.setClrSysMmbId(csmi);
                return mxAgent;
            }
        }

        // Case 3: Name[(Country(TownName]
        // Extract name up to first '('
        int idx = MTAgent.indexOf('(');
        String mxName = idx >= 0 ? MTAgent.substring(0, idx) : MTAgent;
        String remainder = idx >= 0 ? MTAgent.substring(idx) : "";

        // Extract town name between first and second '('
        String mxTown = "";
        int idx2 = remainder.indexOf('(', 1);
        if (idx2 >= 0) {
            mxTown = remainder.substring(1, idx2);
            remainder = remainder.substring(idx2);
        }

        // Extract country code inside parentheses, e.g. (FR(
        String mxCountry = "";
        if (remainder.length() >= 3 && remainder.charAt(0) == '(' && Character.isUpperCase(remainder.charAt(1)) && Character.isUpperCase(remainder.charAt(2))) {
            mxCountry = remainder.substring(1, 3);
        }

        // Truncate and mark overflow
        if (mxName.length() > 140) mxName = mxName.substring(0, 139) + "+";
        if (mxTown.length() > 35) mxTown = mxTown.substring(0, 34) + "+";

        // Populate fields
        if (!mxName.isEmpty()) {
            finInst.setNm(mxName);
            PostalAddress24 addr = new PostalAddress24();
            if (!mxTown.isEmpty() && !mxCountry.isEmpty()) {
                addr.setTwnNm(mxTown);
                addr.setCtry(mxCountry);
            } else {
                addr.setAdrLine(Collections.singletonList("NOTPROVIDED"));
            }
            finInst.setPstlAdr(addr);
        }

        return mxAgent;
    }


    public static MTToMXField72NewCodeWordsResult mtToMXField72NewCodeWords(String mt72) {
        MTToMXField72NewCodeWordsResult result = new MTToMXField72NewCodeWordsResult();
        String mt72Temp = mt72;

        // Intermediary Agent 1 (using the first occurrence for MXIntermediaryAgent2)
        String mtIntermediaryAgent1Raw = ExtractLinesAsIs(mt72, "/INTA/", "//");
        if (!mtIntermediaryAgent1Raw.isEmpty() && mtIntermediaryAgent1Raw.length() > 6) {
            result.setMxIntermediaryAgent2(MT_To_MXIntermediaryAgent(mtIntermediaryAgent1Raw.substring(6).trim()));
            mt72Temp = deletePattern(mt72Temp, Pattern.quote(mtIntermediaryAgent1Raw));
        }

        // Intermediary Agent 2 (using the second occurrence for MXIntermediaryAgent3)
        String mtIntermediaryAgent2Raw = ExtractLinesAsIs(mt72Temp, "/INTA/", "//");
        if (!mtIntermediaryAgent2Raw.isEmpty() && mtIntermediaryAgent2Raw.length() > 6) {
            result.setMxIntermediaryAgent3(MT_To_MXIntermediaryAgent(mtIntermediaryAgent2Raw.substring(6).trim()));
        }

        mt72Temp = mt72;
        List<ServiceLevel8Choice> serviceLevels = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            String mtServiceLevelRaw = ExtractLinesAsIs(mt72Temp, "/SVCLVL/", "//");
            if (mtServiceLevelRaw.isEmpty()) {
                break;
            }
            mt72Temp = deletePattern(mt72Temp, Pattern.quote(mtServiceLevelRaw));
            String serviceLevelValue = mtServiceLevelRaw.substring(8).trim(); // "/SVCLVL/" has length 8

            if (serviceLevelValue.length() > 0 && !serviceLevelValue.equals("SDVA") && !serviceLevelValue.matches("^G00\\d+$")) {
                ServiceLevel8Choice sl = new ServiceLevel8Choice();
                if (serviceLevelValue.length() > 35) {
                    sl.setPrtry(serviceLevelValue.substring(0, 34) + "+");
                } else {
                    sl.setPrtry(serviceLevelValue);
                }
                serviceLevels.add(sl);
            }
        }
        result.setMxServiceLevel(serviceLevels);

        String mtLocalInstrumentRaw = ExtractLinesAsIs(mt72, "/LOCINS/", "//");
        if (!mtLocalInstrumentRaw.isEmpty()) {
            String localInstrumentValue = mtLocalInstrumentRaw.substring(8).trim(); // "/LOCINS/" has length 8
            String[] excludedLocalInstruments = {"CRED", "CRTS", "SPAY", "SPRI", "SSTD"};
            if (!localInstrumentValue.isEmpty() && Arrays.stream(excludedLocalInstruments).noneMatch(localInstrumentValue::equals)) {
                LocalInstrument2Choice li = new LocalInstrument2Choice();
                if (localInstrumentValue.length() > 35) {
                    li.setPrtry(localInstrumentValue.substring(0, 34) + "+");
                } else {
                    li.setPrtry(localInstrumentValue);
                }
                result.setMxLocalInstrument(li);
            }
        }

        String mtCategoryPurposeRaw = ExtractLinesAsIs(mt72, "/CATPURP/", "//");
        if (!mtCategoryPurposeRaw.isEmpty()) {
            String categoryPurposeValue = mtCategoryPurposeRaw.substring(9).trim(); // "/CATPURP/" has length 9
            String[] excludedCategoryPurposes = {"INTC", "CORT"};
            if (categoryPurposeValue.length() > 0 && Arrays.stream(excludedCategoryPurposes).noneMatch(categoryPurposeValue::equals)) {
                CategoryPurpose1Choice cp = new CategoryPurpose1Choice();
                if (categoryPurposeValue.length() > 35) {
                    cp.setPrtry(categoryPurposeValue.substring(0, 34) + "+");
                } else {
                    cp.setPrtry(categoryPurposeValue);
                }
                result.setMxCategoryPurpose(cp);
            }
        }

        String mtPurposeRaw = ExtractLinesAsIs(mt72, "/PURP/", "//");
        if (!mtPurposeRaw.isEmpty()) {
            String purposeValue = mtPurposeRaw.substring(6).trim(); // "/PURP/" has length 6
            if (purposeValue.length() > 0) {
                Purpose2Choice p = new Purpose2Choice();
                if (purposeValue.length() > 35) {
                    p.setPrtry(purposeValue.substring(0, 34) + "+");
                } else {
                    p.setPrtry(purposeValue);
                }
                result.setMxPurpose(p);
            }
        }

        return result;
    }

    public static String ExtractBetweenPattern(String value, String fromPattern, List<String> toPattern) {
        String ans = "";
        value = value.replaceAll("\n", "");
        if (!value.contains(fromPattern)) {
            return ans;
        }
        int startInd = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.startsWith(fromPattern, i)) {
                startInd = i + fromPattern.length();
            }
        }

        int endInd = -1;
        ans = value.substring(startInd);
        for (int i = startInd; i < value.length() && endInd == -1; i++) {
            for (int j = 0; j < toPattern.size() && endInd == -1; j++) {
                if (value.startsWith(toPattern.get(j), i)) {
                    endInd = i;
                }
            }
        }

        if (endInd == -1)
            return ans;
        return ans.substring(0, endInd);
    }


    public static String MT_To_MX_Serial_CoverScenario(String content, String TempSender, String TempReceiver) {
        String contentFile = content;
        String block4 = "";
        for (int i = contentFile.indexOf("{4:") + 3; i < content.length(); i++) {
            if (content.charAt(i) == '{') {
                break;
            }
            block4 += content.charAt(i);
        }

//
        Pattern pattern = Pattern.compile(":(\\d{2}[A-Z]?):(.*?)(?=:\\d{2}[A-Z]?:|$)", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(content);
        ArrayList<String> contentFileArray = new ArrayList<>();
        while (matcher.find()) {
            String tag = matcher.group(1); // e.g., "20", "53B"
            String value = matcher.group(2); // e.g., "REFERENCE", multiline data
            System.out.println("Tag: " + tag + ", Value: " + value.trim());
            contentFileArray.add(":" + tag + ":" + value);
        }


        ArrayList<String> tag53 = new ArrayList<>();
        ArrayList<String> tag54 = new ArrayList<>();
        ArrayList<String> tag55 = new ArrayList<>();
        boolean exist = false;
        boolean B53 = false;
        boolean A53 = false;
        boolean D53 = false;
        boolean A54 = false;
        boolean B54 = false;
        boolean D54 = false;
        String info54A = "";
        String info53A = "";
        String info53D = "";
        String info53B = "";
        String info54D = "";
        String info54B = "";
        for (String element : contentFileArray) {
            if (element.matches("(?s)^:53.{1}:.*")) {
                tag53.add(element);
                if (element.startsWith(":53B:")) {
                    B53 = true;
                    info53B = element;
                }
                if (element.startsWith(":53D:")) {
                    info53D = element;
                    D53 = true;
                }
                if (element.startsWith(":53A:")) {
                    A53 = true;
                    info53A = element;
                }
                exist = true;
            }
            if (element.matches("(?s)^:54.{1}:.*")) {
                exist = true;
                tag54.add(element);
                if (element.startsWith(":54A:")) {
                    A54 = true;
                    info54A = element;
                }
                if (element.startsWith(":54D:")) {
                    D54 = true;
                    info54D = element;
                }
                if (element.startsWith(":54B:")) {
                    B54 = true;
                    info54B = element;
                }
            }

            if (element.matches("(?s)^:55.{1}:.*")) {
                tag55.add(element);
            }
        }
        String MTScenario = "";
        String MTType = "";
        if (!exist) {
            MTScenario = "SERIAL";
        }
        if (B53 && tag54.isEmpty()) {
            MTScenario = "SERIAL";
        }
        if (A53 && tag54.isEmpty()) {
            String partyIdentifier53A = info53A.split("\n")[0].substring(5);
            String BIC53A = "";

            if (partyIdentifier53A.startsWith("/")) {
                if (info53A.split("\n").length > 1) {
                    BIC53A = info53A.split("\n")[1];
                }
            }else {
                BIC53A = partyIdentifier53A;
                partyIdentifier53A = "";
            }
            if (!partyIdentifier53A.isEmpty() && isAccount(partyIdentifier53A)) {
                MTType = "SERIAL";
            }
            if (partyIdentifier53A.isEmpty() || !isAccount(partyIdentifier53A) && (BIC53A.substring(0, 6) == TempSender.subSequence(0, 6) || BIC53A.substring(0, 6) == TempReceiver.subSequence(0, 6))) {
                MTScenario = "SERIAL";
            }
            if (partyIdentifier53A.isEmpty() || !isAccount(partyIdentifier53A) && (BIC53A.substring(0, 6) != TempSender.subSequence(0, 6) || BIC53A.substring(0, 6) != TempReceiver.subSequence(0, 6))) {
                MTScenario = "COVER";
            }
        }
        if (D53 && tag54.isEmpty()) {
            MTScenario = "SERIAL";
        }
        if (tag53.isEmpty() && A54) {
            String partyIdentifier54A = info54A.split("\n")[0].substring(5);
            String BIC54A = "";

            if (partyIdentifier54A.startsWith("/")) {
                if (info54A.split("\n").length > 1) {
                    BIC54A = info54A.split("\n")[1];
                }
            } else {
                BIC54A = partyIdentifier54A;
                partyIdentifier54A = "";
            }

            if (BIC54A.length() >= 8 && (BIC54A.substring(0, 8) == TempReceiver.substring(0, 8) || BIC54A.substring(0, 8) == TempSender.substring(0, 8))) {
                MTScenario = "SERIAL";
            }

            if (BIC54A.length() >= 8 &&  (BIC54A.substring(0, 8) != TempReceiver.substring(0, 8) && BIC54A.substring(0, 8) != TempSender.substring(0, 8))) {
                MTScenario = "COVER";
            }
        }
        if (tag53.isEmpty() && (B54 || D54)) {
            MTScenario = "COVER";
        }
        if (A53 && A54) {
            String partyIdentifier53A = info53A.split("\n")[0].substring(5);
            String BIC53A = "";
            if (!partyIdentifier53A.startsWith("/")) {
                BIC53A = info53A;
                partyIdentifier53A = "";
            } else {
                if (info53A.split("\n").length > 1)
                    BIC53A  = info53A.split("\n")[1];
            }

            String partyIdentifier54A = info54A.split("\n")[0].substring(5);
            String BIC54A = "";
            if (!partyIdentifier54A.startsWith("/")) {
                BIC54A = info54A;
                partyIdentifier54A = "";
            } else {
                if (info54A.split("\n").length > 1)
                    BIC54A = info54A.split("\n")[1];
            }

            if (BIC53A.length() >= 6 && (BIC53A.substring(0, 6) == TempSender.substring(0, 6) && isAccount(partyIdentifier53A))) {
                MTScenario = "SERIAL";
            } else if ((BIC53A.length() >= 6) && (BIC53A.substring(0, 6) == TempSender.substring(0, 6) && (partyIdentifier53A.isEmpty() || !isAccount(partyIdentifier53A)))) {
                MTScenario = "COVER";
            } else {
                if (BIC53A.length() < 11) {
                    BIC53A += "XXX";
                }
                if (BIC54A.length() < 11) {
                    BIC54A += "XXX";
                }
                if (BIC53A.length() >= 11 && (TempSender.length() >= 11 && BIC53A.substring(0, 11) == TempSender.substring(0, 11) && BIC53A.substring(0, 11) == TempReceiver.substring(0, 11))) {
                    MTScenario = "SERIAL";
                } else {
                    MTScenario = "COVER";
                }
            }
        }
        if (B53 && !tag54.isEmpty()) {
            MTScenario = "SERIAL";
        }
        if (D53 && !tag54.isEmpty()) {
            String partyIdentifier53D = info53D.split("\n")[0].substring(5);
            if (!partyIdentifier53D.startsWith("/"))
                partyIdentifier53D = "";
            if (!partyIdentifier53D.isEmpty() && isAccount(partyIdentifier53D)) {
                MTScenario = "SERIAL";
            } else if (partyIdentifier53D.isEmpty() || !isAccount(partyIdentifier53D)) {
                MTScenario = "COVER";
            }
        }
        if (A53 && (B54 || D54)) {
            String partyIdentifier53A = info53A.split("\n")[0].substring(5);
            String BIC53A = "";

            if (partyIdentifier53A.startsWith("/")) {
                if (info53A.split("\n").length > 1) {
                    BIC53A = info53A.split("\n")[1];
                }
            } else {
                BIC53A = partyIdentifier53A;
                partyIdentifier53A = "";
            }

            if (BIC53A.length() >= 6 && (BIC53A.substring(0, 6) == TempSender.substring(0, 6) && isAccount(partyIdentifier53A))) {
                MTScenario = "SERIAL";
            } else if (BIC53A.length() >= 6 && (BIC53A.substring(0, 6) == TempSender.substring(0, 6) && (partyIdentifier53A.isEmpty() && !isAccount(partyIdentifier53A)))) {
                MTScenario = "COVER";
            } else {
                MTScenario = "COVER";
            }
        }
        return MTScenario;
    }

}
