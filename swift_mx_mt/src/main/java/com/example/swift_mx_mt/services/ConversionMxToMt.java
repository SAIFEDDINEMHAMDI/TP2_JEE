package com.example.swift_mx_mt.services;

import com.example.swift_mx_mt.Object.*;
import com.example.swift_mx_mt.models.param.Sc_mapping;
import com.example.swift_mx_mt.repository.param.Sc_mappingRepositry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.sql.DataSource;
import javax.swing.text.html.Option;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

import static com.example.swift_mx_mt.conv_func.convertionFunction.*;
import static com.example.swift_mx_mt.services.MxToMtFunction.MX_To_MTStartingLineCharacter;

@Service
public class ConversionMxToMt {
    private static final Logger logger = LoggerFactory.getLogger(ConversionMxToMt.class);
    public MxToMtFunction mtFunction;
    public DataSource dataSource;
    public HeaderMxToMt headerMxToMt;
    public HelperService helperService;
    private final Sc_mappingRepositry scMappingRepositry;

    public ConversionMxToMt(MxToMtFunction mtFunction, DataSource dataSource, HeaderMxToMt headerMxToMt, HelperService helperService, Sc_mappingRepositry scMappingRepositry) {
        this.mtFunction = mtFunction;
        this.dataSource = dataSource;
        this.headerMxToMt = headerMxToMt;
        this.helperService = helperService;
        this.scMappingRepositry = scMappingRepositry;
    }

