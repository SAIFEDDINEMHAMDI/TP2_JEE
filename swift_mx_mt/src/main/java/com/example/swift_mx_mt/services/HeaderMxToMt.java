package com.example.swift_mx_mt.services;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class HeaderMxToMt {
    private static final Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(ConversionMxToMt.class);
    private String extractAppHdr(String fullXml) {
        int start = fullXml.indexOf("<AppHdr");
        int end = fullXml.indexOf("</AppHdr>");
        if (start != -1 && end != -1) {
            end += "</AppHdr>".length();
            return fullXml.substring(start, end);
        } else {
            logger.warn("Balise AppHdr non trouvée dans le fichier XML.");
            return "";
        }
    }
    public String headerMx_Mt(String fullXml) {
        String ans = "{1:F01";
        String header = extractAppHdr(fullXml);

        String fr = header.split("<Fr>")[1].split("</Fr>")[0];
        String bicFr = "";
        if (fr.indexOf("<BICFI>") > 0) {
            bicFr = fr.split("<BICFI>")[1].split("</BICFI>")[0];
        } else {
            bicFr = fr.split("<AnyBIC>")[1].split("</AnyBIC>")[0];
        }

        if (bicFr.length() == 8) {
            bicFr += "XXXX";
        } else {
            bicFr = bicFr.substring(0, 8) + "X" + bicFr.substring(8);
        }

        String To = header.split("<To>")[1].split("</To>")[0];

        String bicTo = "";
        if (fr.indexOf("<BICFI>") > 0) {
            bicTo = To.split("<BICFI>")[1].split("</BICFI>")[0];
        } else {
            bicTo = To.split("<AnyBIC>")[1].split("</AnyBIC>")[0];
        }

        if (bicTo.length() == 8) {
            bicTo += "XXXX";
        } else {
            bicTo = bicTo.substring(0, 8) + "X" + bicTo.substring(8);
        }

        String PssblDplct = "";
        if (header.contains("<PssblDplct>")) {
            PssblDplct = header.split("<PssblDplct>")[1].split("</PssblDplct>")[0];
        }
        String BizMsgIdr = header.split("<BizMsgIdr>")[1].split("</BizMsgIdr>")[0];
        String MsgType = "";
//        String BizSvc = header.split("<BizSvc>")[1].split("</BizSvc>")[0];
        String MsgDefIdr = header.split("<MsgDefIdr>")[1].split("</MsgDefIdr>")[0];

//        should i handle the case of block 3 (UETR, service level)

        if (MsgDefIdr.toLowerCase().contains("pacs004") || MsgDefIdr.toLowerCase().contains("pacs.004")) {
            MsgType = "";
            boolean MessageNamePresent = true;
            if (fullXml.contains("<TxInf>")) {
                String TxInf = fullXml.split("<TxInf>")[1].split("</TxInf>")[0];
                if (TxInf.contains("OrgnlGrpInf")) {
//                    String TxInfAndSts = header.split("<TxInfAndSts>")[1].split("</TxInfAndSts>")[0];
                    String OrgnlGrpInf = TxInf.split("<OrgnlGrpInf>")[1].split("</OrgnlGrpInf>")[0];
                    String OrgnlMsgNmId = "";
                    if (OrgnlGrpInf.contains("<OrgnlMsgNmId>")) {
                        OrgnlMsgNmId = OrgnlGrpInf.split("<OrgnlMsgNmId>")[1].split("</OrgnlMsgNmId>")[0];
                    }
                    if (OrgnlMsgNmId.startsWith("pacs.008") || OrgnlMsgNmId.startsWith("MT103")) {
                        MsgType = "103";
                    } else if (OrgnlMsgNmId.startsWith("packs.009") || OrgnlMsgNmId.startsWith("MT202")) {
                        MsgType = "202";
                    } else {
                        MessageNamePresent = false;
                    }
                }

                if (!TxInf.contains("OrgnlGrpInf") || !MessageNamePresent)  {
                    String RtrChain = fullXml.split("<RtrChain>")[1].split("</RtrChain>")[0];
                    String AgtDbtr = "";
                    if (RtrChain.contains("<Dbtr>")) {
                        String Dbtr = RtrChain.split("<Dbtr>")[1].split("</Dbtr>")[0];
                        if (Dbtr.contains("<Agt>")) {
                            AgtDbtr = RtrChain.split("<Agt>")[1].split("</Agt>")[0];
                        }
                    }

                    String AgtCdtr = "";
                    if (RtrChain.contains("<Cdtr>")) {
                        String Cdtr = RtrChain.split("<Cdtr>")[1].split("</Cdtr>")[0];
                        if (Cdtr.contains("<Agt>")) {
                            AgtCdtr = Cdtr.split("<Agt>")[1].split("</Agt>")[0];
                        }
                    }

                    if (!AgtCdtr.isEmpty() && !AgtDbtr.isEmpty()) {
                        MsgType = "202";
                    } else {
                        MsgType = "103";
                    }
                }
            }
        }

        if (MsgDefIdr.toLowerCase().contains("pacs002") || MsgDefIdr.toLowerCase().contains("pacs.002")) {
            if (fullXml.contains("<TxInfAndSts>")) {
                String TxInf = fullXml.split("<TxInfAndSts>")[1].split("</TxInfAndSts>")[0];
                if (TxInf.contains("OrgnlGrpInf")) {
//                    String TxInfAndSts = header.split("<TxInfAndSts>")[1].split("</TxInfAndSts>")[0];
                    String OrgnlGrpInf = TxInf.split("<OrgnlGrpInf>")[1].split("</OrgnlGrpInf>")[0];
                    String OrgnlMsgNmId = OrgnlGrpInf.split("<OrgnlMsgNmId>")[1].split("</OrgnlMsgNmId>")[0];

                    if (OrgnlMsgNmId.startsWith("pacs008") || OrgnlMsgNmId.startsWith("pacs003") || (OrgnlMsgNmId.length() == 5 && OrgnlMsgNmId.matches("MT10[0-9]{1}"))) {
                        MsgType = "199";
                    } else if (OrgnlMsgNmId.startsWith("pacs009") || OrgnlMsgNmId.startsWith("pacs010") || (OrgnlMsgNmId.length() == 5 && OrgnlMsgNmId.matches("MT20[0-9]{1}"))) {
                        MsgType = "299";
                    } else {
                        MsgType = "299";
                    }
                }
            }
        }

        String tag119 = "";
        String SvcLvl = "";
        if (MsgDefIdr.toLowerCase().contains("pacs009") || MsgDefIdr.toLowerCase().contains("pacs.009")) {
            if (fullXml.contains("<UndrlygCstmrCdtTrf>")) {
                MsgType = "202";
                tag119 = "COV";
            } else {
                MsgType = "202";
//                String BizSvc = header.split("<BizSvc>")[1].split("</BizSvc>")[0];
//                if (BizSvc.contains(".adv")) {
//                    MsgType = "202";
//                }
            }

        } else if (MsgDefIdr.toLowerCase().contains("pacs.008") || MsgDefIdr.toLowerCase().contains("pacs008")) {
            MsgType = "103";
        }

        if (fullXml.contains("SvcLvl")) {
            SvcLvl = fullXml.split("<SvcLvl>")[1].split("</SvcLvl>")[0];
            String Cd = "";
            if (SvcLvl.contains("<Cd>")) {
                Cd = SvcLvl.split("<Cd>")[1].split("</Cd>")[0];
                if (Cd.length() == 4 && Cd.charAt(3) >= '1' && Cd.charAt(3) <= '9') {
                    SvcLvl = Cd.substring(1);
                } else {
                    SvcLvl = "";
                }
            } else {
                SvcLvl = "";
            }
        }



        String typeMsg = "";
//        if (MsgDefIdr.startsWith("pacs.008")) {
//            typeMsg = "103";
//        }
//
//        String tag19 = "";
//        if (BizSvc.endsWith(".cov")) {
//            tag19 = "{119:COV}";
//        }

        String pattern = "YYMMdd hh:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        String date = simpleDateFormat.format(new Date());
        String normalDate = date.split(" ")[0];
        String hoursMinutesSeconds = date.split(" ")[1];

        String UETR = "" ;
        if (fullXml.contains("<UETR>")) {
            UETR = fullXml.split("<UETR>")[1].split("</UETR>")[0];;
        } else if (fullXml.contains("<OrgnlUETR>")){
            UETR = fullXml.split("<OrgnlUETR>")[1].split("</OrgnlUETR>")[0];
        }


//        String Cd = "" ;
//
//        if (header.contains("<Cd>")) {
//            Cd = header.split("<Cd>")[1].split("</Cd>")[0];
//        }
        ans += bicTo + "0000000000}{2:O" + MsgType + hoursMinutesSeconds.split(":")[0] + hoursMinutesSeconds.split(":")[1] + normalDate + bicFr + "0000000000" + normalDate + hoursMinutesSeconds.split(":")[0] + hoursMinutesSeconds.split(":")[1] +"N}{3:{119:" + tag119 +"}{111:" + SvcLvl + "}{121:" + UETR + "}" + tag119;
        if (PssblDplct.equals("true")) {
            ans += "{PDE:}";
        }

        ans += "}";
        return ans;

    }

    public String getValueByPath(List<String> pathsAndValues, String targetPath) {
        for (String entry : pathsAndValues) {
            String[] parts = entry.split(" valeur : ", 2);
            if (parts.length == 2) {
                String fullElementPath = parts[0].trim();
                String value = parts[1].trim();

                if (fullElementPath.equals(targetPath)) {
                    return value;
                }
            }
        }
        return null;
    }

    public boolean checkPathExist(List<String> pathsAndValues, String targetPath) {
        for (String entry : pathsAndValues) {
            String[] parts = entry.split(" valeur : ", 2);
            if (parts.length == 2) {
                String fullElementPath = parts[0].trim();
                String value = parts[1].trim();

                if (fullElementPath.equals(targetPath)) {
                    return true;
                }
            } else {
                if (parts[0].equals(targetPath)) {
                    return true;
                }
            }
        }
        return false;
    }

    public String headerMx_MtFinal(List<String> paths) {
        String ans = "{1:F01";

        String bicFr = getValueByPath(paths, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
        if (bicFr == null) {
            bicFr = getValueByPath(paths, "Envelope/AppHdr/Fr/FIId/FinInstnId/AnyBIC");
        }

        if (bicFr.length() == 8) {
            bicFr += "XXXX";
        } else {
            bicFr = bicFr.substring(0, 8) + "X" + bicFr.substring(8);
        }
        String bicTo = getValueByPath(paths, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");


        if (bicTo == null) {
            bicTo = getValueByPath(paths, "Envelope/AppHdr/To/FIId/FinInstnId/AnyBIC");
        }

        if (bicTo.length() == 8) {
            bicTo += "XXXX";
        } else {
            bicTo = bicTo.substring(0, 8) + "X" + bicTo.substring(8);
        }

        String PssblDplct = getValueByPath(paths, "Envelope/AppHdr/PssblDplct");
//        String BizMsgIdr = header.split("<BizMsgIdr>")[1].split("</BizMsgIdr>")[0];
        String MsgType = "";
//        String BizSvc = header.split("<BizSvc>")[1].split("</BizSvc>")[0];
        String MsgDefIdr = getValueByPath(paths, "Envelope/AppHdr/MsgDefIdr");
//                header.split("<MsgDefIdr>")[1].split("</MsgDefIdr>")[0];

//        should i handle the case of block 3 (UETR, service level)
        String SvcLvl = "";
        String UETR = "";
        if (MsgDefIdr.toLowerCase().contains("pacs004") || MsgDefIdr.toLowerCase().contains("pacs.004")) {
            MsgType = "";
            boolean MessageNamePresent = true;
            String OrgnlMsgNmId = getValueByPath(paths, "Envelope/Document/TxInf/OrgnlGrpInf/OrgnlMsgNmId");

//                    String TxInfAndSts = header.split("<TxInfAndSts>")[1].split("</TxInfAndSts>")[0];
                    if (OrgnlMsgNmId.startsWith("pacs.008") || OrgnlMsgNmId.startsWith("MT103")) {
                        MsgType = "103";
                    } else if (OrgnlMsgNmId.startsWith("packs.009") || OrgnlMsgNmId.startsWith("MT202")) {
                        MsgType = "202";
                    } else {
                        MessageNamePresent = false;
                    }

                if (!MessageNamePresent)  {
                    boolean AgtExist = checkPathExist(paths, "Envelope/Document/RtrChain/Dbtr/Agt");
                    boolean CdtrExist = checkPathExist(paths, "Envelope/Document/RtrChain/Cdtr/Agt");

                    if (AgtExist && CdtrExist) {
                        MsgType = "202";
                    } else {
                        MsgType = "103";
                    }
                }


                SvcLvl = getValueByPath(paths, "Envelope/Document/PmRtr/TxInf/OrgnlGrpInf/PmTpInf/SvcLvl/Cd");
                UETR = getValueByPath(paths, "Envelope/Document/PmRtr/TxInf/OrgnlUETR");
            }

        if (MsgDefIdr.toLowerCase().contains("pacs002") || MsgDefIdr.toLowerCase().contains("pacs.002")) {
            String OrgnlMsgNmId = getValueByPath(paths, "Envelope/Document/TxInfAndSts/OrgnlGrpInf/OrgnlMsgNmId");
            if (OrgnlMsgNmId.startsWith("pacs008") || OrgnlMsgNmId.startsWith("pacs003") || (OrgnlMsgNmId.length() == 5 && OrgnlMsgNmId.matches("MT10[0-9]{1}"))) {
                MsgType = "199";
            } else if (OrgnlMsgNmId.startsWith("pacs009") || OrgnlMsgNmId.startsWith("pacs010") || (OrgnlMsgNmId.length() == 5 && OrgnlMsgNmId.matches("MT20[0-9]{1}"))) {
                MsgType = "299";
            } else {
                MsgType = "299";
            }

            UETR = getValueByPath(paths, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlUETR");

        }

        String tag119 = "";

        if (MsgDefIdr.toLowerCase().contains("pacs009") || MsgDefIdr.toLowerCase().contains("pacs.009")) {
            boolean exist = checkPathExist(paths, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf");
            if (exist) {
                MsgType = "202";
                tag119 = "COV";
            } else {
                MsgType = "202";
//                String BizSvc = header.split("<BizSvc>")[1].split("</BizSvc>")[0];
//                if (BizSvc.contains(".adv")) {
//                    MsgType = "202";
//                }
            }
            SvcLvl = getValueByPath(paths, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
            UETR = getValueByPath(paths, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtId/UETR");
        } else if (MsgDefIdr.toLowerCase().contains("pacs.008") || MsgDefIdr.toLowerCase().contains("pacs008")) {
            MsgType = "103";
            SvcLvl = getValueByPath(paths, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
            UETR = getValueByPath(paths, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtId/UETR");
        }

        if (SvcLvl != null) {
            if (SvcLvl.length() == 4 && SvcLvl.charAt(3) >= '1' && SvcLvl.charAt(3) <= '9') {
                SvcLvl = SvcLvl.substring(1);
            } else {
                SvcLvl = "";
            }
        } else {
            SvcLvl = "";
        }




        String typeMsg = "";
//        if (MsgDefIdr.startsWith("pacs.008")) {
//            typeMsg = "103";
//        }
//
//        String tag19 = "";
//        if (BizSvc.endsWith(".cov")) {
//            tag19 = "{119:COV}";
//        }

        String pattern = "YYMMdd hh:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        String date = simpleDateFormat.format(new Date());
        String normalDate = date.split(" ")[0];
        String hoursMinutesSeconds = date.split(" ")[1];



//        String Cd = "" ;
//
//        if (header.contains("<Cd>")) {
//            Cd = header.split("<Cd>")[1].split("</Cd>")[0];
//        }
        ans += bicTo + "0000000000}{2:O" + MsgType + hoursMinutesSeconds.split(":")[0] + hoursMinutesSeconds.split(":")[1] + normalDate + bicFr + "0000000000" + normalDate + hoursMinutesSeconds.split(":")[0] + hoursMinutesSeconds.split(":")[1] +"N}{3:{119:" + tag119 +"}{111:" + SvcLvl + "}{121:" + UETR + "}" + tag119;
        if (PssblDplct.equals("true")) {
            ans += "{PDE:}";
        }

        ans += "}";
        return ans;

    }
}
