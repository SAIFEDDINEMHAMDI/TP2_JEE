package com.example.swift_mx_mt.Object;


import java.util.HashMap;
import java.util.Map;

public class MxCodeMapper {

    private static final Map<String, String> MX_CODES;

    static {
        MX_CODES = new HashMap<>();
        MX_CODES.put("AUBSB", "AU");
        MX_CODES.put("ATBLZ", "AT");
        MX_CODES.put("CACPA", "CC");
        MX_CODES.put("CNAPS", "CN");
        MX_CODES.put("DEBLZ", "BL");
        MX_CODES.put("GRBIC", "GR");

        MX_CODES.put("HKNCC", "CNAPS");
        MX_CODES.put("ESNCC", "ESNCC");
        MX_CODES.put("GBDSC", "GBDSC");
        MX_CODES.put("GRBIC", "GRBIC");
        MX_CODES.put("IENCC", "IENCC");
        MX_CODES.put("INFSC", "INFSC");
        MX_CODES.put("ITNCC", "ITNCC");
        MX_CODES.put("JPZGN", "JPZGN");
        MX_CODES.put("NZNCC", "NZNCC");
        MX_CODES.put("PLKNR", "PLKNR");
        MX_CODES.put("PTNCC", "PTNCC");
        MX_CODES.put("RUCBC", "RUCBC");
        MX_CODES.put("SESBA", "SESBA");
        MX_CODES.put("SGIBG", "SGIBG");
        MX_CODES.put("TWNCC", "TWNCC");
        MX_CODES.put("USABA", "USABA");
        MX_CODES.put("USPID", "USPID");
        MX_CODES.put("ZANCC", "ZANCC");
        MX_CODES.put("NZRSA", "NZRSA");
        MX_CODES.put("MZBMO", "MZBMO");
        MX_CODES.put("KRBOK", "KRBOK");
        MX_CODES.put("BRISP", "BRISP");
        MX_CODES.put("NACSC", "NACSC");
        MX_CODES.put("ZWTSS", "ZWTSS");

        // Adding country codes
        String[] countryCodes = {"AD", "AE", "AF", "AI", "AL", "AM", "AO", "AR", "AS", "AW", "AZ", "BA", "BD", "BG", "BH", "BI", 
                                 "BL", "BM", "BN", "BO", "BS", "BT", "BW", "BY", "BZ", "CD", "CL", "CO", "CR", "CV", 
                                 "CW", "CY", "CZ", "DO", "DZ", "EC", "EE", "GE", "GH", "GN", "GT", "GY", "HN", "HR", 
                                 "HT", "HU", "ID", "IL", "IQ", "IS", "JM", "JO", "KE", "KG", "KH", "KM", "KW", "KZ", 
                                 "LB", "LK", "LR", "LS", "LT", "LV", "LY", "MD", "ME", "MG", "MK", "MN", "MO", "MR", 
                                 "MT", "MU", "MW", "MX", "NG", "NI", "NP", "OM", "PA", "PE", "PG", "PH", "PK", "PS", 
                                 "PY", "QA", "RO", "RS", "RW", "SA", "SC", "SD", "SI", "SK", "SL", "ST", "SV", "SZ", 
                                 "TJ", "TL", "TM", "TN", "TR", "TT", "TZ", "UA", "UG", "UY", "UZ", "VA", "VE", "VN", 
                                 "XK", "ZM"};

        for (String code : countryCodes) {
            MX_CODES.put(code, code);
        }
    }

    public static String getMxCodes(String val) {
        return MX_CODES.getOrDefault(val, "");
    }
}