    private void traverseNodes(Node node, String currentPath, List<String> pathsAndValues) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            String nodeName = element.getNodeName();
            if (nodeName.contains(":"))
                nodeName = nodeName.split(":")[1];
            if (nodeName.equals("Body")) {
                nodeName = "Envelope";
            }
            if (nodeName.equals("DataPDU"))
                nodeName = "";
            String newPath = currentPath.isEmpty() ? nodeName : currentPath + "/" + nodeName;
            NodeList childNodes = element.getChildNodes();
            boolean hasChildElements = false;
            for (int i = 0; i < childNodes.getLength(); i++) {
                Node child = childNodes.item(i);
                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    hasChildElements = true;
                    traverseNodes(child, newPath, pathsAndValues);
                }
            }
            if (!hasChildElements) {
                for (int i = 0; i < childNodes.getLength(); i++) {
                    Node child = childNodes.item(i);
                    if (child.getNodeType() == Node.TEXT_NODE && !child.getNodeValue().trim().isEmpty()) {
                        String value = child.getNodeValue().trim();
                        String pathEntry = newPath + " valeur : " + value;
                        if (node.getAttributes() != null && node.getAttributes().getLength() > 0) {
                            pathEntry += "--" + node.getAttributes().item(0).getTextContent();
                        }
                        if (!pathsAndValues.contains(pathEntry)) {
                            pathsAndValues.add(pathEntry);
                        }
                    }
                }
            }
        }
    }

    public List<String> getAllPathsAndValues(String filePath) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document;
        Path xmlPath = Paths.get(filePath);
        try (FileInputStream is = new FileInputStream(xmlPath.toFile())) {
            document = builder.parse(is);
            document.getDocumentElement().normalize();
        }

        List<String> pathsAndValues = new ArrayList<>();
        traverseNodes(document.getDocumentElement(), "", pathsAndValues);
        return pathsAndValues;
    }

    public void convertMxToMt(String inputPath, String outputPath) throws Exception {
        helperService.getDataOfREASONCODE();
        helperService.getDataOfCOUNTRYCODE();
        helperService.getDataOfExternalOrganisationIdentification1Code();
        helperService.getDataOfExternalPersonIdentification1Code();
        helperService.getDataOfClearingSystemCode();

        String fullXml = Files.readString(Paths.get(inputPath));
        List<String> pathsAndValues = getAllPathsAndValues(inputPath);
        String mtHeader = headerMxToMt.headerMx_MtFinal(pathsAndValues);
        List<String> pathsAndValuesv2 = new ArrayList<>();

        Map<String, String> allPathValues = new HashMap<>();
        Set<String> uniqueTagsAndValues = new HashSet<>(); // Utiliser un Set pour éviter les doublons
        Map<String, String> tagAndValues = new HashMap<>();
        Set<String> added79Tags = new HashSet<>(); // Pour suivre les tags :79 ajoutés

        boolean isCtry50K = false;
        boolean isAdrLine50K = false;
        boolean isName50K = false;

        boolean isCtry59 = false;
        boolean isAdrLine59 = false;
        boolean isName59 = false;

        boolean is53A = true;

        boolean isSetAcct_103 = false;

        boolean isAdrLine103 = false;
        boolean isCtry103 = false;
        boolean isName103 = false;
        boolean isCtry59103 = false;
        String ChrgBr = "";
        String ChrgBr103Retn = "";
        boolean isCtry50202Cove = false;
        boolean isCtry59202Cove = false;


        List<InstructionForNextAgent1> InstrInf = new ArrayList<>();
        List<InstructionForNextAgent1> InstrInf202Core = new ArrayList<>();
        List<InstructionForNextAgent1> list = null;

        List<String> AdrLines103 = new ArrayList<>();
        List<String> AdrLines10359 = new ArrayList<>();
        List<String> AdrLines20250Cove = new ArrayList<>();
        List<String> AdrLines20259Cove = new ArrayList<>();
        String CtryResDbtr = "";
        String CtryResCdtr = "";
        String currency202Return = "";
        boolean existSttlmAcct =  false;
// theses variables are used next for POSTC007
        String ClrSysId_Cd = "";
        String ClrSysMmbId_MmbId = "";
        String BIC = "";
        String ClrSysId_Cd_58 = "";
        String ClrSysMmbId_MmbId_58 = "";
        String BIC_58 = "";
        String isCtry50103Rtn = "";
        for (String entry : pathsAndValues) {
            String[] parts = entry.split(" valeur : ", 2);
            if (parts.length == 2) {
                String path = parts[0].trim();
                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine"))
                    isAdrLine50K = true;
                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Ctry"))
                    isCtry50K = true;
                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Nm"))
                    isName50K = true;

                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine"))
                    isAdrLine59 = true;
                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Ctry"))
                    isCtry59 = true;
                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm"))
                    isName59 = true;

//                if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry")) {
//                    isCtry50103Rtn = value;
//                }

                String value = parts[1].trim();
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf") && !value.contains("/FIN53/"))
                    is53A = false;

                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf"))
                    InstrInf.add(new InstructionForNextAgent1(value));

                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf"))
                    InstrInf202Core.add(new InstructionForNextAgent1(value));

                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Ctry")) {
                    isCtry103 = true;
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/AdrLine")) {
                    isAdrLine103 = true;
                    AdrLines103.add(value);
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/AdrLine")) {
                    AdrLines10359.add(value);
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Nm"))
                    isName103 = true;
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Ctry"))
                    isCtry59103 = true;
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgBr"))
                    ChrgBr = value;

                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/CtryOfRes"))
                    CtryResCdtr = value;
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/CtryOfRes"))
                    CtryResDbtr = value;

                if (path.equals("Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt"))
                    ChrgBr103Retn = value;

                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Ctry")) {
                    isCtry50202Cove = true;
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine")) {
                    AdrLines20250Cove.add(value);
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Ctry")) {
                    isCtry59202Cove = true;
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine")) {
                    AdrLines20259Cove.add(value);
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrBkSttlmAmt") || path.equals("Envelope/Document/PmtRtr/TxInf/RtrdIntrBkSttlmAmt")) {
                    currency202Return = value.split("--")[1];
                }
                if (path.equals("Envelope/Document/PmtRtr/TxInf/IntrBkSttlmAmt"))
                    currency202Return = value.split("--")[1];
                if (path.startsWith("Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct")) {
                    existSttlmAcct = true;
                }

                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd")) {
                    ClrSysId_Cd  = value;
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/MmbId")) {
                    ClrSysMmbId_MmbId = value;
                }
                if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI")) {
                    BIC = value;
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/ClrSysMmbId/ClrSysId/Cd")) {
                    ClrSysId_Cd_58 = value;
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/ClrSysMmbId/MmbId")) {
                    ClrSysMmbId_MmbId_58 = value;
                }
                if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/BICFI")) {
                    BIC_58 = value;
                }
                allPathValues.put(path, value);
            }
        }

//        delete some paths 103 core:
        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
        }


//        delete some paths for 103 return
// tag 50
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
        }
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
        }
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine");
        }

//        for tag 52
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
        }

//        for tag 56
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
        }

//      tag 57

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
        }

//        tag 59

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Pty/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Pty/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
        }


        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
        }

//        delete some paths for 202 core
//        tag 56

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
        }

//        for tag 52

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/AdrLine");
        }


//      for tag 57
        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
        }

//        for tag 58

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/AdrLine");
        }

//        for message 202 cove
//        for tag 50
        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Nm");
        }

//        for tag 52
        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
        }

//        for tag 56
        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
        }

//        for tag 57

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/Nm");
        }

//        for tag 59

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/AnyBIC")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Ctry")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Nm");
        }

        if (allPathValues.containsKey("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine")) {
            allPathValues.remove("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Nm");
        }

//        for message type 202 return

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id")) {
            allPathValues.remove("Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
            allPathValues.remove("Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
        }

        if (allPathValues.containsKey("Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN")) {
            allPathValues.remove("Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
        }

//        for message type 202 return
//        for tag 52
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
        }

//        for tag 58
        if (allPathValues.containsKey("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/BICFI")) {
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/Nm");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Ctry");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
            allPathValues.remove("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
        }

//        precondition
        boolean canTranslate = canTranslate(currency202Return, fullXml);
            if (canTranslate) {
                for (Map.Entry<String, String> entry : allPathValues.entrySet()) {
                    pathsAndValuesv2.add(entry.getKey() + " valeur : " + entry.getValue());
                }
            }


//        this is an exception case for tag 77B
        String fullXmlTemp = fullXml;
        List<RegulatoryReporting3> regulatory = null;
        if (fullXmlTemp.contains("RgltryRptg>")) {
            regulatory = new ArrayList<>();
        }
        while (fullXmlTemp.contains("<RgltryRptg>")) {
            String RgltryRptg = fullXmlTemp.split("<RgltryRptg>")[1].split("</RgltryRptg>")[0];
            fullXmlTemp = fullXmlTemp.replaceAll("<RgltryRptg>" + RgltryRptg + "</RgltryRptg>", "");
            List<StructuredRegulatoryReporting3> dtls = new ArrayList<>();
            while (RgltryRptg.contains("<Dtls>")) {
                String Dtls = RgltryRptg.split("<Dtls>")[1].split("</Dtls>")[0];
                RgltryRptg = RgltryRptg.replaceAll("<Dtls>" + Dtls + "</Dtls>", "");
                StructuredRegulatoryReporting3 structured = new StructuredRegulatoryReporting3();
                List<String> infos = new ArrayList<>();
                while (Dtls.contains("<Inf>")) {
                    String Inf = Dtls.split("<Inf>")[1].split("</Inf>")[0];
                    Dtls = Dtls.replaceAll("<Inf>" + Inf + "</Inf>", "");
                    infos.add(Inf);
                }
                structured.setInf(infos);
                String Tp = "";
                if (Dtls.contains("<Tp>"))
                    Tp = Dtls.split("<Tp>")[1].split("</Tp>")[0];
                String Cd = "";
                if (Dtls.contains("<Cd>"))
                    Cd = Dtls.split("<Cd>")[1].split("</Cd>")[0];
                structured.setTp(Tp);
                structured.setCd(Cd);
                dtls.add(structured);
            }
            regulatory.add(new RegulatoryReporting3(null, null, dtls));
        }

        while (fullXmlTemp.contains(":RgltryRptg>")) {
            int ind = fullXmlTemp.indexOf(":RgltryRptg>") - 1;
            String pref = "";
            while(fullXmlTemp.charAt(ind) != '<') {
                pref = fullXmlTemp.charAt(ind) + pref;
                ind--;
            }
            String RgltryRptg = fullXmlTemp.split("<" +  pref +":RgltryRptg>")[1].split("</" + pref + ":RgltryRptg>")[0];
            fullXmlTemp = fullXmlTemp.replaceAll("<" + pref + ":RgltryRptg>" + RgltryRptg + "</" + pref + ":RgltryRptg>", "");
            List<StructuredRegulatoryReporting3> dtls = new ArrayList<>();
            while (RgltryRptg.contains(":Dtls>")) {
                String Dtls = RgltryRptg.split("<" + pref + ":Dtls>")[1].split("</"+pref+":Dtls>")[0];
                RgltryRptg = RgltryRptg.replaceAll("<"+pref+":Dtls>" + Dtls + "</"+pref+":Dtls>", "");
                StructuredRegulatoryReporting3 structured = new StructuredRegulatoryReporting3();
                List<String> infos = new ArrayList<>();
                while (Dtls.contains(":Inf>")) {
                    String Inf = Dtls.split("<"+pref+":Inf>")[1].split("</"+pref+":Inf>")[0];
                    Dtls = Dtls.replaceAll("<"+pref+":Inf>" + Inf + "</"+pref+":Inf>", "");
                    infos.add(Inf);
                }
                structured.setInf(infos);
                String Tp = "";
                if (Dtls.contains(":Tp>"))
                    Tp = Dtls.split("<"+pref+":Tp>")[1].split("</"+pref+":Tp>")[0];
                String Cd = "";
                if (Dtls.contains(":Cd>"))
                    Cd = Dtls.split("<"+pref+":Cd>")[1].split("</"+pref+":Cd>")[0];
                structured.setTp(Tp);
                structured.setCd(Cd);
                dtls.add(structured);
            }
            regulatory.add(new RegulatoryReporting3(null, null, dtls));
        }

        PartyIdentification135 Dbtr = null;
        if (!CtryResDbtr.isEmpty()) {
            Dbtr = new PartyIdentification135();
            Dbtr.setCtryOfRes(CtryResDbtr);
        }
        PartyIdentification135 Cdtr = null;
        if (!CtryResCdtr.isEmpty()) {
            Cdtr = new PartyIdentification135();
            Cdtr.setCtryOfRes(CtryResCdtr);
        }
        String MT77B = "";
        if (regulatory != null) {
            MT77B = MX_To_MTStartingLineCharacter(MX_To_MTRegulatoryReporting2(regulatory, Dbtr, Cdtr));
        }

        String msgType = "";

        String MsgDefIdr = "";
        if (fullXml.contains(":MsgDefIdr>")) {
            String temp[] = fullXml.split(":MsgDefIdr>");
            MsgDefIdr = temp[1].substring(0, temp[1].indexOf("</"));
        } else {
            MsgDefIdr = fullXml.split("<MsgDefIdr>")[1].split("</MsgDefIdr>")[0];
        }
        String msg = "";
//        handle the type of message
        if (mtHeader.contains("{2:")) {
            msg = mtHeader.substring(mtHeader.indexOf("{2:") + 4, mtHeader.indexOf("{2:") + 7);
            System.out.println("type of message is " + msg);
            if (msg.equals("299") || msg.equals("199"))
                msgType = "Pacs002";
            if (MsgDefIdr.toLowerCase().contains("pacs.008") || MsgDefIdr.toLowerCase().contains("pacs008")) {
                msgType = "Pacs.008.001.08";
            } else if (MsgDefIdr.toLowerCase().contains("pacs004") || MsgDefIdr.toLowerCase().contains("pacs.004")) {
                msgType = "Pacs004.001.09";
            } else if (MsgDefIdr.toLowerCase().contains("pacs009") || MsgDefIdr.toLowerCase().contains("pacs.009")) {
                msgType = "Pacs.009.001.08";
            }
        }


        String Value56a = "";
        String Value57a = "";
        String tag56a = "";
        String tag57a = "";
        String tag58a = "";
        String Value58a = "";

        for (String entry : new ArrayList<>(pathsAndValuesv2)) {
            String[] parts = entry.split(" valeur : ", 2);
            if (parts.length == 2) {
                String path = parts[0].trim();
                String value = parts[1].trim();
                String function = null;
                String tag = null;
                if (msgType.equals("Pacs.009.001.08")) {
                    if (msg.equals("103")) {
                        tagAndValues.put("23B", "CRED");
                    }
                    if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf") && !InstrInf202Core.isEmpty()) {
                        String BICFI = MX_To_MT53A(InstrInf202Core);
                        if (BICFI != null && !BICFI.isEmpty())
                            tag = "53A";
                        else
                            tag = "53B";
                    }

                    if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine") && !isCtry50202Cove) {
                        PartyIdentification135 party = new PartyIdentification135();
                        PostalAddress24 pst = new PostalAddress24();
                        pst.setAdrLine(AdrLines20250Cove);
                        party.setPstlAdr(pst);
                        boolean is50F = MX_To_MTAddressLineType(party);
                        if (!is50F) {
                            tag = "50K";
                        }
                    } else if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Nm") && !isCtry50202Cove) {
                        tag = "50K";
                    }

                    if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine") && !isCtry59202Cove) {
                        PartyIdentification135 party = new PartyIdentification135();
                        PostalAddress24 pst = new PostalAddress24();
                        pst.setAdrLine(AdrLines20259Cove);
                        party.setPstlAdr(pst);
                        boolean is59F = MX_To_MTAddressLineType(party);
                        if (!is59F) {
                            tag = "59";
                        }
                    } else if (path.equals("Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Nm") && !isCtry59202Cove) {
                        tag = "59";
                    }
                }

                if (msgType.equals("Pacs.008.001.08")) {
                    tagAndValues.put("23B", "CRED");
//                    should be handled manually thre is no way
                    if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgsInf/Amt")) {
                        if (ChrgBr.equals("DEBT")) {
                            tag = "71G";
                            function = "convert_71G_Pacs_008_001_08";
                        } else {
                            tag = "71F";
                            function = "convert_71F_Pacs_008_001_08";
                        }
                    }

                    if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf") && !InstrInf.isEmpty()) {
                        if (existSttlmAcct) {
                            String BICFI = MX_To_MT53A(InstrInf);
                            if (BICFI != null && !BICFI.isEmpty())
                                tag = "53A";
                            else
                                tag = "53B";
                        } else {
                            tag = "72";
                            function = "convert_72_Pacs_008_001_08";
                        }
                    }

                    if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/AdrLine") && !isCtry103) {
                        PartyIdentification135 party = new PartyIdentification135();
                        PostalAddress24 pstlAdr = new PostalAddress24();
                        pstlAdr.setAdrLine(AdrLines103);
                        party.setPstlAdr(pstlAdr);
                        boolean isStructured = MX_To_MTAddressLineType(party);
                        if (!isStructured || AdrLines103.get(0).equals("NOTPROVIDED")) {
                            tag = "50K";
                        }
                    } else if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Nm") && !isCtry103) {
                        tag = "50K";
                    }
                    if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/AdrLine") && !isCtry59103) {
                        PartyIdentification135 party = new PartyIdentification135();
                        PostalAddress24 pstlAdr = new PostalAddress24();
                        pstlAdr.setAdrLine(AdrLines10359);
                        party.setPstlAdr(pstlAdr);
                        boolean isStructured = MX_To_MTAddressLineType(party);
                        if (!isStructured || AdrLines10359.get(0).equals("NOTPROVIDED")) {
                            tag = "59";
                        }
                    } else if (path.equals("Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Nm") && !isCtry59103) {
                        tag = "59";
                    }

                    if (path.equals("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf") && !is53A)
                        tag = "53B";
                }

                if (msgType.equals("Pacs004.001.09")) {

                    if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrRsnInf/Rsn/Cd") || path.equals("Envelope/Document/PmtRtr/TxInf/RtrRsnInf/Rsn/Cd")) {
                        tag = "72";
                        if (msg.equals("103")) {
                            function = "convert_72";
                        } else {
                            function = "convert_72_Pacs_004_001_09";
                        }
                    }

                    if (path.contains("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt")) {
                        if (msg.equals("103")) {
                            tag = "50";
                        } else {
                            tag = "52";
                        }
                        Sc_mapping ans = getFunctionForTagAndPath(tag, path);
                        function = ans.getFunction();
                        tag = ans.getTag();
                    }

                    if (path.equals("Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt")) {
                        if (ChrgBr103Retn.equals("DEBT")) {
                            tag = "71G";
                            function = "convert_71G";
                        } else {
                            tag = "71F";
                            function = "convert_71F";
                        }
                    }

                    if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine") && !isCtry59) {
                        PartyIdentification135 party = new PartyIdentification135();
                        party.setNm(mtFunction.getValueByPath(pathsAndValues, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm"));
                        PostalAddress24 pst = new PostalAddress24();
                        pst.setAdrLine(mtFunction.getValueByPath2(pathsAndValues, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine"));
                        party.setPstlAdr(pst);
                        boolean is59 = MX_To_MTAddressLineType(party);
                        if (!is59 || pst.getAdrLine().get(0).equals("NOTPROVIDED"))
                            tag = "59";
                    } else if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm") && !isCtry59) {
                        tag = "59";
                        function = "convert_59_Pacs004_001_09";
                    }

                    if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine") && !isCtry50K) {
                        PartyIdentification135 party = new PartyIdentification135();
                        party.setNm(mtFunction.getValueByPath(pathsAndValues, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm"));
                        PostalAddress24 pst = new PostalAddress24();
                        pst.setAdrLine(mtFunction.getValueByPath2(pathsAndValues, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine"));
                        party.setPstlAdr(pst);
                        boolean is50F = MX_To_MTAddressLineType(party);
                        if (!is50F || pst.getAdrLine().get(0).equals("NOTPROVIDED"))
                            tag = "50K";
                    } else if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Nm") && !isCtry50K) {
                        tag = "50K";
                        function = "convert_50a_Pacs004_001_09";
                    }

                    if (path.contains("Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt")) {
                        if (msg.equals("103")) {
                            tag = "59";
                        } else {
                            tag = "58";
                        }

                        Sc_mapping ans = getFunctionForTagAndPath(tag, path);
                        function = ans.getFunction();
                        tag = ans.getTag();
                    }

                    if (path.equals("Envelope/Document/PmtRtr/TxInf/RtrRsnInf/Rsn/Cd")) {
                        if  (msg.equals("103")) {
                            tag = "72";
                            function = "convert_72";
                        } else {
                            tag = "72";
                            function = "convert_72_Pacs_004_001_09";
                        }
                    }

                }

                if (function == null) {
                    System.out.println("the path is " + path);
                    Sc_mapping ans = getFunctionForPath(path, msgType);
                    if (ans != null) {
                        function = ans.getFunction();
                        if (tag == null)
                            tag = ans.getTag();
                    }
                }

                try {
                    String result = (!"copy".equals(function)) ? applyFunction(function, pathsAndValues) : value;
                    if (result == null || result.isEmpty())
                        continue;
//                    postcondition for 103 core
//                    postc004
                    if (msgType.equals("Pacs.008.001.08")) {
                        if (tag.equals("50K"))
                            result = MX_To_MTStartingLineCharacter(result);
                        if (tag.equals("59"))
                            result = MX_To_MTStartingLineCharacter(result);
//                    POSTC007
                        if (tag.contains("56")) {
                            Value56a = result;
                            tag56a = tag;
                        }
                        if (tag.contains("57")) {
                            Value57a = result;
                            tag57a = tag;
                        }
//                        POSTC008
                        if (tag.equals("72") || tag.equals("77B") ||tag.equals("70") || tag.equals("59F") || tag.equals("59") || tag.equals("50F") || tag.equals("50K") || tag.equals("52D") || tag.equals("53D") || tag.equals("54D") || tag.equals("55D") || tag.equals("56D")) {
                            result = MX_To_MTEmptyLine(tag, result);
                        }
                    }

//                    postcondition 202cove
                    if (msgType.equals("Pacs.009.001.08")) {
                        if (tag.contains("56") && !tag.contains("COVE")) {
                            tag56a = tag;
                            Value56a = result;
                        }

                        if (tag.contains("57") && !tag.contains("COVE")) {
                            tag57a = tag;
                            Value57a = result;
                        }

                        if (tag.contains("58") && !tag.contains("COVE")) {
                            tag58a = tag;
                            Value58a = result;
                        }

                        if (tag.equals("70") || tag.equals("72COVE") || tag.equals("50K") || tag.equals("56DCOVE") || tag.equals("57DCOVE") || tag.equals("59") || tag.equals("52D") || tag.equals("52DCOVE") || tag.equals("52D") || tag.equals("53D") || tag.equals("54D") || tag.equals("56D") || tag.equals("57D") || tag.equals("58D") || tag.equals("72")) {
                            result = MX_To_MTStartingLineCharacter(result);
                        }

                        if (tag.equals("70") || tag.equals("59") || tag.equals("59F") || tag.equals("50F") || tag.equals("50K") || tag.contains("52D") || tag.equals("53D") || tag.equals("54D") || tag.contains("56D") || tag.contains("57D") || tag.equals("58D") || tag.contains("72")) {
                            result = MX_To_MTEmptyLine(tag, result);
                        }
                    }

//                    POST CONDITION FOR 103 RETURN OR 202 RETURN

                    if (msgType.equals("Pacs004.001.09")) {
                        if (tag.equals("72") || tag.equals("52D") || tag.equals("56D") || tag.equals("57D") || tag.equals("58D")) {
                            result = MX_To_MTStartingLineCharacter(result);
                        }
                        if (tag.equals("52D") || tag.equals("53D") || tag.equals("54D") || tag.equals("56D") || tag.equals("57D") || tag.equals("58D") || tag.equals("72")) {
                            result = MX_To_MTEmptyLine(tag, result);
                        }
                    }

                    tagAndValues.put(tag, result);
                    if ("79".equals(tag)) {
                        String trimmedValue = value.trim(); // Éliminer les espaces
                        if (added79Tags.add(trimmedValue)) { // Vérification des doublons
                            uniqueTagsAndValues.add(":" + tag + ":" + result);
                            logger.debug("Ajout du tag : {} avec valeur : {}", tag, result);
                        }
                    } else if (tag != null && "13c".equals(tag.toLowerCase())) {
                        // If the tag is "13c", ensure it's added and then skip processing for removal.
                        if (!uniqueTagsAndValues.contains(":" + tag + ":" + result)) {
                            uniqueTagsAndValues.add(":" + tag + ":" + result);
                        }
                        logger.info("Keeping entry for tag 13c: " + entry);
                    } else {
                        if (!uniqueTagsAndValues.contains(":" + tag + ":" + result)) {
                            uniqueTagsAndValues.add(":" + tag + ":" + result);
                        }
//                        uniqueTagsAndValues.add(":" + tag + ":" + result);
                    }
                } catch (Exception e) {
                    logger.error("Erreur dans la fonction de transformation pour le path {} : {}", path, e.getMessage());
                }
            }
        }

//        FOR POSTC007 + POST003
        if (Value56a != null && !Value56a.isEmpty() && (Value56a.startsWith("//FW") || Value56a.startsWith("//RT"))) {
            if (Value57a != null && !Value57a.isEmpty() && (Value57a.startsWith("//FW") || Value57a.startsWith("//RT"))) {
                String ClrSysMmbIdCD = ClrSysId_Cd;
                String ClrSysMmbIdMmbId = ClrSysMmbId_MmbId;
                BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();
                if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
                    ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
                    if (ClrSysMmbIdMmbId != null) {
                        clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
                    }
                    if (ClrSysMmbIdCD != null) {
                        ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
                        clrSysId.setCd(ClrSysMmbIdCD);
                        clrSysMmbId.setClrSysId(clrSysId);
                    }
                    pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());
                    pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
                    pathAgentIn.getFinInstnId().setBICFI(BIC);
                }
                String tag57Value = MX_To_MTClearingIdentifier(pathAgentIn);
                if (tag57Value != null && (tag57Value.isEmpty() && tag57Value.startsWith("//FW"))) {
                    if (tag57a.equals("57A")) {
                        Value57a = Value57a.substring(Value57a.split("\n")[0].length() + 1);
                    } else if (tag57a.equals("57D")) {
                        if (Value57a.split("\n")[1].startsWith("//")) {
                            Value57a = Value57a.substring(Value57a.split("\n")[0].length() + 1);
                        } else {
                            if (!tag57Value.isEmpty()) {
                                Value57a = Value57a.substring(Value57a.split("\n")[0].length() + 1);
                                Value57a = tag57Value + "\n" + Value57a;
                            }
                        }
                    }
                } else {
                    Value57a = Value57a.substring(Value57a.split("\n")[0].length() + 1);
                    Value57a = tag57Value + "\n" + Value57a;
                }
                tagAndValues.put(tag57a, Value57a);
            }
//            FOR POSTC004 202COVE
            if (Value58a != null && !Value58a.isEmpty() && (tag58a.equals("58A") || tag58a.equals("58D")) && (Value58a.startsWith("//FW") || Value58a.startsWith("//RT"))) {
                String ClrSysMmbIdCD = ClrSysId_Cd_58;
                String ClrSysMmbIdMmbId = ClrSysMmbId_MmbId_58;
                BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();
                if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
                    ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
                    if (ClrSysMmbIdMmbId != null) {
                        clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
                    }
                    if (ClrSysMmbIdCD != null) {
                        ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
                        clrSysId.setCd(ClrSysMmbIdCD);
                        clrSysMmbId.setClrSysId(clrSysId);
                    }
                    pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());
                    pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
                    pathAgentIn.getFinInstnId().setBICFI(BIC_58);
                    String tag58Value = MX_To_MTClearingIdentifier(pathAgentIn);
                    if (tag58Value != null || (tag58Value.isEmpty() || tag58Value.startsWith("//FW"))) {
                        if (tag58a.equals("58A")) {
                            Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                        } else if (tag58a.equals("58D")) {
                            if (Value58a.split("\n")[1].startsWith("//")) {
                                Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                            } else {
                                if (!tag58Value.isEmpty()) {
                                    Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                                    Value58a = tag58Value + "\n" + Value58a;
                                }
                            }
                        }
                    } else {
                        Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                        Value58a = tag58Value + "\n" + Value58a;
                    }
                    tagAndValues.put(tag58a, Value58a);
                }
            }
        }

//        FOR POST005
        if (Value56a == null || Value56a.isEmpty() || (Value56a.startsWith("/") && !Value56a.startsWith("//FW") && !Value56a.startsWith("//RT"))) {
            if (Value57a.startsWith("//FW") || Value57a.startsWith("//RT")) {
                if ((tag58a.equals("58A") || tag58a.equals("58D")) && (Value58a.startsWith("//FW") || Value58a.startsWith("//RT"))) {
                    String ClrSysMmbIdCD = ClrSysId_Cd_58;
                    String ClrSysMmbIdMmbId = ClrSysMmbId_MmbId_58;
                    BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();
                    if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
                        ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
                        if (ClrSysMmbIdMmbId != null) {
                            clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
                        }
                        if (ClrSysMmbIdCD != null) {
                            ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
                            clrSysId.setCd(ClrSysMmbIdCD);
                            clrSysMmbId.setClrSysId(clrSysId);
                        }
                        pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());
                        pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
                        pathAgentIn.getFinInstnId().setBICFI(BIC_58);
                        String tag58Value = MX_To_MTClearingIdentifier(pathAgentIn);
                        if (tag58Value != null || (tag58Value.isEmpty() || tag58Value.startsWith("//FW"))) {
                            if (tag58a.equals("58A")) {
                                Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                            } else if (tag58a.equals("58D")) {
                                if (Value58a.split("\n")[1].startsWith("//")) {
                                    Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                                } else {
                                    if (!tag58Value.isEmpty()) {
                                        Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                                        Value58a = tag58Value + "\n" + Value58a;
                                    }
                                }
                            }
                        } else {
                            Value58a = Value58a.substring(Value58a.split("\n")[0].length() + 1);
                            Value58a = tag58Value + "\n" + Value58a;
                        }
                        tagAndValues.put(tag58a, Value58a);
                    }
                }
            }
        }
//        FOR POSTCO004 103 RETURN OR 202 RETURN
        if (msgType.equals("Pacs004.001.09")) {
            if (tagAndValues.containsKey("56A") || tagAndValues.containsKey("56D")) {
                if (!tagAndValues.containsKey("57A") && !tagAndValues.containsKey("57D")) {
                    tagAndValues.put("57D", "NOTPROVIDED\nNOTPROVIDED");
                }
            }
        }
        // Trie des tags selon l'ordre défini dans la table mt_struct
        List<String> sortedTags = new ArrayList<>(uniqueTagsAndValues);
        List<ResultMX> resultMXList = new ArrayList<>();

        for (Map.Entry<String, String> entry : tagAndValues.entrySet()) {
            int ordred = getOrderFromMtStruct(entry.getKey(), msgType);
            resultMXList.add(new ResultMX(entry.getKey(), ordred));
        }

        resultMXList.sort(Comparator.comparing(ResultMX::getOrdre));

//        sortedTags.sort(Comparator.comparingInt(tagLine -> getOrderFromMtStruct(extractTag(tagLine))));
        System.out.print("*************sortedTags******************************");
        System.out.print(sortedTags);
        StringBuilder mtMessageBuilder = new StringBuilder();
        if (mtHeader != null && !mtHeader.isEmpty()) {
            mtMessageBuilder.append(mtHeader).append("\n");
        }
        // Ajouter une accolade ouvrante avant le bloc de tags
        mtMessageBuilder.append("{4:\n");

        for (ResultMX tagValue : resultMXList) {
//            should be handled manually there is no way
            if (tagValue.getTag().equals("13C")) {
                String[] values = tagAndValues.get(tagValue.getTag()).split("\n");
                for (String value : values) {
                    mtMessageBuilder.append(":13C:" + value).append("\n");
                }
            } else if (tagValue.getTag().equals("23E")) {
                String[] values = tagAndValues.get(tagValue.getTag()).split("\n");
                for (String value : values) {
                    mtMessageBuilder.append(":23E:" + value).append("\n");
                }
            } else if (tagValue.getTag().equals("71F")) {
                String[] values = tagAndValues.get(tagValue.getTag()).split("\n");
                for (String value : values) {
                    mtMessageBuilder.append(":71F:" + value).append("\n");
                }
            } else {
                String tagTemp = tagValue.getTag();
                mtMessageBuilder.append(":" + tagValue.getTag().replaceAll("COVE", "") + ":" + tagAndValues.get(tagTemp)).append("\n");
            }
        }

        if (!MT77B.isEmpty()) {
            mtMessageBuilder.append(":77B:" + MT77B).append("\n");
        }
        // Ajout de la accolade de fin
        mtMessageBuilder.append("}");
        Files.writeString(Paths.get(outputPath), mtMessageBuilder.toString());
    }

    private String extractTag(String tagLine) {
        if (tagLine.startsWith(":")) {
            int secondColon = tagLine.indexOf(":", 1);
            if (secondColon > 1) {
                return tagLine.substring(1, secondColon);
            }
        }
        return "ZZZ"; // pour mettre à la fin en cas d'erreur
    }

    private int getOrderFromMtStruct(String tag, String msgType) {
        System.out.println("the tag is " + tag + " : " + msgType);
        List<Sc_mapping> scMapping = scMappingRepositry.findByMsgTypeAndTagAndFunctionIsNotNull(msgType, tag);
        if (!scMapping.isEmpty()) {
            return scMapping.get(0).getOrdre();
        }
        return Integer.MAX_VALUE;
    }
    private boolean canTranslate(String currency, String fullXml) throws ParserConfigurationException, IOException, SAXException {
        String fullXmlTemp = fullXml;
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new org.xml.sax.InputSource(new StringReader(fullXmlTemp)));
        NodeList nodeList = document.getElementsByTagName("CdtTrfTxInf");
        System.out.println(nodeList.getLength());
        if (nodeList.getLength() > 1) {
            return false;
        }
        nodeList = document.getElementsByTagName("TxInf");
        if (nodeList.getLength() > 1)
            return false;



        if (currency.equals("XAU") || currency.equals("XAG") || currency.equals("XPD") || currency.equals("XPT")) {
            return false;
        }
        return true;
    }

    private String getTagsForPath(String path, String msgType) {
        String query = "SELECT TAG FROM sc_mapping WHERE PATH = ? and msg_type=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, path);
            stmt.setString(2, msgType);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("TAG");
        } catch (SQLException e) {
            logger.error("Erreur base de données pour le tag ({}): {}", path, e.getMessage());
        }
        return null;
    }

    private Sc_mapping getFunctionForPath(String path, String msgType) {
        Optional<Sc_mapping> result = scMappingRepositry.findByPathAndMsgTypeAndFunctionIsNotNull(path, msgType);
        if (result.isPresent()) {
            return result.get();
        }
        return null;
    }

    private Sc_mapping getFunctionForTagAndPath(String tag, String path) {
        Optional<Sc_mapping> result = scMappingRepositry.findByTagStartingWithAndPath(tag, path);
        if (result.isPresent()) {
            return result.get();
        }
        return null;
    }

    private String applyFunction(String functionName, List<String> list) {
        try {
            Class<?> clazz = mtFunction.getClass();
            Method method = clazz.getMethod(functionName, List.class);
            return (String) method.invoke(mtFunction, list);
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            logger.error("Erreur dans l'application de la fonction {}: {}", functionName, e.getMessage());
            return null;
        }

    }
}
