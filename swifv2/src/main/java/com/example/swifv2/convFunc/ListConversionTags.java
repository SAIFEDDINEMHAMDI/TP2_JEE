package com.example.swifv2.convFunc;


import ch.qos.logback.core.model.conditional.IfModel;
import com.example.swifv2.helper.Helper;
import com.example.swifv2.models.param.ConversionResult;
import com.example.swifv2.models.param.ScMappingMtToMx;
import com.example.swifv2.obectList.*;
import jakarta.servlet.http.Part;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.example.swifv2.convFunc.ConvertionFunction.*;


public class ListConversionTags {

	public static List<ConversionResult> ConvTag20(
			String msgType,
			String tag,
			String content,
			String value,
			List<ScMappingMtToMx> mappings,
			Document doc
	) {
		List<ConversionResult> results = new ArrayList<>();

		for (ScMappingMtToMx mapping : mappings) {
			ConversionResult res = new ConversionResult();
			res.setPath(mapping.getMxPath());
			res.setValue(value); // ou traitement spécifique selon mapping.getAttribut()
			res.setNiveau(mapping.getNiveau());
			results.add(res);
		}

		return results;
	}
	public static List<ConversionResult>  ConvTag13C(String tag, String mtType, String content, String input, List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();

		if (input == null) return results;

		String[] parts = input.split("/");
		for (int i = 1; i < parts.length; i++) {
			String code = parts[i];
			if (i + 1 < parts.length) {
				String value = parts[i + 1];
				switch (code) {
					case "SNDTIME":
					case "RNCTIME":
						String valeur = MT_To_MXTimeOffset(value);
						valeur = "0001-01-01T"+ valeur;
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "SNDTIME":
								case "RNCTIME":
									res.setValue(valeur);
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									results.add(res);
									break;
							}
						}
						i++; // sauter la valeur
						break;
					case "CLSTIME":
					case "TILTIME":
					case "FROTIME":
					case "REJTIME":
						ScMappingMtToMx val = getMappingByAttributeAndTag(code, mappings, "13C");
						valeur = MT_To_MXTimeOffset(value);
						res.setValue(valeur);
						res.setPath(val.getMxPath());
						res.setNiveau(val.getNiveau());
						results.add(res);
						break;
				}
			}
		}
		return results;
	}


	public static List<ConversionResult> ConvTag21(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		List<String> niveau = mappings.stream().map(ScMappingMtToMx::getNiveau).toList();
		List<String> mxpath = mappings.stream().map(ScMappingMtToMx::getMxPath).toList();
		for (ScMappingMtToMx mapping : mappings) {
			ConversionResult res = new ConversionResult();

			res.setPath(mapping.getMxPath());
			res.setValue(value);
			res.setNiveau(mapping.getNiveau());
			results.add(res);
		}

		return results;
	}

	public static List<ConversionResult> ConvTag72(String msgType, String tag, String content, String input,
												   List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();

		if (input == null || input.isEmpty())
			return results;

		input = input.strip();
		if (input.endsWith("/")) {
			input = input.substring(0, input.length() - 1);
		}

		String[] parts = input.split("/");

		for (int i = 1; i < parts.length; i++) {
			String code = parts[i];
			if (i + 1 < parts.length) {
				String value = parts[i + 1];

				switch (code) {
					case "REJT":
						results.add(
								new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/TxSts", "RJCT", "01.01.02.05"));
						i++;
						break;

					case "MREF":
						String cleanedMref = ConvertionFunction.TR007(value.replaceAll("[\\r\\n]+", " ").trim());

						results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlGrpInf/OrgnlMsgId",
								cleanedMref, "01.01.02.01.01"));

						results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlInstrId", cleanedMref,
								"01.01.02.02"));

						i++;
						break;

					case "TREF":
						results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlEndToEndId",
								ConvertionFunction.TR008(value.replaceAll("[\\r\\n]+", " ").trim()), "01.01.02.03"));
						i++;
						break;

					case "TEXT":
					case "AC04":
						StatusReasonInformation12 status = ConvertionFunction.MT_To_MXReject72(input);

						if (status != null && status.getRsn() != null) {
							if (status.getRsn().getCd() != null) {
								results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/Rsn/Cd",
										status.getRsn().getCd(), "01.01.02.06.01.01"));
							}
							if (status.getRsn().getPrtry() != null) {
								results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/Rsn/Prtry",
										status.getRsn().getPrtry(), "01.01.02.06.01.02"));
							}
						}

						if (status != null && status.getAddtlInf() != null) {
							for (String info : status.getAddtlInf()) {
								results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/AddtlInf",
										info.replaceAll("[\\r\\n]+", " ").trim(), "01.01.02.06.02"));
							}
						}
						i++;
						break;
				}
			}
		}

		return results;
	}

	public static List<ConversionResult> ConvTag72_103RETN(String tag, String mtType, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {
		String input = value.substring(0, value.length() - 1);

		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();

		String line3 = "";
		String line4 = "";
		String line5 = "";
		String[] lines = input.split("\\r?\\n");
		line3 = lines[2];
		line4 = lines[3];
		String InstructionID = extractFromPattern(line3, "/MREF/");
		System.out.println("line3 " + line3 + " InstructionID " + InstructionID);
		ScMappingMtToMx val;
		if (!InstructionID.isEmpty()) {
			val = getMappingByAttributeAndTag("MREF", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), InstructionID, val.getNiveau()));
		}

		InstructionID = extractFromPattern(line4, "/TREF/");
		if (!InstructionID.isEmpty()) {
			val = getMappingByAttributeAndTag("TREF", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), InstructionID, val.getNiveau()));
		}
		if (lines.length > 4) {
			line5 = lines[4];
			boolean has71F = content.contains(":71F:");
			boolean has71G = content.contains(":71G:");
			if (!has71G && !has71F) {
				String mtAmount = "";
				String currency = "";
				for (int x = 3; x <= 4 && x < lines.length; x++) {
					String line = lines[x].trim();
					mtAmount = ExtractPattern(line, "/CHGS/");
					if (mtAmount.length() > 0) {
						currency = mtAmount.substring(6, 9);
						mtAmount = mtAmount.substring(9);
						break;
					}
				}

				if (!mtAmount.isEmpty()) {
					ActiveOrHistoricCurrencyAndAmount ans = MT_To_MXCurrencyAmount(currency, mtAmount);
					val = getMappingByAttributeAndTag("CHGS", mappings, "72");
					results.add(new ConversionResult(val.getMxPath(), ans.getAmount(), val.getNiveau()));
					val = getMappingByAttributeAndTag("Name", mappings, "72");
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					val = getMappingByAttributeAndTag("AdressLine", mappings, "72");
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				}
			}
		}

		PaymentReturnReason6 returnInfo = MTToMXReturn72(value);

		if (returnInfo.getRsn() != null) {
			if (returnInfo.getRsn().getCd() != null) {
				val = getMappingByAttributeAndTag("reasonCd", mappings, "72");
				results.add(new ConversionResult(val.getMxPath(), returnInfo.getRsn().getCd(), val.getNiveau()));
			}
		}

		if (returnInfo.getAddtlInf() != null) {
			val = getMappingByAttributeAndTag("TEXT", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), returnInfo.getAddtlInf(), val.getNiveau()));
		}
		System.out.println("Contents of the 'results' : ");
		System.out.println(results);
		return results;
	}


	public static List<ConversionResult> ConvTag72_202RETN(String tag, String mtType, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<ConversionResult> result = new ArrayList<>();
		PaymentReturnReason6 returnInfo = MTToMXReturn72(value);
		String line3 = value.split("\n")[2];
		String InstructionID = extractFromPattern(line3, "/MREF/");
		System.out.println("line3 " + line3 + " InstructionID " + InstructionID);
		ScMappingMtToMx val;
		if (!InstructionID.isEmpty()) {
			val = getMappingByAttributeAndTag("MREF", mappings, "72");
			result.add(new ConversionResult(val.getMxPath(), InstructionID, val.getNiveau()));
		}

		if (returnInfo.getRsn() != null) {
			if (returnInfo.getRsn().getCd() != null) {
				val = getMappingByAttributeAndTag("reasonCd", mappings, "72");
				result.add(new ConversionResult(val.getMxPath(), returnInfo.getRsn().getCd(), val.getNiveau()));
			}
		}

		if (returnInfo.getAddtlInf() != null) {
			val = getMappingByAttributeAndTag("TEXT", mappings, "72");
			result.add(new ConversionResult(val.getMxPath(), returnInfo.getAddtlInf(), val.getNiveau()));
		}

		return result;
	}

	public static List<ConversionResult> ConvTagNull_103REJT(String msgType, String tag, String content, String input,
															 List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();

		// 1. Ajout de la date de création fictive
		results.add(new ConversionResult("Document/FIToFIPmtStsRpt/GrpHdr/CreDtTm", "9999-12-31T00:00:00+00:00",
				"01.01.01.02"));

		// 2. Message type d'origine
		String mtType = "";
		for (ScMappingMtToMx m : mappings) {
			if (m.getMtType() != null) {
				mtType = m.getMtType();
				break;
			}
		}

		results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlGrpInf/OrgnlMsgNmId", "MT" + mtType,
				"01.01.02.01.02"));

		// 3. Bloc 1 - BIC de l'émetteur
		String block1 = extractBlock(content, "1");
		if (block1 != null && block1.length() >= 15) {
			String tempS = block1.substring(3, 15);
			tempS = tempS.substring(0, 8) + tempS.substring(9); // suppression du caractère au 9e index
			results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/InstgAgt/FinInstnId/BICFI", tempS,
					"01.01.02.07.01.01"));
		}

		// 4. Bloc 2 - BIC du destinataire
		String block2 = extractBlock(content, "2");
		if (block2 != null && block2.length() >= 14) {
			String tempR = block2.substring(4, 16);
			tempR = tempR.substring(0, 8) + tempR.substring(9);
			results.add(new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/InstdAgt/FinInstnId/BICFI", tempR,
					"01.01.02.08.01.01"));
		}

		// 5. Bloc 3 - UETR
		String block3 = extractBlock(content, "3");
		if (block3 != null) {
			block3 += "}";
			block3 = block3.replaceAll("\\p{C}", ""); // caractères de contrôle
			String uetr = extractUetr(block3.trim());
			if (uetr != null) {
				results.add(
						new ConversionResult("Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlUETR", uetr, "01.01.02.04"));
			}
		}

		return results;
	}

	public static ScMappingMtToMx getMapping(String attribute, List<ScMappingMtToMx> mappings) {
		for (ScMappingMtToMx val : mappings) {
			if (val.getAttribut().equals(attribute))
				return val;
		}
		return null;
	}

	public static List<ConversionResult> ConvTag52_202Cov(String content, String input, List<ScMappingMtToMx> mappings,
														  Document doc, String msgType) {
		List<ConversionResult> results = new ArrayList<>();
		;

		String info52D = "";
		String info52A = "";

		if (input.startsWith(":52A:")) {
			String partyIdentifier52A = input.split("\n")[0];
			String BIC52A = info52A.split("\n")[1];
			if (partyIdentifier52A.startsWith("//") && !partyIdentifier52A.startsWith("//CH")
					&& !partyIdentifier52A.startsWith("//FW")) {
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier52A);

				ScMappingMtToMx val = getMapping("Cd", mappings);

				results.add(new ConversionResult(val.getMxPath(),
						data.getFinInstnId().getClrSysMmbId().getClrSysId().getCd(), val.getNiveau()));

				val = getMapping("MmbId", mappings);

				results.add(new ConversionResult(val.getMxPath(), data.getFinInstnId().getClrSysMmbId().getMmbId(),
						val.getNiveau()));

//           FinInstnId = writeMXClearingIdentifier(data, document);
//                DbtrAgt.appendChild(FinInstnId);
//           Debtor.appendChild(FinInstnId);
//           UndrlygCstmrCdtTrf.appendChild(Debtor);
			}

			if (!partyIdentifier52A.startsWith("//") || partyIdentifier52A.startsWith("//CH")) {
				CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier52A);

				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					ScMappingMtToMx val = getMapping("Id", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					ScMappingMtToMx val = getMapping("IBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					ScMappingMtToMx val = getMapping("Cd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
			}

//            DbtrAgt.appendChild(FinInstnId);

//                FinInstnId = document.createElement("FinInstnId");
//                DbtrAgt.appendChild(FinInstnId);
			ScMappingMtToMx val = getMapping("BICFI", mappings);
			results.add(new ConversionResult(val.getMxPath(), BIC52A, val.getNiveau()));

//        Element BICFI = document.createElement("BICFI");
//        BICFI.setTextContent(BIC52A);
//        FinInstnId.appendChild(BICFI);
//        CdtTrfTxInf.appendChild(UndrlygCstmrCdtTrf);
		}

		if (!info52D.isEmpty()) {
			String partyIdentifier52D = info52D.split("\n")[0].substring(5);
			String nameAndAddress = info52D.substring(partyIdentifier52D.length() + 6);

			if (partyIdentifier52D.startsWith("//") && !partyIdentifier52D.startsWith("//CH")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier52D);

				results.add(new ConversionResult(
						"Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/ClrSysMmbId/ClrSysId/Cd",
						ans.getFinInstnId().getClrSysMmbId().getClrSysId().getCd(), "01.01.02.04"));

				results.add(
						new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/ClrSysMmbId/MmbId",
								ans.getFinInstnId().getClrSysMmbId().getMmbId(), "01.01.02.04"));
			}

			if (!partyIdentifier52D.startsWith("//") || partyIdentifier52D.startsWith("//CH")) {
				CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier52D);

				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/Othr/Id/",
							ans.getId().getOthr().getId(), "01.01.02.04"));
				} else if (ans.getId().getIban() != null) {
					results.add(new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/Othr/IBAN/",
							ans.getId().getIban(), "01.01.02.04"));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					results.add(new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/Othr/SchmeNm/Cd",
							ans.getId().getOthr().getSchmeNm().getCd(), "01.01.02.04"));
				}
			}
			BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
					nameAndAddress);

			results.add(new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/Nm",
					ans.getFinInstnId().getNm(), "01.01.02.04"));

			for (int i = 0; i < ans.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
				results.add(
						new ConversionResult("Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/AdrLine",
								ans.getFinInstnId().getPstlAdr().getAdrLine().get(i), "01.01.02.04"));
			}
		}

		return results;
	}

	public static List<ConversionResult> ConvTag50_202Cov(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		String info50K = "";
		String info50F = "";
		String info50A = "";

		if (tag.startsWith(":50A:")) {
			info50A = value;
		}

		if (tag.startsWith(":50F:")) {
			info50F = value;
		}

		if (tag.startsWith(":50K:")) {
			info50K = value;
		}

		ScMappingMtToMx val;

		if (!info50A.isEmpty()) {
			String Account = info50A.split("\n")[0];
			String BIC = info50A.split("\n")[1];
			if (!Account.isEmpty()) {
				CashAccount38 ans = MT_To_MXPartyAccount(Account);
				val = getMapping("AccountOthr", mappings);
				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
				val = getMapping("Bic", mappings);
				results.add(new ConversionResult(val.getMxPath(), BIC, val.getNiveau()));

			}

			if (Account.isEmpty()) {
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("schmeNmCd", mappings);
				results.add(new ConversionResult(val.getMxPath(), "TXID", val.getNiveau()));
			}
		}

		if (!info50F.isEmpty()) {
			String partyIdentifier = info50F.split("\n")[0];
//        String nameAndAddress = info50F.substring(6 + partyIdentifier.length() + 5);

			if (!partyIdentifier.startsWith("/")) {
//                MT_To_MXFATFIdentification dorra khalfallah
			}
//            MT_To_MXFATFNameAndAddress dorra khalfalah
			if (partyIdentifier.startsWith("/")) {
				CashAccount38 ans = MT_To_MXPartyAccount(partyIdentifier);
				val = getMapping("AccountIBAN", mappings);
				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
			}
		}

		if (!info50K.isEmpty()) {
			String account50K = info50K.split("\n")[0];
//        String nameAndAddress = info50K.substring(6 + account50K.length() + 5);
			if (!account50K.isEmpty()) {
				CashAccount38 ans = MT_To_MXPartyAccount(account50K);
				val = getMapping("AccountOthr", mappings);
				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}

			}
			if (account50K.isEmpty()) {
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("schmeNmCd", mappings);
				results.add(new ConversionResult(val.getMxPath(), "TXID", val.getNiveau()));
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag59_202Cov(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		String info59F = "";
		String info59A = "";
		String info59 = "";

		if (tag.equals(":59:")) {
			info59 = value;
		}

		if (tag.startsWith(":59A:")) {
			info59A = value;
		}

		if (tag.startsWith(":59F:")) {
			info59F = value;
		}

		ScMappingMtToMx val;
		if (!info59.isEmpty()) {
			String account = info59.split("\n")[0];
			String nameAndAddress = info59.substring(account.length() + 1);
			if (!account.isEmpty()) {
				CashAccount38 ans = MT_To_MXPartyAccount(account);
				PartyIdentification135 fin = MT_To_MXPartyNameAndAddress(nameAndAddress);
				val = getMapping("Name", mappings);
				results.add(new ConversionResult(val.getMxPath(), fin.getNm(), val.getNiveau()));

				val = getMapping("AdressLine", mappings);
				for (int i = 0; i < fin.getPstlAdr().getAdrLine().size(); i++) {
					results.add(new ConversionResult(val.getMxPath(), fin.getPstlAdr().getAdrLine().get(i),
							val.getNiveau()));
				}

				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					val = getMapping("AccountOthr", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
			} else {
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("schmeNmCd", mappings);
				results.add(new ConversionResult(val.getMxPath(), "TXID", val.getNiveau()));
			}
		}

		if (!info59A.isEmpty()) {
			String Account59A = info59A.split("\n")[0];
			String AnyBic59A = info59A.split("\n")[1];
			if (!Account59A.isEmpty()) {
				CashAccount38 ans = MT_To_MXPartyAccount(Account59A);
				val = getMapping("AccountOthr", mappings);
				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
				val = getMapping("Bic", mappings);
				results.add(new ConversionResult(val.getMxPath(), AnyBic59A, val.getNiveau()));

			} else {
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

				val = getMapping("Bic", mappings);

				results.add(new ConversionResult(val.getMxPath(), AnyBic59A, val.getNiveau()));

			}
		}

		if (!info59F.isEmpty()) {
			String Account59F = info59F.split("\n")[0];
			String nameAndAddress = info59F.substring(Account59F.length() + 1);
			if (Account59F.isEmpty()) {
				CashAccount38 ans = MT_To_MXPartyAccount(Account59F);
				val = getMapping("AccountOthr", mappings);
				if (ans.getId().getOthr() != null && ans.getId().getOthr().getId() != null) {
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getId(), val.getNiveau()));
				} else if (ans.getId().getIban() != null) {
					val = getMapping("AccountIBAN", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getIban(), val.getNiveau()));
				}
				if (ans.getId().getOthr().getSchmeNm() != null) {
					val = getMapping("schmeNmCd", mappings);
					results.add(new ConversionResult(val.getMxPath(), ans.getId().getOthr().getSchmeNm().getCd(),
							val.getNiveau()));
				}
			} else {
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
			}
			BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
					nameAndAddress);
			val = getMapping("Name", mappings);
			results.add(new ConversionResult(val.getMxPath(), ans.getFinInstnId().getNm(), val.getNiveau()));

			val = getMapping("AdressLine", mappings);
			for (int i = 0; i < ans.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
				results.add(new ConversionResult(val.getMxPath(), ans.getFinInstnId().getPstlAdr().getAdrLine().get(i),
						val.getNiveau()));
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag50A_103Ret(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		if (!tag.startsWith("50A"))
			return results;
		String info57A = value;
		ScMappingMtToMx val = getMapping("AccountOthr", mappings);
		results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

		val = getMapping("schmeNmCd", mappings);
		results.add(new ConversionResult(val.getMxPath(), "TXID", val.getNiveau()));
		String AnyBic50A = info57A.split("\n")[1];
		val = getMapping("Bic", mappings);
		results.add(new ConversionResult(val.getMxPath(), AnyBic50A, val.getNiveau()));

		return results;
	}

	public static List<ConversionResult> ConvTag52_103Ret(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		ArrayList<String> contentFileArray = extrackBlock4(content);
		List<ConversionResult> results = new ArrayList<>();
		String info52A = "";
		String info52D = "";
		if (tag.startsWith("52A")) {
			info52A = value;
		}
		if (tag.startsWith("52D")) {
			info52D = value;
		}
		ScMappingMtToMx val;
		if (!info52A.isEmpty()) {
			String partyIdentifier52A = info52A.split("\n")[0];
			String BIC52A = "";
			if (!partyIdentifier52A.startsWith("/")) {
				BIC52A = info52A;
				partyIdentifier52A = "";
			} else {
				if (info52A.split("\n").length > 1)
					BIC52A = info52A.split("\n")[1];
			}
			if (partyIdentifier52A.startsWith("//") && !partyIdentifier52A.startsWith("//CH")
					&& !partyIdentifier52A.startsWith("//FW")) {
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier52A);
				val = getMapping("ClrSysMmbIdCD", mappings);
				results.add(new ConversionResult(val.getMxPath(),
						data.getFinInstnId().getClrSysMmbId().getClrSysId().getCd(), val.getNiveau()));

				val = getMapping("ClrSysMmbIdMmbId", mappings);

				results.add(new ConversionResult(val.getMxPath(), data.getFinInstnId().getClrSysMmbId().getMmbId(),
						val.getNiveau()));
			}
			if (!BIC52A.isEmpty()) {
				val = getMapping("Bic", mappings);
				results.add(new ConversionResult(val.getMxPath(), BIC52A, val.getNiveau()));
			}
		}

		if (!info52D.isEmpty()) {
			String partyIdentifier52D = info52D.split("\n")[0];
			String nameAndAddress = info52D.substring(partyIdentifier52D.length() + 1);

			if (!partyIdentifier52D.startsWith("/")) {
				nameAndAddress = info52A;
				partyIdentifier52D = "";
			}

			if (partyIdentifier52D.startsWith("//") && !partyIdentifier52D.startsWith("//CH")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier52D);
				writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
			}

			BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
					nameAndAddress);
			val = getMapping("Name", mappings);
			results.add(new ConversionResult(val.getMxPath(), data.getFinInstnId().getNm(), val.getNiveau()));

			val = getMapping("AdressLine", mappings);
			for (int i = 0; i < data.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
				results.add(new ConversionResult(val.getMxPath(),
						data.getFinInstnId().getPstlAdr().getAdrLine().get(i), val.getNiveau()));
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag56_103Ret(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		String info56A = "";
		String info56C = "";
		String info56D = "";
		if (tag.startsWith("56A")) {
			info56A = value;
		}
		if (tag.startsWith("56C")) {
			info56C = value;
		}
		if (tag.startsWith("56D")) {
			info56D = value;
		}
		List<ConversionResult> results = new ArrayList<>();

		ScMappingMtToMx val;
		if (!info56A.isEmpty()) {
			String partyIdentifier56A = info56A.split("\n")[0];
			String BIC56A = "";
			if (!partyIdentifier56A.startsWith("/")) {
				BIC56A = info56A;
				partyIdentifier56A = "";
			} else {
				if (info56A.split("\n").length > 1)
					BIC56A = info56A.split("\n")[1];
			}


			if (partyIdentifier56A.startsWith("//") && !partyIdentifier56A.startsWith("//CH")
					&& !partyIdentifier56A.startsWith("//FW") && !partyIdentifier56A.startsWith("/RT")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier56A);
				writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
			}
			if (!BIC56A.isEmpty()) {
				val = getMapping("Bic", mappings);
				results.add(new ConversionResult(val.getMxPath(), BIC56A, val.getNiveau()));
			}
		}

		if (!info56C.isEmpty()) {
			String partyIdentifier56C = info56C.split("\n")[0];
			if (partyIdentifier56C.startsWith("//") && !partyIdentifier56C.startsWith("//CH")) {
				if (isMTClearingSystemCodeInList(partyIdentifier56C)) {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier56C);
					writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					val = getMapping("AdressLine", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				} else {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingSystemToNameAndAddressLine(
							partyIdentifier56C);
					writeMT_To_MXClearingSystemToNameAndAddressLine(ans, results, mappings);
				}
			}

			if (!partyIdentifier56C.startsWith("//") || partyIdentifier56C.startsWith("//CH")) {
				val = getMapping("Name", mappings);
				results.add(new ConversionResult(val.getMxPath(), partyIdentifier56C, val.getNiveau()));

				val = getMapping("AdressLine", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
			}
		}

		if (!info56D.isEmpty()) {
			String partyIdentifier56D = info56D.split("\n")[0];
			String NameAddress = "";
			if (!partyIdentifier56D.startsWith("/")) {
				NameAddress = info56D;
				partyIdentifier56D = "";
			} else {
				NameAddress = info56D;
			}

			if (partyIdentifier56D.startsWith("//") && !partyIdentifier56D.startsWith("//CH")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier56D);
				writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
			}
			if (!NameAddress.isEmpty()) {
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
						NameAddress);
				writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results, mappings);
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag26(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {
		ScMappingMtToMx val;
		val = getMapping("TransactionTpCd", mappings);
		List<ConversionResult> results = new ArrayList<>();
		results.add(new ConversionResult(val.getMxPath(), ":26T:" + value, val.getNiveau()));
		return results;
	}

	public static List<ConversionResult> ConvTag36(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {

		try {

			List<ConversionResult> results = new ArrayList<>();

			if (tag.startsWith("36")) {
				String input = value;
				String XChageRateText = MT_To_MXRate(input).split("\n")[0];
				ScMappingMtToMx val = getMapping("exchangeRate", mappings);
				System.out.println("the val is " + val.getMxPath());
				results.add(new ConversionResult(val.getMxPath(), XChageRateText.replaceAll("[\\r\\n]+", " ").trim(),
						val.getNiveau()));

			}
			return results;
		} catch (Exception e) {
			System.out.println("we get error from convTag 36" + e.getMessage());
			return null;
		}
	}

	public static List<ConversionResult> ConvTag70_103Core(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();

		String info70 = value;
		String remittanceInformation = MT_To_MXRemittanceInformation(info70);

		ScMappingMtToMx val;
		val = getMapping("RmtInfo", mappings);
		results.add(new ConversionResult(val.getMxPath(), remittanceInformation, val.getNiveau()));
		val = getMapping("EndtoEndId", mappings);
		if (value.contains("/ROC/")) {
			String res = MT70ROC_To_MX35Text(value);
			results.add(new ConversionResult(val.getMxPath(), res, val.getNiveau()));
		} else {
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
		}
		return results;
	}

	public static List<ConversionResult> ConvTag71_103Core(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {
		return ConvTag71_103RETN(msgType, tag, content, value, mappings, doc);
	}

	public static List<ConversionResult> ConvTag71_103RETN(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc){
		ArrayList<String> contentFileArray = extrackBlock4(content);
		System.out.println("we are in ConvTag71_103RETN value is " + value);
		List<ConversionResult> results = new ArrayList<>();
		String info71A = "";
		String info71G = "";
		ScMappingMtToMx val;
		if (tag.startsWith("71A")) {
			val = getMapping("ChrgBr", mappings);
			info71A = value.split("\n")[0];
			if (info71A.equals("BEN")) {

				results.add(new ConversionResult(val.getMxPath(), "CRED", val.getNiveau()));
			}
			if (info71A.equals("OUR")) {
				results.add(new ConversionResult(val.getMxPath(), "DEBT", val.getNiveau()));
			}
			if (info71A.equals("SHA")) {
				results.add(new ConversionResult(val.getMxPath(), "SHAR", val.getNiveau()));
			}
		}

		if (tag.startsWith("71F")) {
			String info71FList = value.split("\n")[0];
//			for (String info : info71FList) {
				String data = info71FList;
				System.out.println("the value info 71F " + data);
				ActiveOrHistoricCurrencyAndAmount ans = MT_To_MXCurrencyAmount(data.substring(0, 3), data.substring(3));
				if (ans.getAmount().isEmpty())
					ans.setAmount("0");
				val = getMapping("chrgInfAmt", mappings);
				results.add(new ConversionResult(val.getMxPath(),
						ans.getAmount().split("\n")[0] + "----" + ans.getCcy(), val.getNiveau()));
				val = getMapping("Name", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("AdressLine", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
//			}
		}

		if (tag.startsWith("71G")) {
			String data = value;
			String TempReceiver = (((Element) ((Element) ((Element) doc.getElementsByTagName("To").item(0))
					.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
					.getElementsByTagName("BICFI").item(0)).getTextContent();
			ActiveOrHistoricCurrencyAndAmount ans = MT_To_MXCurrencyAmount(data.substring(0, 3), data.substring(3));
			val = getMapping("chrgInfAmt", mappings);
			results.add(new ConversionResult(val.getMxPath(), ans.getAmount().split("\n")[0] + "----" + ans.getCcy(),
					val.getNiveau()));
			val = getMapping("Bic", mappings);
			results.add(new ConversionResult(val.getMxPath(), TempReceiver, val.getNiveau()));
		}
		return results;
	}

	public static List<ConversionResult> ConvTag72_103Core(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<BranchAndFinancialInstitutionIdentification6> mxAgents = new ArrayList<>();
		List<ConversionResult> results = new ArrayList<>();
		MT72INS_To_MXAgent(value, mxAgents);
		ScMappingMtToMx val;
		if (!mxAgents.isEmpty()) {
			for (int i = 0; i < mxAgents.size(); i++) {
				if (mxAgents.get(i) != null && mxAgents.get(i).getFinInstnId() != null && mxAgents.get(i).getFinInstnId().getBICFI() != null) {
					val = getMapping("InsBIC" + i, mappings);
					results.add(new ConversionResult(val.getMxPath(), mxAgents.get(i).getFinInstnId().getBICFI(), val.getNiveau()));
				}
				if (mxAgents.get(i) != null && mxAgents.get(i).getFinInstnId() != null && mxAgents.get(i).getFinInstnId().getNm() != null) {
					val = getMapping("InsName" + i, mappings);
					results.add(new ConversionResult(val.getMxPath(), mxAgents.get(i).getFinInstnId().getNm(), val.getNiveau()));
				}

				if (mxAgents.get(i) != null && mxAgents.get(i).getFinInstnId() != null && mxAgents.get(i).getFinInstnId().getPstlAdr() != null && mxAgents.get(i).getFinInstnId().getPstlAdr().getAdrLine() != null) {
					val = getMapping("InsAddressLine" + i, mappings);
					for (int j = 0; j < mxAgents.get(i).getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
						results.add(new ConversionResult(val.getMxPath(), mxAgents.get(i).getFinInstnId().getPstlAdr().getAdrLine().get(j), val.getNiveau()));
					}
				}

			}
		}


		String contentFile = content;
//        get the whole block 4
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
			String tag1 = matcher.group(1);
			String value1 = matcher.group(2);
//            System.out.println("Tag: " + tag + ", Value: " + value.trim());
			contentFileArray.add(":" + tag1 + ":" + value1);
		}

		ArrayList<String> tag23 = new ArrayList<>();
		for (String element : contentFileArray) {
			if (element.matches("(?s)^:23.{1}:.*")) {
				if (element.startsWith(":23E:")) {
					tag23.add(element);
				}
			}
		}

		List<InstructionForCreditorAgent1> instructions = MT_To_MXInstructionForCreditorAgent(tag23, value);

		for (int i = 0; i < instructions.size(); i++) {
			if (instructions.get(i).getCd() != null) {
				val = getMapping("code", mappings);
				results.add(new ConversionResult(val.getMxPath(), instructions.get(i).getCd(), val.getNiveau()));
			}
			if (instructions.get(i).getInstrInf() != null) {
				val = getMapping("Instrinf", mappings);
				results.add(new ConversionResult(val.getMxPath(), instructions.get(i).getInstrInf(), val.getNiveau()));
			}
		}

		MTToMXField72NewCodeWordsResult result = mtToMXField72NewCodeWords(value);

		if (result.getMxIntermediaryAgent2() != null) {
			if (result.getMxIntermediaryAgent2().getFinInstnId() != null && result.getMxIntermediaryAgent2().getFinInstnId().getNm() != null) {
				val = getMapping("IntaName2", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxIntermediaryAgent2().getFinInstnId().getNm(), val.getNiveau()));
			}

			if (result.getMxIntermediaryAgent2().getFinInstnId() != null && result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr() != null && result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr().getTwnNm() != null) {
				val = getMapping("IntaTwn", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr().getTwnNm(), val.getNiveau()));
			}

			if (result.getMxIntermediaryAgent2().getFinInstnId() != null && result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr()!= null && result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr().getCtry() != null) {
				val = getMapping("IntaCtry2", mappings);
				results.add(new ConversionResult(val.getMxPath(),result.getMxIntermediaryAgent2().getFinInstnId().getPstlAdr().getCtry(),val.getNiveau()));
			}
		}

		if (result.getMxIntermediaryAgent3() != null) {
			if (result.getMxIntermediaryAgent3().getFinInstnId() != null && result.getMxIntermediaryAgent3().getFinInstnId().getNm() != null) {
				val = getMapping("IntaName3", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxIntermediaryAgent3().getFinInstnId().getNm(), val.getNiveau()));
			}

			if (result.getMxIntermediaryAgent3().getFinInstnId() != null && result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr() != null && result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr().getTwnNm() != null) {
				val = getMapping("IntaTwn3", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr().getTwnNm(), val.getNiveau()));
			}

			if (result.getMxIntermediaryAgent3().getFinInstnId() != null && result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr()!= null && result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr().getCtry() != null) {
				val = getMapping("IntaCtry3", mappings);
				results.add(new ConversionResult(val.getMxPath(),result.getMxIntermediaryAgent3().getFinInstnId().getPstlAdr().getCtry(),val.getNiveau()));
			}
		}


		if (result.getMxServiceLevel() != null) {
			for (int i = 0; i < result.getMxServiceLevel().size(); i++) {
				if (result.getMxServiceLevel().get(i).getPrtry() != null) {
					val = getMapping("SVCLVLprtry", mappings);
					results.add(new ConversionResult(val.getMxPath(), result.getMxServiceLevel().get(i).getPrtry(), val.getNiveau()));
				}
			}
		}

		if (result.getMxLocalInstrument() != null) {
			if (result.getMxLocalInstrument().getPrtry() != null) {
				val = getMapping("LOCINSprtry", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxLocalInstrument().getPrtry(), val.getNiveau()));
			}
		}


		if (result.getMxCategoryPurpose() != null) {
			if (result.getMxCategoryPurpose().getPrtry() != null) {
				val = getMapping("CATPURPptry", mappings);
				results.add(new ConversionResult(val.getMxPath(), result.getMxCategoryPurpose().getPrtry(), val.getNiveau()));
			}
		}
//		should i verify how to handle result.getMxPurpose()
		return results;
	}

	public static List<ConversionResult> ConvTag32(
			String msgType,
			String tag,
			String content,
			String value,
			List<ScMappingMtToMx> mappings,
			Document doc
	) {
		List<ConversionResult> results = new ArrayList<>();
		if (tag.startsWith("32A")) {
			String info32A = value;
			String date = info32A.substring(0, 6);
			date = MT_To_MXDate(date);
			String currency = info32A.substring(6, 9);
			String amount = info32A.substring(9).split("\n")[0];
			ActiveOrHistoricCurrencyAndAmount data = MT_To_MXCurrencyAmount(currency, amount);
			ScMappingMtToMx val = getMapping("Amount", mappings);
			results.add(new ConversionResult(
					val.getMxPath(),
					data.getAmount().split("\n")[0] + "----" + data.getCcy(),
					val.getNiveau()
			));

			val = getMapping("Date", mappings);

			results.add(new ConversionResult(
					val.getMxPath(),
					date,
					val.getNiveau()
			));
		}
		return results;
	}
	public static List<ConversionResult> ConvTag33(
			String msgType,
			String tag,
			String content,
			String value,
			List<ScMappingMtToMx> mappings,
			Document doc
	){
		List<ConversionResult> results = new ArrayList<>();

		if (tag.startsWith("33B")) {
			String info33B = value;
			String currency = info33B.substring(0, 3);
			String amount = info33B.substring(3).split("\n")[0];
			ActiveOrHistoricCurrencyAndAmount data = MT_To_MXCurrencyAmount(currency, amount);
			ScMappingMtToMx val;
			if (msgType.equals("103")) {
				System.out.println("the content of mapping is ");
				for (int i = 0; i < mappings.size(); i++) {
					System.out.println(mappings.get(i).getMxPath());
				}
				val = getMappingByAttributeAndTag("Amount", mappings, "33B");
				results.add(new ConversionResult(
						val.getMxPath(),
						data.getAmount().split("\n")[0] + "----" + data.getCcy(),
						val.getNiveau()
				));
			} else
				val = getMapping("RtrdInstdAmt", mappings);
			results.add(new ConversionResult(
					val.getMxPath(),
					data.getAmount().split("\n")[0] + "----" + data.getCcy(),
					val.getNiveau()
			));

		}

		return results;
	}

	public static List<ConversionResult> ConvTag59_103Ret(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		String info59 = "";
		String info59F = "";
		String info59A = "";
		if (tag.startsWith("59A")) {
			info59A = value;
		}
		if (tag.startsWith("59F")) {
			info59F = value;
		}
		if (tag.equals("59")) {
			info59 = value;
		}
		ScMappingMtToMx val;

		if (!info59.isEmpty()) {
			String Account = info59.split("\n")[0];
			String NameAndAddress = "";
			if (!Account.startsWith("/")) {
				Account = "";
				NameAndAddress = info59;
			} else {
				NameAndAddress = info59.substring(1 + Account.length());
			}
			if (Account.equals("/NOTPROVIDED") && NameAndAddress.startsWith("//")) {
				if (isMTClearingSystemCodeInList(NameAndAddress.split("\n")[0])) {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(
							NameAndAddress.split("\n")[0]);
					val = getMapping("ClrSysMmbIdCDAgt", mappings);
					results.add(new ConversionResult(val.getMxPath(),
							ans.getFinInstnId().getClrSysMmbId().getClrSysId().getCd(), val.getNiveau()));

					val = getMapping("ClrSysMmbIdMmbIdAgt", mappings);

					results.add(new ConversionResult(val.getMxPath(), ans.getFinInstnId().getClrSysMmbId().getMmbId(),
							val.getNiveau()));
				} else {
//              PartyIdentification135 fin = MT_To_MXPartyNameAndAddress(NameAndAddress);
					BranchAndFinancialInstitutionIdentification6 fin = MT_To_MXClearingSystemToNameAndAddressLine(NameAndAddress);
					val = getMapping("NameAgt", mappings);
					results.add(new ConversionResult(val.getMxPath(), fin.getFinInstnId().getNm(), val.getNiveau()));

					val = getMapping("AdressLineAgt", mappings);
					for (int i = 0; i < fin.getFinInstnId().getPstlAdr().getAdrLine().size(); i++) {
						results.add(new ConversionResult(val.getMxPath(), fin.getFinInstnId().getPstlAdr().getAdrLine().get(i),
								val.getNiveau()));
					}
				}
			} else {
				PartyIdentification135 fin = MT_To_MXPartyNameAndAddress(NameAndAddress);
				val = getMapping("AccountOthr", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("NamePty", mappings);
				results.add(new ConversionResult(val.getMxPath(), fin.getNm(), val.getNiveau()));

				val = getMapping("AdressLinePty", mappings);
				for (int i = 0; i < fin.getPstlAdr().getAdrLine().size(); i++) {
					results.add(new ConversionResult(val.getMxPath(), fin.getPstlAdr().getAdrLine().get(i),
							val.getNiveau()));
				}
			}
		}

		if (!info59A.isEmpty()) {
			String info = "";
			info = info59A.split("\n")[1];
			val = getMapping("AccountOthr", mappings);
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
			val = getMapping("Bic", mappings);

			results.add(new ConversionResult(val.getMxPath(), info, val.getNiveau()));
		}

		if (!info59F.isEmpty()) {
			String NameAndAddress = info59F;
			if (info59F.startsWith("/")) {
				NameAndAddress = info59F.substring(info59F.split("\n")[0].length() + 1);
			}
			PartyIdentification135 ans = MT_To_MXPartyNameAndStructuredAddress(NameAndAddress);

			val = getMapping("AccountOthr", mappings);
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

			if (ans.getNm() != null) {
				val = getMapping("NamePty", mappings);
				results.add(new ConversionResult(val.getMxPath(), ans.getNm(), val.getNiveau()));
			}
			val = getMapping("AdressLine", mappings);
			if (ans.getPstlAdr() != null) {
				for (int i = 0; i < ans.getPstlAdr().getAdrLine().size(); i++) {
					results.add(new ConversionResult(val.getMxPath(), ans.getPstlAdr().getAdrLine().get(i),
							val.getNiveau()));
				}
			}

			if (ans.getId() != null && ans.getId().getOrgId() != null && ans.getId().getOrgId().getLEI() != null) {
				val = getMapping("Lei", mappings);
				results.add(new ConversionResult(val.getMxPath(), ans.getId().getOrgId().getLEI(), val.getNiveau()));
			}
		}

		return results;
	}

	public static List<ConversionResult> ConvTag50(String msgType,
												   String tag,
												   String content,
												   String value,
												   List<ScMappingMtToMx> mappings,
												   Document doc) {

		List<ConversionResult> ans = new ArrayList<>();
		if (msgType.equals("103RTN")) {
			ans = ConvTag50A_103Ret(msgType, tag, content, value, mappings, doc);
		} else if (msgType.equals("103")) {
			if (tag.startsWith("50A")) {
				String Account50A = value.split("\n")[0];
				String  BIC50A = "";
				ScMappingMtToMx val;

				if (!Account50A.startsWith("/")) {
					BIC50A = value;
					Account50A = "";
				} else {
					if (Account50A.split("\n").length > 1) {
						BIC50A = Account50A.split("\n")[1];
					}
				}

				if (Account50A.isEmpty()) {
					ans = ConvTag50A_103Ret(msgType, tag, content, value, mappings, doc);
				} else {
					CashAccount38 data = MT_To_MXPartyAccount(Account50A);
					val = getMapping("AccountOthr", mappings);
					if (data.getId().getOthr() != null && data.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOthr().getId(),
								val.getNiveau()
						));
					} else if (data.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getIban(),
								val.getNiveau()
						));
					}
					if (data.getId().getOthr()!= null && data.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()
						));
					}
					if (!BIC50A.isEmpty()) {
						val = getMapping("Bic", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								BIC50A,
								val.getNiveau()
						));
					}
				}
			}

			if (tag.startsWith("50F")) {
				String partyIdentifier50F = value.split("\n")[0];
				ScMappingMtToMx val;
				String nameAndAddress = value.substring(partyIdentifier50F.length() + 1);
				List<String> nameAndAddressList = Arrays.stream(nameAndAddress.split("\n")).toList();
				if (!partyIdentifier50F.startsWith("/")) {
					PartyIdentification135 data = MT_To_MXFATFIdentification(partyIdentifier50F, nameAndAddressList);
					if (data.getId() != null && data.getId().getOrgId() != null && data.getId().getOrgId().getOthr() != null) {
						for (int i = 0; i < data.getId().getOrgId().getOthr().size(); i++) {
							val = getMapping("partyIdentifierOrgIdOthrId", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getOrgId().getOthr().get(i).getId(),
									val.getNiveau()
							));

							val = getMapping("partyIdentifierOrgIdOthrIssuer", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getOrgId().getOthr().get(i).getIssr(),
									val.getNiveau()
							));

							val = getMapping("partyIdentifierOrgIdCD", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getOrgId().getOthr().get(i).getSchmeNm().getCd(),
									val.getNiveau()
							));
						}
					}

					if (data.getId() != null && data.getId().getPrvtId() != null && data.getId().getPrvtId().getOthr() != null) {
						for (int i = 0; i < data.getId().getPrvtId().getOthr().size(); i++) {
							val = getMapping("partyIdentifierPrvtIdOthrId", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getPrvtId().getOthr().get(i).getId(),
									val.getNiveau()
							));

							val = getMapping("partyIdentifierPrvtIdOthrIssuer", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getPrvtId().getOthr().get(i).getIssr(),
									val.getNiveau()
							));

							val = getMapping("partyIdentifierPrvtIdCD", mappings);
							ans.add(new ConversionResult(
									val.getMxPath(),
									data.getId().getPrvtId().getOthr().get(i).getSchmeNm().getCd(),
									val.getNiveau()
							));
						}
					}
				} else {
					CashAccount38 data2 = MT_To_MXPartyAccount(partyIdentifier50F);
					val = getMapping("AccountOthr", mappings);
					if (data2.getId().getOthr() != null && data2.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(
								val.getMxPath(),
								data2.getId().getOthr().getId(),
								val.getNiveau()
						));
					} else if (data2.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data2.getId().getIban(),
								val.getNiveau()
						));
					}
					if (data2.getId() != null && data2.getId().getOthr() != null && data2.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data2.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()
						));
					}
				}

				PartyIdentification135 data = MT_To_MXFATFNameAndAddress(value);

				val = getMapping("Name", mappings);
				ans.add(new ConversionResult(
						val.getMxPath(),
						data.getNm(),
						val.getNiveau()
				));
				if (data.getPstlAdr() != null && data.getPstlAdr().getAdrLine() != null) {
					val = getMapping("Adressline", mappings);
					for (int i = 0; i < data.getPstlAdr().getAdrLine().size(); i++) {
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getPstlAdr().getAdrLine().get(i),
								val.getNiveau()
						));
					}
				}

				if (data.getId() != null && data.getId().getPrvtId() != null && data.getId().getPrvtId().getDtAndPlcOfBirth() != null) {
					val = getMapping("Citybirth", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							data.getId().getPrvtId().getDtAndPlcOfBirth().getCityOfBirth(),
							val.getNiveau()
					));
					val = getMapping("CtryBirth", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							data.getId().getPrvtId().getDtAndPlcOfBirth().getCtryOfBirth(),
							val.getNiveau()
					));
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					String formattedDate = sdf.format(data.getId().getPrvtId().getDtAndPlcOfBirth().getBirthDt());
					val = getMapping("BirthDate", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							formattedDate,
							val.getNiveau()
					));
				}

				if (data.getId() != null && data.getId().getOrgId() != null && data.getId().getOrgId().getOthr() != null) {
					for (int i = 0; i < data.getId().getOrgId().getOthr().size(); i++) {
						val = getMapping("partyIdentifierOrgIdOthrId", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOrgId().getOthr().get(i).getId(),
								val.getNiveau()
						));

						val = getMapping("partyIdentifierOrgIdOthrIssuer", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOrgId().getOthr().get(i).getIssr(),
								val.getNiveau()
						));

						val = getMapping("partyIdentifierOrgIdCD", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOrgId().getOthr().get(i).getSchmeNm().getCd(),
								val.getNiveau()
						));
					}
				}

				if (data.getId() != null && data.getId().getPrvtId() != null && data.getId().getPrvtId().getOthr() != null) {
					for (int i = 0; i < data.getId().getPrvtId().getOthr().size(); i++) {
						val = getMapping("partyIdentifierPrvtIdOthrId", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getPrvtId().getOthr().get(i).getId(),
								val.getNiveau()
						));

						val = getMapping("partyIdentifierPrvtIdOthrIssuer", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getPrvtId().getOthr().get(i).getIssr(),
								val.getNiveau()
						));

						val = getMapping("partyIdentifierPrvtIdCD", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getPrvtId().getOthr().get(i).getSchmeNm().getCd(),
								val.getNiveau()
						));
					}
				}
			}

			if (tag.startsWith("50K")) {
				String Account50K = value.split("\n")[0];
				String nameAndAddress = "";
				if (!Account50K.startsWith("/")) {
					nameAndAddress = value;
					Account50K = "";
				} else {
					nameAndAddress = value.substring(Account50K.length() + 1);
				}
				ScMappingMtToMx val = getMapping("AccountOthr", mappings);
				if (Account50K.isEmpty()) {
					ans.add(new ConversionResult(
							val.getMxPath(),
							"NOTPROVIDED",
							val.getNiveau()
					));

					val = getMapping("schmeNmCd", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							"TXID",
							val.getNiveau()
					));
				} else {
					CashAccount38 data = MT_To_MXPartyAccount(Account50K);
					val = getMapping("AccountOthr", mappings);
					if (data.getId().getOthr() != null && data.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOthr().getId(),
								val.getNiveau()
						));
					} else if (data.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getIban(),
								val.getNiveau()
						));
					}
					if (data.getId() != null && data.getId().getOthr() != null && data.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								data.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()
						));
					}
				}

				PartyIdentification135 data = MT_To_MXPartyNameAndAddress(nameAndAddress);
				val = getMapping("Name", mappings);
				ans.add(new ConversionResult(
						val.getMxPath(),
						data.getNm(),
						val.getNiveau()
				));

				val = getMapping("Adressline", mappings);
				for (int i = 0; i < data.getPstlAdr().getAdrLine().size(); i++) {
					ans.add(new ConversionResult(
							val.getMxPath(),
							data.getPstlAdr().getAdrLine().get(i),
							val.getNiveau()
					));
				}
			}
		}

		return ans;
	}

	public static List<ConversionResult> ConvTag52(String msgType,
												   String tag,
												   String content,
												   String value,
												   List<ScMappingMtToMx> mappings,
												   Document doc) {

		List<ConversionResult> ans = new ArrayList<>();

		if (msgType.equals("103RTN") || msgType.equals("202RETN")) {
			ans = ConvTag52_103Ret(msgType, tag, content, value, mappings, doc);
		}

		if (msgType.equals("103") || msgType.equals("202")) {
			ScMappingMtToMx val;
			if (tag.startsWith("52A")) {
				String partyIdentifier52A = value.split("\n")[0];
				String BIC52A = "";
				if (!partyIdentifier52A.startsWith("/")) {
					BIC52A = partyIdentifier52A;
					partyIdentifier52A = "";
				} else {
					if (value.split("\n").length > 1)
						BIC52A = value.split("\n")[1];
				}
				if (partyIdentifier52A.startsWith("//") && !partyIdentifier52A.startsWith("//CH") && !partyIdentifier52A.startsWith("//FW")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier52A);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), ans, mappings);
				} else if (!partyIdentifier52A.isEmpty() && !partyIdentifier52A.startsWith("//FW")) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier52A);
					writeMT_To_MXFinancialInstitutionAccount(data, ans, mappings, "52A");
				}
				if (!BIC52A.isEmpty()) {
					val = getMapping("Bic", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							BIC52A,
							val.getNiveau()
					));
				}
			}

			if (tag.startsWith("52D")) {
				String partyIdentifier52D = value.split("\n")[0];
				String nameAndAddress = "";
				if (!partyIdentifier52D.startsWith("/")) {
					partyIdentifier52D = "";
					nameAndAddress = value;
				} else {
					nameAndAddress = value.substring(partyIdentifier52D.length() + 1);
				}
				if (partyIdentifier52D.startsWith("//") && !partyIdentifier52D.startsWith("//CH")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier52D);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), ans, mappings);
				} else if (!partyIdentifier52D.isEmpty()) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier52D);
					writeMT_To_MXFinancialInstitutionAccount(data, ans, mappings, "52D");
				}
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(nameAndAddress);
				writeMT_To_MXClearingSystemToNameAndAddressLine(data, ans, mappings);
			}
		}

		return ans;
	}

	public static List<ConversionResult> ConvTag56(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> ans = new ArrayList<>();

		if (msgType.equals("103RTN") || msgType.equals("202RETN")) {
			ans = ConvTag56_103Ret(msgType, tag, content, value, mappings, doc);
		}
		if (msgType.equals("103") || msgType.equals("202")) {
			ScMappingMtToMx val;

			if (tag.startsWith("56A")) {
				String partyIdentifier56A = value.split("\n")[0];
				String BIC56A = "";
				if (!partyIdentifier56A.startsWith("/")) {
					BIC56A = partyIdentifier56A;
					partyIdentifier56A = "";
				} else {
					if (value.split("\n").length > 1) {
						BIC56A = value.split("\n")[1];
					}
				}
				if (msgType.equals("202")) {
					if (partyIdentifier56A.startsWith("//RT") || partyIdentifier56A.startsWith("//FW")) {
						val = getMapping("ClearingChannel", mappings);
						ans.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
					}
				}

				if (partyIdentifier56A.startsWith("//") && !partyIdentifier56A.startsWith("//CH") && !partyIdentifier56A.startsWith("//FW") && !partyIdentifier56A.startsWith("//RT")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier56A);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), ans, mappings);
				}

				if (!partyIdentifier56A.isEmpty() && (!partyIdentifier56A.startsWith("//") || partyIdentifier56A.startsWith("//CH"))) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier56A);
					writeMT_To_MXFinancialInstitutionAccount(data, ans, mappings, "56A");
				}

				if (!BIC56A.isEmpty()) {
					val = getMapping("Bic", mappings);
					ans.add(new ConversionResult(val.getMxPath(), BIC56A, val.getNiveau()));
				}
			}

			if (msgType.equals("103") && tag.startsWith("56C")) {
				String partyIdentifier56C = value;

				if (partyIdentifier56C.startsWith("//") && !partyIdentifier56C.startsWith("//CH")) {
					if (isMTClearingSystemCodeInList(partyIdentifier56C)) {
						BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier56C);
						writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), ans, mappings);
						val = getMapping("Name", mappings);
						ans.add(new ConversionResult(
								val.getMxPath(),
								"NOTPROVIDED",
								val.getNiveau()
						));

						val = getMapping("Adressline", mappings);
						ans.add(
								new ConversionResult(
										val.getMxPath(),
										"NOTPROVIDED",
										val.getNiveau()
								)
						);
					}
				} else {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier56C);
					writeMT_To_MXFinancialInstitutionAccount(data, ans, mappings, "56C");
					val = getMapping("Name", mappings);
					ans.add(new ConversionResult(
							val.getMxPath(),
							"NOTPROVIDED",
							val.getNiveau()
					));

					val = getMapping("Adressline", mappings);
					ans.add(
							new ConversionResult(
									val.getMxPath(),
									"NOTPROVIDED",
									val.getNiveau()
							)
					);
				}

			}

			if (tag.startsWith("56D")) {
				String partyIdentifier56D = value.split("\n")[0];
				String nameAndAddress = "";

				if (!partyIdentifier56D.startsWith("/")) {
					nameAndAddress = value;
					partyIdentifier56D = "";
				} else {
					nameAndAddress = value.substring(partyIdentifier56D.length() + 1);
				}

				if (msgType.equals("202")) {
					if (partyIdentifier56D.startsWith("//RT")) {
						val = getMapping("ClearingChannel", mappings);
						ans.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
					}
				}

				if (partyIdentifier56D.startsWith("//") && !partyIdentifier56D.startsWith("//CH")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier56D);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), ans, mappings);
				} else if (!partyIdentifier56D.isEmpty()) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier56D);
					writeMT_To_MXFinancialInstitutionAccount(data, ans, mappings, "56D");
				}
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(nameAndAddress);
				writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), ans, mappings);
			}
		}

		return ans;
	}

	public static List<ConversionResult> ConvTag59(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> ans = new ArrayList<>();
		if (msgType.equals("103RTN")) {
			ans = ConvTag59_103Ret(msgType, tag, content, value, mappings, doc);
		}

		if (msgType.equals("103")) {
			ScMappingMtToMx val;
			if (tag.equals("59")) {
				String Account59 = value.split("\n")[0];
				String nameAndAddress = "";
				if (!Account59.startsWith("/")) {
					nameAndAddress = Account59;
					Account59 = "";
				} else {
					nameAndAddress = value.substring(Account59.length() + 1);
				}

				if (Account59.isEmpty()) {
					val = getMapping("partyIdentifierOrgIdOthrId", mappings);
					ans.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				} else {
					CashAccount38 data = MT_To_MXPartyAccount(Account59);
					val = getMapping("AccountOthr", mappings);
					if (data.getId().getOthr() != null && data.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getId(), val.getNiveau()));
					} else if (data.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getIban(), val.getNiveau()));
					}
					if (data.getId() != null && data.getId().getOthr() != null && data.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()));
					}
				}

				PartyIdentification135 data = MT_To_MXPartyNameAndAddress(nameAndAddress);
				val = getMappingByAttributeAndTag("Name", mappings, "59");
				ans.add(new ConversionResult(val.getMxPath(), data.getNm(), val.getNiveau()));
				val = getMappingByAttributeAndTag("Adressline", mappings, "59");
				for (int j = 0; j < data.getPstlAdr().getAdrLine().size(); j++) {
					ans.add(
							new ConversionResult(val.getMxPath(), data.getPstlAdr().getAdrLine().get(j), val.getNiveau()));
				}
			}

			if (tag.equals("59A")) {
				String Account59A = value.split("\n")[0];
				String BIC59A = "";

				if (Account59A.startsWith("/")) {
					if (value.split("\n").length > 1) {
						BIC59A = value.split("\n")[1];
					}
				} else {
					BIC59A = Account59A;
					Account59A = "";
				}

				if (Account59A.isEmpty()) {
					val = getMapping("partyIdentifierOrgIdOthrId", mappings);
					ans.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				} else {
					CashAccount38 data = MT_To_MXPartyAccount(Account59A);
					val = getMapping("AccountOthr", mappings);
					if (data.getId().getOthr() != null && data.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getId(), val.getNiveau()));
					} else if (data.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getIban(), val.getNiveau()));
					}
					if (data.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()));
					}
				}

				if (!BIC59A.isEmpty()) {
					val = getMapping("AnyBic", mappings);
					ans.add(new ConversionResult(val.getMxPath(), BIC59A, val.getNiveau()));
				}
			}

			if (tag.equals("59F")) {
				String Account59F = value.split("\n")[0];
				String nameAndAddress = "";
				if (!Account59F.startsWith("/")) {
					nameAndAddress = Account59F;
					Account59F = "";
				} else {
					nameAndAddress = value.substring(Account59F.length() + 1);
				}

				if (Account59F.isEmpty()) {
					val = getMapping("partyIdentifierOrgIdOthrId", mappings);
					ans.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				} else {
					CashAccount38 data = MT_To_MXPartyAccount(Account59F);
					val = getMapping("AccountOthr", mappings);
					if (data.getId().getOthr() != null && data.getId().getOthr().getId() != null) {
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getId(), val.getNiveau()));
					} else if (data.getId().getIban() != null) {
						val = getMapping("AccountIban", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getIban(), val.getNiveau()));
					}
					if (data.getId() != null && data.getId().getOthr() != null && data.getId().getOthr().getSchmeNm() != null) {
						val = getMapping("schmeNmCd", mappings);
						ans.add(new ConversionResult(val.getMxPath(), data.getId().getOthr().getSchmeNm().getCd(),
								val.getNiveau()));
					}
				}

				PartyIdentification135 data = MT_To_MXPartyNameAndStructuredAddress(nameAndAddress);
				if (data.getNm() != null) {
					val = getMapping("Name", mappings);
					ans.add(new ConversionResult(val.getMxPath(), data.getNm(), val.getNiveau()));
				}
				val = getMapping("Adressline", mappings);
				if (data.getPstlAdr() != null) {
					for (int i = 0; i < data.getPstlAdr().getAdrLine().size(); i++) {
						ans.add(new ConversionResult(val.getMxPath(), data.getPstlAdr().getAdrLine().get(i),
								val.getNiveau()));
					}
				}

				if (data.getId() != null && data.getId().getOrgId() != null && data.getId().getOrgId().getLEI() != null) {
					val = getMapping("LEI", mappings);
					ans.add(new ConversionResult(val.getMxPath(), data.getId().getOrgId().getLEI(), val.getNiveau()));
				}
			}

		}

		return ans;
	}

	public static List<ConversionResult> ConvTag53(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> ans = new ArrayList<>();

		if (msgType.equals("103RTN")) {
//           ans = metafact003(msgType, tag, content, value, mappings, doc);
		}
		return ans;
	}

	public static List<ConversionResult> ConvTag70_103RETN(String tag, String mtType, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> results = new ArrayList<>();

		ConversionResult res = new ConversionResult();

		// Appliquer la fonction de conversion MT_To_MXUltimateParty

		UltimatePartyRecord party = MT_To_MXUltimateParty(value);

		System.out.println("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz");

		System.out.println(mappings);

		for (ScMappingMtToMx mapping : mappings) {

			// Switch sur la valeur de l'attribut

			switch (mapping.getAttribut()) {

				case "BicUltCdtr":

					if (party.getUltimateCreditor().getId() != null) {

						res.setValue(party.getUltimateCreditor().getId().getOrgId().getAnyBIC());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "NameUltCdtr":

					if (party.getUltimateCreditor().getNm() != null) {

						res.setValue(party.getUltimateCreditor().getNm());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "TownNameUltCdtr":

					if (party.getUltimateCreditor().getPstlAdr() != null) {

						res.setValue(party.getUltimateCreditor().getPstlAdr().getTwnNm());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "CountryUltCdtr":

					if (party.getUltimateCreditor().getPstlAdr() != null) {

						res.setValue(party.getUltimateCreditor().getPstlAdr().getCtry());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "partyIdentifierPrvtIdOthrIdUltCdtr":

					// res.setValue(party.getUltimateCreditor().getId().getPrvtId().getOthr().getId());

					break;

				case "BicUltDbtr":

					if (party.getUltimateDebtor().getId() != null) {

						res.setValue(party.getUltimateDebtor().getId().getOrgId().getAnyBIC());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "NameUltDbtr":

					if (party.getUltimateDebtor().getNm() != null) {

						res.setValue(party.getUltimateDebtor().getNm());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "TownNameUltDbtr":

					if (party.getUltimateDebtor().getPstlAdr() != null) {

						res.setValue(party.getUltimateDebtor().getPstlAdr().getTwnNm());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "CountryUltDbtr":

					if (party.getUltimateDebtor().getPstlAdr() != null) {

						res.setValue(party.getUltimateDebtor().getPstlAdr().getCtry());

						res.setPath(mapping.getMxPath());

						res.setNiveau(mapping.getNiveau());

						results.add(res);
					}

					break;

				case "partyIdentifierPrvtIdOthrIdUltDbtr":

					// res.setValue(party.getUltimateDebtor().getId().getPrvtId().getOthr().getLast().getId());

					break;
			}
		}

		System.out.println(res);

		System.out.println("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz");

		System.out.println(results);

		System.out.println("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz");

		return results;

	}

	public static List<ConversionResult> ConvTag13(String tag, String mtType, String content, String input,
												   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();

		if (input == null)
			return results;

		String[] parts = input.split("/");
		System.out.println("Contents of the 'parts' array:");
		for (int i = 0; i < parts.length; i++) {
			System.out.println("parts[" + i + "]: " + parts[i]);
		}
		for (int i = 1; i < parts.length; i++) {
			String code = parts[i];
			if (i + 1 < parts.length) {
				String value = parts[i + 1];
				switch (code) {
					case "SNDTIME":
					case "RNCTIME":
						String valeur = MT_To_MXTimeOffset(value);
						valeur = "0001-01-01T" + valeur;
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "SNDTIME":
								case "RNCTIME":
									res.setValue(valeur);
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									results.add(res);
									break;
							}
						}
						i++; // sauter la valeur
						break;
				}
			}
		}
		return results;
	}

	public static List<ConversionResult> metafact003(String msgType, String tag, String content, String value,
													 List<ScMappingMtToMx> mappings, Document doc) {
		String block4 = "";
		String contentFile = value;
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
			String tag1 = matcher.group(1); // e.g., "20", "53B"
			String value1 = matcher.group(2); // e.g., "REFERENCE", multiline data
//              System.out.println("Tag: " + tag + ", Value: " + value.trim());
			contentFileArray.add(":" + tag1 + ":" + value1);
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
//          List<Node> temp11 = (List<Node>) (((Element)((Element)((Element)doc.getElementsByTagName("Fr").item(0)).getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0)).getElementsByTagName("BICFI").item(0)).getChildNodes();
		String TempSender = (((Element) ((Element) ((Element) doc.getElementsByTagName("Fr").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		String TempReceiver = (((Element) ((Element) ((Element) doc.getElementsByTagName("To").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		List<ConversionResult> results = new ArrayList<>();
		MTScenario = MT_To_MX_Serial_CoverScenario(content, TempSender, TempSender);
		System.out.println("the value of mt scenario is " + MTScenario);
		if (MTScenario.equals("SERIAL")) {
			if (!exist) {
				ScMappingMtToMx val = getMappingByAttributeAndTag("SttlmMtd", mappings, "");
				results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
			}
			if (B53 && tag54.isEmpty()) {
				convertTag53BSttlmAcct(info53B, results, mappings);
			}

			if (A53 && tag54.isEmpty()) {
				convertTag53A(info53A, TempSender, TempReceiver, results, mappings, msgType);
			}

			if (tag53.isEmpty() && A54) {
				String BIC54A = "";
				String partyIdentifier54A = info54A.split("\n")[0].substring(5);
				if (partyIdentifier54A.startsWith("/")) {
					if (info54A.split("\n").length > 1)
						BIC54A = info54A.split("\n")[1];
				} else {
					BIC54A = partyIdentifier54A;
				}
				if (BIC54A.substring(0, 8).equals(TempSender) || BIC54A.substring(0, 8).equals(TempReceiver)) {
					ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
					results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
				}
			}

			if (A53 && A54) {
				String PartyIdentifier53A = info53A.split("\n")[0];
				String BIC53A = "";

				if (PartyIdentifier53A.startsWith("/")) {
					if (info53A.split("\n").length > 1)
						BIC53A = info53A.split("\n")[1];
				} else {
					BIC53A = PartyIdentifier53A;
					PartyIdentifier53A = "";
				}
				String PartyIdentifier54A = info54A.split("\n")[0].substring(5);
				String BIC54A = info54A.split("\n")[1];
				if (PartyIdentifier53A.startsWith("/")) {
					if (info54A.split("\n").length > 1)
						BIC54A = info54A.split("\n")[1];
				} else {
					BIC54A = PartyIdentifier54A;
					PartyIdentifier54A = "";
				}
				if (BIC53A.length() == 8) {
					BIC53A += "XXX";
				}
				if (BIC54A.length() == 8) {
					BIC54A += "XXX";
				}
				if (BIC53A.equals(TempSender) && BIC54A.equals(TempReceiver)) {
					ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
					results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
				} else if (!BIC53A.isEmpty() && BIC53A.substring(0, 6).equals(TempSender.substring(0, 6))) {
					if (!PartyIdentifier53A.isEmpty() && isAccount(PartyIdentifier53A)) {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						if (PartyIdentifier53A.startsWith("/C")) {
							results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
						} else {
							results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
						}
						CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A);
						writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
					}
				}
			}

			if (B53 && !tag54.isEmpty()) {
				convertTag53BSttlmAcct(info53B, results, mappings);
			}

			if (D53 && !tag54.isEmpty()) {
				convertTag53D_202(info53D, results, mappings);
			}
			if (A53 && (B54 || D54)) {
				String PartyIdentifier53A = info53A.split("\n")[0];
				String BIC53A = info53A.split("\n")[1];
				if (PartyIdentifier53A.startsWith("/")) {
					if (info54A.split("\n").length > 1)
						BIC53A = info54A.split("\n")[1];
				} else {
					BIC53A = PartyIdentifier53A;
					PartyIdentifier53A = "";
				}
				if (!BIC53A.isEmpty() && BIC53A.substring(0, 6).equals(TempSender.substring(0, 6))) {
					if (!PartyIdentifier53A.isEmpty() && isAccount(PartyIdentifier53A)) {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						if (PartyIdentifier53A.startsWith("/C")) {
							results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
						} else {
							results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
						}
						// there is duplicate code
						CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A);
						writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
					}
				}
			}
		} else {
			ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
			results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
		}
		return results;
	}

	// ConvTag77_103
	public static List<ConversionResult> ConvTag77_103(String msgType, String tag, String content, String value,
													   List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();
		for (ScMappingMtToMx mapping : mappings) {
			switch (msgType) {
				case "103":
					// Appeler ta fonction de conversion
					TransformationResult reporting = MT_To_MXRegulatoryReporting(value);
					List<StructuredRegulatoryReporting3> dtlsList = reporting.getMxRegulatoryReporting().getDtls();
					switch (mapping.getAttribut()) {
						case "RegulatoryInfo":
							if (dtlsList != null && !dtlsList.isEmpty()) {
								StructuredRegulatoryReporting3 firstStructuredDetail = dtlsList.get(0);
								List<String> infoList = firstStructuredDetail.getInf();
								if (infoList != null) {
									for (int i = 0; i < infoList.size(); i++) {
										res.setValue(infoList.get(i));
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										results.add(res);
									}
								}
							}
							break;
						case "countryOfResDbtr":
							res.setPath(mapping.getMxPath());
							res.setNiveau(mapping.getNiveau());
							res.setValue(reporting.getMxDebtor().getCtryOfRes());
							results.add(res);
							break;
						case "countryOfResCdtr":
							res.setPath(mapping.getMxPath());
							res.setNiveau(mapping.getNiveau());
							res.setValue(reporting.getMxCreditor().getCtryOfRes());
							results.add(res);
							break;
					}
					break; // très important pour éviter de tomber dans "103RETN"
				case "103RTN":
					PartyIdentification135 reporting2 = MT_To_MXRegulatoryReporting2(value);
					switch (mapping.getAttribut()) {
						case "countryOfResDbtr":
						case "countryOfResCdtr":
							res.setPath(mapping.getMxPath());
							res.setNiveau(mapping.getNiveau());
							res.setValue(reporting2.getCtryOfRes());
							results.add(res);
							break;
					}
					break;
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag58A(String msgType, String tag, String content, String value,
													List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		String partyIdentifer58A = value.split("\n")[0];
		String Bic58A = "";

		if (!partyIdentifer58A.startsWith("/")) {
			Bic58A = value;
			partyIdentifer58A = "";
		} else {
			if (value.split("\n").length > 1) {
				Bic58A = value.split("\n")[1];
			}
		}

		if (partyIdentifer58A.startsWith("//") && !partyIdentifer58A.startsWith("//CH")
				&& !partyIdentifer58A.startsWith("//RT") && !partyIdentifer58A.startsWith("//FW")) {
			BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifer58A);
			writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
		}
		ScMappingMtToMx val;
		if (!Bic58A.isEmpty()) {
			val = getMappingByAttributeAndTag("Bic", mappings, "58A");
			results.add(new ConversionResult(val.getMxPath(), Bic58A, val.getNiveau()));
		}
		return results;
	}

	public static List<ConversionResult> ConvTag58(String msgType, String tag, String content, String value,
													List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();

		if (msgType.equals("202RETN")) {
			if (tag.equals("58A")) {
				return ConvTag58A(msgType, tag, content, value, mappings, doc);
			}

			if (tag.equals("58D")) {
				return ConvTag58D(msgType, tag, content, value, mappings, doc);
			}
		} else if (msgType.equals("202")) {
			if (tag.equals("58A")) {
				String partyIdentifer58A = value.split("\n")[0];
				String Bic58A = "";
				if (!partyIdentifer58A.startsWith("/")) {
					Bic58A = value;
					partyIdentifer58A = "";
				} else {
					if (value.split("\n").length > 1) {
						Bic58A = value.split("\n")[1];
					}
				}

				if (partyIdentifer58A.startsWith("//RT") || partyIdentifer58A.startsWith("//FW")) {
					ScMappingMtToMx val = getMapping("ClearingChannel", mappings);
					results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
				}

				if (partyIdentifer58A.startsWith("//") && !partyIdentifer58A.startsWith("//CH")
						&& !partyIdentifer58A.startsWith("//RT") && !partyIdentifer58A.startsWith("//FW")) {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifer58A);
					writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
				}

				if (!partyIdentifer58A.isEmpty() && (!partyIdentifer58A.startsWith("//") || partyIdentifer58A.startsWith("//CH"))) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifer58A);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "58A");
				}

				ScMappingMtToMx val;
				if (!Bic58A.isEmpty()) {
					val = getMappingByAttributeAndTag("Bic", mappings, "58A");
					results.add(new ConversionResult(val.getMxPath(), Bic58A, val.getNiveau()));
				}
			} else {
				String partyIdentifier58D = value.split("\n")[0];
				String nameAndAddress = "";

				if (partyIdentifier58D.startsWith("/")) {
					nameAndAddress = value.substring(1 + partyIdentifier58D.length());
				} else {
					partyIdentifier58D = "";
					nameAndAddress = value;
				}

				if (partyIdentifier58D.startsWith("//") && partyIdentifier58D.startsWith("//CH")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier58D);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
				} else {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier58D);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "58D");
				}
				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(nameAndAddress);
				writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results, mappings);
			}
		}
		return results;
 	}


	public static List<ConversionResult> ConvTag57_202Ret(String msgType, String tag, String content, String value,
														  List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		String info57D = "";
		String info57A = "";
		String info57B = "";
		if (tag.startsWith("57D")) {
			info57D = value;
		}

		if (tag.startsWith("57A")) {
			info57A = value;
		}

		if (tag.startsWith("57B")) {
			info57B = value;
		}

		ScMappingMtToMx val;

		if (!info57D.isEmpty()) {
			String partyIdentifier54D = info57D.split("\n")[0];
			String nameAndAddress = "";
			if (!partyIdentifier54D.startsWith("/")) {
				partyIdentifier54D = "";
				nameAndAddress = info57D;
			} else {
				nameAndAddress = info57D.substring(1 + partyIdentifier54D.length());
			}

			if (!partyIdentifier54D.isEmpty() && partyIdentifier54D.startsWith("//") && !partyIdentifier54D.startsWith("//CH")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifier54D);
				writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
			}

			BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
					nameAndAddress);
			writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results, mappings);
		}

		if (!info57A.isEmpty()) {
			String partyIdentifer57A = info57A.split("\n")[0];
			String Bic57A = "";


			if (!partyIdentifer57A.startsWith("/")) {
				partyIdentifer57A = "";
				Bic57A = info57A;
			} else {
				if (info57A.split("\n").length > 1) {
					Bic57A = info57A.split("\n")[1];
				}
			}

			if (partyIdentifer57A.startsWith("//") && !partyIdentifer57A.startsWith("//CH")
					&& !partyIdentifer57A.startsWith("//RT") && !partyIdentifer57A.startsWith("//FW")) {
				BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifer57A);
				writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
			}
			if (!Bic57A.isEmpty()) {
				val = getMappingByAttributeAndTag("Bic", mappings, "57A");
				results.add(new ConversionResult(val.getMxPath(), Bic57A, val.getNiveau()));
			}
		}

		if (!info57B.isEmpty()) {
			String partyIdentifer57B = info57B.split("\n")[0];
			String location57B = "";
			if (!partyIdentifer57B.startsWith("/")) {
				location57B = info57B;
				partyIdentifer57B = "";
			} else {
				if (info57B.split("\n").length > 1) {
					location57B = info57B.split("\n")[1];
				}
			}


			if (partyIdentifer57B.startsWith("//") && !partyIdentifer57B.startsWith("//CH")) {
				boolean AddressLine1Indicator = false;
				if (!isMTClearingSystemCodeInList(partyIdentifer57B)) {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingSystemToNameAndAddressLine(
							partyIdentifer57B);
					writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(ans.getFinInstnId(), results, mappings);
					AddressLine1Indicator = true;
				} else {
					BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(partyIdentifer57B);
					writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
				}

				val = getMappingByAttributeAndTag(" AdressLine", mappings, "57B");
				if (!location57B.isEmpty()) {
					results.add(new ConversionResult(val.getMxPath(), location57B, val.getNiveau()));
				}

				if (!AddressLine1Indicator) {
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

					if (location57B.isEmpty()) {
						val = getMapping("Name", mappings);
						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					}
				}
			}

			if (!location57B.isEmpty() && partyIdentifer57B.isEmpty()) {
				val = getMapping("Name", mappings);
				results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				val = getMapping("AdressLine", mappings);
				results.add(new ConversionResult(val.getMxPath(), location57B, val.getNiveau()));
			}

			if (!partyIdentifer57B.isEmpty()
					&& (!partyIdentifer57B.startsWith("//") || partyIdentifer57B.startsWith("//CH"))) {
				val = getMapping("Name", mappings);
				results.add(new ConversionResult(val.getMxPath(), partyIdentifer57B, val.getNiveau()));
				val = getMapping("AdressLine", mappings);
				if (location57B.isEmpty()) {
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				} else {
					results.add(new ConversionResult(val.getMxPath(), location57B, val.getNiveau()));
				}
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag57(String msgType, String tag, String content, String value,
												   List<ScMappingMtToMx> mappings, Document doc) {

		List<ConversionResult> results = new ArrayList<>();
		if (msgType.equals("202RETN") || msgType.equals("103RTN")) {
			if (!tag.startsWith("57C")) {
				results = ConvTag57_202Ret(msgType, tag, content, value, mappings, doc);
			} else {
				String partyIdentifier57C = value;
				if (partyIdentifier57C.startsWith("//") && !partyIdentifier57C.startsWith("//CH")) {
					if (isMTClearingSystemCodeInList(partyIdentifier57C)) {
						BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(
								partyIdentifier57C);
//writeMXClearingIdentifier(ans, results);
						writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
						ScMappingMtToMx val;

						val = getMapping("Name", mappings);

						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

						val = getMapping("AdressLine", mappings);

						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					} else {
						BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingSystemToNameAndAddressLine(
								partyIdentifier57C);
						writeMT_To_MXClearingSystemToNameAndAddressLine(ans, results, mappings);
					}
				}

				if (!partyIdentifier57C.startsWith("//") || partyIdentifier57C.startsWith("//CH")) {
					ScMappingMtToMx val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), partyIdentifier57C, val.getNiveau()));
					val = getMapping("AdressLine", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
				}
			}
		}

		ScMappingMtToMx val;

		if (msgType.equals("103") || msgType.equals("202")) {
			if (tag.startsWith("57A")) {
				String partyIdentifier57A = value.split("\n")[0];
				String BIC57A = "";

				if (!partyIdentifier57A.startsWith("/")) {
					BIC57A = partyIdentifier57A;
					partyIdentifier57A = "";
				} else {
					if (value.split("\n").length > 1)
						BIC57A = value.split("\n")[1];
				}

				if (msgType.equals("202")) {
					if (partyIdentifier57A.startsWith("//RT") || partyIdentifier57A.startsWith("//FW")) {
						val = getMapping("ClearingChannel", mappings);
						results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
					}
				}

				if (!partyIdentifier57A.isEmpty() && partyIdentifier57A.startsWith("//") && !partyIdentifier57A.startsWith("//CH") && !partyIdentifier57A.startsWith("//RT") && !partyIdentifier57A.startsWith("//FW")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier57A);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
				}

				if (!partyIdentifier57A.isEmpty() && (!partyIdentifier57A.startsWith("//") || partyIdentifier57A.startsWith("//CH"))) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier57A);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57A");
				}

				if (!BIC57A.isEmpty()) {
					val = getMapping("Bic", mappings);
					results.add(new ConversionResult(val.getMxPath(), BIC57A, val.getNiveau()));
				}
			}

			if (tag.startsWith("57B")) {
				String partyIdentifier57B = value.split("\n")[0];
				String location = "";

				if (partyIdentifier57B.startsWith("/")) {
					location = partyIdentifier57B;
					partyIdentifier57B = "";
				} else {
					if (value.split("\n").length > 1)
						location = value.split("\n")[1];
				}

				if (!partyIdentifier57B.isEmpty() && partyIdentifier57B.startsWith("//") && !partyIdentifier57B.startsWith("//CH")) {
					boolean AddressLine1Indicator = false;
					if (isMTClearingSystemCodeInList(partyIdentifier57B)) {
						BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier57B);
						writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
					} else {
						AddressLine1Indicator = true;
						BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingSystemToNameAndAddressLine(partyIdentifier57B);
						writeMT_To_MXClearingSystemToNameAndAddressLine(data, results, mappings);
					}

					if (!location.isEmpty()) {
						val = getMapping("AddressLine", mappings);
						results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
					}

					if (!AddressLine1Indicator) {
						val = getMapping("Name", mappings);
						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
						if (location.isEmpty()) {
							val = getMapping("AdressLine", mappings);
							results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
						}
					}
				}

				if (partyIdentifier57B.isEmpty() && !location.isEmpty()) {
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					val = getMapping("AdressLine", mappings);
					results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
				}

				if (!partyIdentifier57B.isEmpty() && (!partyIdentifier57B.startsWith("//") || partyIdentifier57B.startsWith("//CH"))) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier57B);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57B");
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(
							val.getMxPath(),
							"NOTPROVIDED",
							val.getNiveau()
					));
					val = getMapping("AdressLine", mappings);
					if (location.isEmpty()) {
						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					} else {
						results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
					}
				}
			}

			if (tag.startsWith("57D")) {
				String partyIdentifier57D = value.split("\n")[0];
				String nameAndAddress = "";
				if (partyIdentifier57D.startsWith("/")) {
					nameAndAddress = value.substring(partyIdentifier57D.length() + 1);
				} else {
					partyIdentifier57D = "";
					nameAndAddress = value;
				}

				if (msgType.equals("202")) {
					if (partyIdentifier57D.startsWith("//RT")) {
						val = getMapping("ClearingChannel", mappings);
						results.add(new ConversionResult(val.getMxPath(), "RTGS", val.getNiveau()));
					}
				}

				if (partyIdentifier57D.startsWith("//") && !partyIdentifier57D.startsWith("//CH")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier57D);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
				} else if (!partyIdentifier57D.isEmpty()){
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier57D);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57D");
				}

				if (!nameAndAddress.isEmpty()) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(nameAndAddress);
					writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results, mappings);
				}
			}
		}

		if (msgType.equals("202_COVE")) {

			if (tag.startsWith(":57A:")) {
				TR0066(content, mappings, results);
				String partyIdentifer57A = value.split("\n")[0].substring(5);
				String BIC57A = value.split("\n")[1];

				if (partyIdentifer57A.startsWith("//") && (!partyIdentifer57A.startsWith("//CH")
						&& !partyIdentifer57A.startsWith("//FW") && !partyIdentifer57A.startsWith("//RT"))) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifer57A);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
				}

				if (!partyIdentifer57A.startsWith("//") || partyIdentifer57A.startsWith("//CH")) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifer57A);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57A");
				}
				val = getMapping("Bic", mappings);
				results.add(new ConversionResult(val.getMxPath(), BIC57A, val.getNiveau()));
			}

			if (tag.startsWith(":57B:")) {
				String partyIdentifer57B = value.split("\n")[0].substring(5);
				String Location = "";
				if (value.split("\n").length > 1) {
					Location = value.split("\n")[1];
				}

				if (partyIdentifer57B.startsWith("//") && !partyIdentifer57B.startsWith("//CH")) {
					writeMT5XBToMXPostalAddressHandler(partyIdentifer57B, Location, results, mappings);
				}

				if (!Location.isEmpty() && partyIdentifer57B.isEmpty()) {
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

					val = getMapping("AdressLine", mappings);
					results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
				}

				if (!partyIdentifer57B.startsWith("//") || partyIdentifer57B.startsWith("//CH")) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifer57B);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57B");
					val = getMapping("Name", mappings);
					results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					val = getMapping("AdressLine", mappings);
					if (Location.isEmpty()) {
						results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
					} else {
						results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
					}
				}

			}

			if (tag.startsWith(":57D:")) {
				TR0066(content, mappings, results);
				String partyIdentifier57D = value.split("\n")[0].substring(5);
				String nameAndAddress = value.substring(partyIdentifier57D.length() + 6);

				if (partyIdentifier57D.startsWith("//") && !partyIdentifier57D.startsWith("//CH")) {
					BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(partyIdentifier57D);
					writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
				}

				if (!partyIdentifier57D.startsWith("//") || partyIdentifier57D.startsWith("//CH")) {
					CashAccount38 data = MT_To_MXFinancialInstitutionAccount(partyIdentifier57D);
					writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "57D");
				}

				BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
						nameAndAddress);
				writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results, mappings);
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag58D(String msgType, String tag, String content, String value,
													List<ScMappingMtToMx> mappings, org.w3c.dom.Document doc)
			{
		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();

		String[] lines = value.split("\\r?\\n");
		// Joindre les lignes restantes
		String nameandadress = Arrays.stream(lines).skip(1) // Saute la première ligne (index 0)
				.collect(Collectors.joining(System.lineSeparator())); // Rejoindre avec le séparateur de ligne du
		// système
		// Dans tous les cas appliquer la fonction TR006
		String tr006 = TR006(content);
		if (value != null && !value.isEmpty()) {
			// Traitement par type de MT
			switch (msgType) {
				case "202":
					// Cas 1 : PartyIdentifier présent ET ne commence pas par "//CH"
					if (value.startsWith("//") && !value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						BranchAndFinancialInstitutionIdentification6 clearingId = MT_To_MXClearingIdentifier(lines[0]);
						// Traitement NameAndAdress
						// Appliquer la fonction de conversion
						// MT_To_MXFinancialInstitutionNameAndUnstructuredAddress
						BranchAndFinancialInstitutionIdentification6 nameuadress = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameandadress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "ClrSysMmbIdMmbId":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getMmbId());
									results.add(res);
									break;
								case "ClrSysMmbIdCD":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getClrSysId().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameuadress.getFinInstnId().getNm());
									results.add(res);
									break;
								case "AdressLine":
									List<String> sourceAddressLines = nameuadress.getFinInstnId().getPstlAdr().getAdrLine();
									if (sourceAddressLines != null) {
										for (String adr : sourceAddressLines) {
											res.setPath(mapping.getMxPath());
											res.setNiveau(mapping.getNiveau());
											results.add(res);
										}
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}

					// Cas 2 : PartyIdentifier commence par "//CH"
					else if (!value.startsWith("//") || value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						CashAccount38 fiAccount = MT_To_MXFinancialInstitutionAccount(lines[0]);
						// Traitement NameAndAdress
						// Appliquer la fonction de conversion
						// MT_To_MXFinancialInstitutionNameAndUnstructuredAddress
						BranchAndFinancialInstitutionIdentification6 nameuadress = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameandadress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "AccountIBAN":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getIban());
									results.add(res);
									break;
								case "AccountOthr":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getId());
									results.add(res);
									break;
								case "SchemeNmCd":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getSchmeNm().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameuadress.getFinInstnId().getNm());
									results.add(res);
									break;
								case "AdressLine":
									List<String> sourceAddressLines = nameuadress.getFinInstnId().getPstlAdr().getAdrLine();
									if (sourceAddressLines != null) {
										for (String adr : sourceAddressLines) {
											res.setPath(mapping.getMxPath());
											res.setNiveau(mapping.getNiveau());
											results.add(res);
										}
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}

					// Cas 3 : pas de PartyIdentifier
					else {
						// Traitement BIC
						BranchAndFinancialInstitutionIdentification6 bic = MT_To_MXBICFI(value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Bic":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(bic.getFinInstnId().getBICFI());
									results.add(res);
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}
					break;

				case "202RETN":
					// Cas 1 : PartyIdentifier présent ET ne commence pas par "//CH"
					if (value.startsWith("//") && !value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						BranchAndFinancialInstitutionIdentification6 clearingId = MT_To_MXClearingIdentifier(lines[0]);
						// Traitement NameAndAdress
						// Appliquer la fonction de conversion
						// MT_To_MXFinancialInstitutionNameAndUnstructuredAddress
						BranchAndFinancialInstitutionIdentification6 nameuadress = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameandadress);
						for (ScMappingMtToMx mapping : mappings) {
							// ConversionResult res = new ConversionResult();
							switch (mapping.getAttribut()) {
								case "ClrSysMmbIdMmbId":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getMmbId());
									results.add(res);
									break;
								case "ClrSysMmbIdCD":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getClrSysId().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameuadress.getFinInstnId().getNm());
									results.add(res);
									break;
								case "AdressLine":
									List<String> sourceAddressLines = nameuadress.getFinInstnId().getPstlAdr().getAdrLine();
									if (sourceAddressLines != null) {
										for (String adr : sourceAddressLines) {
											res.setPath(mapping.getMxPath());
											res.setNiveau(mapping.getNiveau());
											results.add(res);
										}
									}
									break;
							}
						}
					}
					// Cas 2 : PartyIdentifier présent ET ne commence pas par "//"
					else if (!value.startsWith("//") || value.startsWith("//CH")) {
						// Traitement NameAndAdress
						// Appliquer la fonction de conversion
						// MT_To_MXFinancialInstitutionNameAndUnstructuredAddress
						BranchAndFinancialInstitutionIdentification6 nameuadress = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameandadress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameuadress.getFinInstnId().getNm());
									results.add(res);
									break;
								case "AdressLine":
									List<String> sourceAddressLines = nameuadress.getFinInstnId().getPstlAdr().getAdrLine();
									if (sourceAddressLines != null) {
										for (String adr : sourceAddressLines) {
											res.setPath(mapping.getMxPath());
											res.setNiveau(mapping.getNiveau());
											results.add(res);
										}
									}
									break;
							}
						}
					}
					// Cas 3 : PartyIdentifier non présent
					else {
						BranchAndFinancialInstitutionIdentification6 nameuadress = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameuadress.getFinInstnId().getNm());
									results.add(res);
									break;
								case "AdressLine":
									List<String> sourceAddressLines = nameuadress.getFinInstnId().getPstlAdr().getAdrLine();
									if (sourceAddressLines != null) {
										for (String adr : sourceAddressLines) {
											res.setPath(mapping.getMxPath());
											res.setNiveau(mapping.getNiveau());
											results.add(res);
										}
									}
									break;
							}
						}
					}
					break;

				case "202COV":

			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag56D(String msgType, String tag, String content, String value,
													List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();

		String[] lines = value.split("\\r?\\n");
		String partyIdentifier = lines.length > 0 ? lines[0] : "";
		String nameAndAdress = lines.length > 1 ? String.join("\n", Arrays.copyOfRange(lines, 1, lines.length)) : "";

		if (value != null && !value.isEmpty()) {
			// Traitement par type de MT
			switch (msgType) {
				case "103":
					// Dans tous les cas appliquer TR009
					String tr009 = TR009(content);
					// Cas 1 : PartyIdentifier présent ET ne commence pas par "//CH"
					if (value.startsWith("//") && !value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						BranchAndFinancialInstitutionIdentification6 clearingId = MT_To_MXClearingIdentifier(
								partyIdentifier);
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameAndAdress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "ClrSysMmbIdMmbId":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getMmbId());
									results.add(res);
									break;
								case "ClrSysMmbIdCD":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getClrSysId().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr009);
									results.add(res);
									break;
							}
						}
					}

					// Cas 2 : PartyIdentifier commence par "//CH"
					else if (!value.startsWith("//") || value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						CashAccount38 fiAccount = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameAndAdress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "AccountIBAN":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getIban());
									results.add(res);
									break;
								case "AccountOthr":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getId());
									results.add(res);
									break;
								case "SchemeNmCd":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getSchmeNm().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr009);
									results.add(res);
									break;
							}
						}
					}

					// Cas 3 : PartyIdentifier abscent
					else {
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr009);
									results.add(res);
									break;
							}
						}
					}

					break;

				case "202":
					// Dans tous les cas appliquer TR006
					String tr006 = TR006(content);

					// Cas 1 : PartyIdentifier présent ET ne commence pas par "//CH"
					if (value.startsWith("//") && !value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						BranchAndFinancialInstitutionIdentification6 clearingId = MT_To_MXClearingIdentifier(
								partyIdentifier);
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameAndAdress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "ClrSysMmbIdMmbId":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getMmbId());
									results.add(res);
									break;
								case "ClrSysMmbIdCD":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getClrSysId().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}

					// Cas 2 : PartyIdentifier commence par "//CH"
					else if (!value.startsWith("//") || value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						CashAccount38 fiAccount = MT_To_MXFinancialInstitutionAccount(partyIdentifier);
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameAndAdress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "AccountIBAN":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getIban());
									results.add(res);
									break;
								case "AccountOthr":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getId());
									results.add(res);
									break;
								case "SchemeNmCd":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(fiAccount.getId().getOthr().getSchmeNm().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}

					// Cas 3 : PartyIdentifier abscent
					else {
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
								case "ClrChanl":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(tr006);
									results.add(res);
									break;
							}
						}
					}
					break;

				case "103RETN":
				case "202RETN":
					// Cas 1 : PartyIdentifier présent ET ne commence pas par "//CH"
					if (value.startsWith("//") && !value.startsWith("//CH")) {
						// Traitement PartyIdentifier
						BranchAndFinancialInstitutionIdentification6 clearingId = MT_To_MXClearingIdentifier(
								partyIdentifier);
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								nameAndAdress);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "ClrSysMmbIdMmbId":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getMmbId());
									results.add(res);
									break;
								case "ClrSysMmbIdCD":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(clearingId.getFinInstnId().getClrSysMmbId().getClrSysId().getCd());
									results.add(res);
									break;
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
							}
						}
					}

					// Cas 2 : PartyIdentifier présent ET commence pas par "//CH"
					else if (!value.startsWith("//") && value.startsWith("//CH")) {
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
							}
						}
					}

					// Cas 3 : PartyIdentifier abscent
					else {
						// Traitement NameAndAdress
						BranchAndFinancialInstitutionIdentification6 nameAndAdresss = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
								value);
						for (ScMappingMtToMx mapping : mappings) {
							switch (mapping.getAttribut()) {
								case "Name":
									res.setPath(mapping.getMxPath());
									res.setNiveau(mapping.getNiveau());
									res.setValue(nameAndAdresss.getFinInstnId().getNm());
									results.add(res);
									break;
								case "Adressline":
									for (int j = 0; j < nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
										String AdrLine = nameAndAdresss.getFinInstnId().getPstlAdr().getAdrLine().get(j);
										res.setPath(mapping.getMxPath());
										res.setNiveau(mapping.getNiveau());
										res.setValue(AdrLine);
										results.add(res);
									}
									break;
							}
						}
					}
					break;

				case "202COV":
					// Traitement 202COV
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTag72_202REJT(String msgType, String tag, String content, String value,
														   List<ScMappingMtToMx> mappings, Document doc) {
		List<ConversionResult> results = new ArrayList<>();
		StatusReasonInformation12 ans = MT_To_MXReject72(value);
		ScMappingMtToMx val;
		if (ans.getAddtlInf() != null) {
			val = getMappingByAttributeAndTag("TEXT", mappings, "72");
			for (int i = 0; i < ans.getAddtlInf().size(); i++) {
				results.add(new ConversionResult(val.getMxPath(), ans.getAddtlInf().get(i), val.getNiveau()));
			}
		}

		if (ans.getRsn() != null && ans.getRsn().getCd() != null) {
			val = getMappingByAttributeAndTag("reasonCd", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), ans.getRsn().getCd(), val.getNiveau()));
		}

		if (ans.getRsn() != null && ans.getRsn().getPrtry() != null) {
			val = getMappingByAttributeAndTag("ReasonPrtry", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), ans.getRsn().getPrtry(), val.getNiveau()));
		}

		String line3 = value.split("\n")[2];
		String InstructionID = extractFromPattern(line3, "/MREF/");
		System.out.println("InstructionID " + InstructionID);
		if (InstructionID != null && !InstructionID.isEmpty()) {
			val = getMappingByAttributeAndTag("MREFOrgnlMsgId", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), InstructionID, val.getNiveau()));

			val = getMappingByAttributeAndTag("MREFOrgnlInstrId", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), InstructionID, val.getNiveau()));
		} else {
			val = getMappingByAttributeAndTag("MREFOrgnlMsgId", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));

			val = getMappingByAttributeAndTag("MREFOrgnlInstrId", mappings, "72");
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
		}

		val = getMappingByAttributeAndTag("REJT", mappings, "72");
		results.add(new ConversionResult(val.getMxPath(), "RJCT", val.getNiveau()));

		val = getMappingByAttributeAndTag("OriginalMessageNameID", mappings, "72");
		results.add(new ConversionResult(val.getMxPath(), "MT202", val.getNiveau()));
		return results;
	}



	public static List<ConversionResult> ConvTag50K_103Retn(String msgType, String tag, String content, String value,
															List<ScMappingMtToMx> mappings, Document doc) {
		String[] lines = value.split("\n");
		List<ConversionResult> results = new ArrayList<>();
		ScMappingMtToMx val;
		System.out.println("we are in ConvTag50K_103Retn");
		if (lines[0].equals("/NOTPROVIDED") && lines[1].startsWith("//")) {
			if (isMTClearingSystemCodeInList(lines[1])) {
				BranchAndFinancialInstitutionIdentification6 na = MT_To_MXClearingIdentifier(lines[1]);
//Affectation du Resultat
				val = getMappingByAttributeAndTag("ClrSysMmbIdCD", mappings, "50K");
				results.add(new ConversionResult(val.getMxPath(),
						na.getFinInstnId().getClrSysMmbId().getClrSysId().getCd(), val.getNiveau()));

				val = getMappingByAttributeAndTag("ClrSysMmbIdMmbId", mappings, "50K");
				results.add(new ConversionResult(val.getMxPath(), na.getFinInstnId().getClrSysMmbId().getMmbId(),
						val.getNiveau()));
			} else {
//Appliquer la fonction de conversion MT_To_MXClearingSystemToNameAndAddressLine
				String nameAndAdress = value.substring(value.split("\n")[0].length() + 1);
				BranchAndFinancialInstitutionIdentification6 csnal = MT_To_MXClearingSystemToNameAndAddressLine(
						nameAndAdress);

				val = getMappingByAttributeAndTag("NameAgt", mappings, "50K");
				results.add(new ConversionResult(val.getMxPath(), csnal.getFinInstnId().getNm(), val.getNiveau()));
				val = getMappingByAttributeAndTag("AdressLineAgt", mappings, "50K");
				for (int j = 0; j < csnal.getFinInstnId().getPstlAdr().getAdrLine().size(); j++) {
					results.add(new ConversionResult(val.getMxPath(),
							csnal.getFinInstnId().getPstlAdr().getAdrLine().get(j), val.getNiveau()));
				}
			}
		} else {
			val = getMappingByAttributeAndTag("AccountOthr", mappings, "50K");
			results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
			val = getMappingByAttributeAndTag("schmeNmCd", mappings, "50K");
			results.add(new ConversionResult(val.getMxPath(), "TXID", val.getNiveau()));
			String nameAndAdress = value.substring(value.split("\n")[0].length() + 1);
			PartyIdentification135 ans = MT_To_MXPartyNameAndAddress(nameAndAdress);
			val = getMappingByAttributeAndTag("NameAgt", mappings, "50K");
			results.add(new ConversionResult(val.getMxPath(), ans.getNm(), val.getNiveau()));
			val = getMappingByAttributeAndTag("AdressLineAgt", mappings, "50K");
			for (int j = 0; j < ans.getPstlAdr().getAdrLine().size(); j++) {
				results.add(
						new ConversionResult(val.getMxPath(), ans.getPstlAdr().getAdrLine().get(j), val.getNiveau()));
			}
		}
		return results;
	}

	public static List<ConversionResult> ConvTagNull_202RETN(String msgType, String tag, String content, String value,
															 List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();
//UETR
		String uetr = extractUetr(content);
		System.out.println(uetr);
		String TempSender = ((Element) ((Element) doc.getElementsByTagName("Fr").item(0))
				.getElementsByTagName("FinInstnId")).getElementsByTagName("BICFI").item(0).getTextContent();
		String TempReceiver = (((Element) ((Element) ((Element) doc.getElementsByTagName("To").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		System.out.println("Temp Reciever " + TempReceiver + " temp sender " + TempSender);
		for (ScMappingMtToMx mapping : mappings) {
			switch (mapping.getAttribut()) {
				case "UETR":
					res.setPath(mapping.getMxPath());
					res.setNiveau(mapping.getNiveau());
					res.setValue(uetr);
					results.add(res);
					break;
				case "TempSender":
					res.setPath(mapping.getMxPath());
					res.setNiveau(mapping.getNiveau());
					res.setValue(TempSender);
					results.add(res);
					break;
				case "TempReceiver":
					res.setPath(mapping.getMxPath());
					res.setNiveau(mapping.getNiveau());
					res.setValue(TempReceiver);
					results.add(res);
					break;
			}
		}
		return results;
	}

	private static Map<String, String> extractField72Values(String input) {
		List<String> knownCodes = Arrays.asList("RETN", "AC04", "MREF", "TREF");
		Map<String, String> codeValues = new LinkedHashMap<>();
		String[] lines = input.split("\\r?\\n");
		String currentCode = null;
		StringBuilder valueBuilder = new StringBuilder();
		for (String line : lines) {
			line = line.trim();
			if (line.startsWith("/"))
				line = line.substring(1); // remove initial /
			String[] tokens = line.split("/", 2); // Only split once
			if (tokens.length == 0)
				continue;
			String possibleCode = tokens[0].trim();
			String rest = (tokens.length > 1) ? tokens[1].trim() : "";
			if (knownCodes.contains(possibleCode)) {
				// Save previous
				if (currentCode != null) {
					codeValues.put(currentCode, valueBuilder.toString().trim());
					valueBuilder.setLength(0);
				}
				currentCode = possibleCode;
				valueBuilder.append(rest);
			} else if (currentCode != null) {
				// continuation line
				valueBuilder.append(" /").append(line);
			}
		}
		if (currentCode != null && valueBuilder.length() > 0) {
			codeValues.put(currentCode, valueBuilder.toString().trim());
		}
		return codeValues;
	}

	public static ArrayList<String> extrackBlock4(String contentFile) {
		String content = contentFile;
// get the whole block 4
		String block4 = "";
		for (int i = contentFile.indexOf("{4:") + 3; i < content.length(); i++) {
			if (content.charAt(i) == '{' || content.startsWith("\n-}", i)) {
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

		return contentFileArray;
	}

	/* 0 */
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

	private static String extractUetr(String rawText) {
		Pattern pattern = Pattern
				.compile("\\{121:([a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12})\\}");
		Matcher matcher = pattern.matcher(rawText);
		if (matcher.find()) {
			return matcher.group(1);
		}
		return null;
	}

	public static List<ConversionResult> ConvTagNull(String msgType, String tag, String content, String value,
													 List<ScMappingMtToMx> mappings, Document doc) throws ParserConfigurationException, TransformerException {
		List<ConversionResult> results = new ArrayList<>();
		ConversionResult res = new ConversionResult();
//UETR
		String uetr = extractUetr(content);
		System.out.println(uetr);
		if (uetr == null) {
			uetr = Helper.UETR;
		}
		String TempSender = (((Element) ((Element) ((Element) doc.getElementsByTagName("Fr").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		String TempReceiver = (((Element) ((Element) ((Element) doc.getElementsByTagName("To").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		System.out.println("Temp Reciever " + TempReceiver + " temp sender " + TempSender);
		for (ScMappingMtToMx mapping : mappings) {
			res = new ConversionResult();
			if (mapping.getMtType().equals(msgType)) {
				System.out.println("attribute " + mapping.getAttribut());
				switch (mapping.getAttribut()) {
					case "UETR":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue(uetr);
						results.add(res);
						break;
					case "TempSender":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue(TempSender);
						results.add(res);
						break;
					case "TempReceiver":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue(TempReceiver);
						results.add(res);
						break;
					case "CreationDateTime":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue("9999-12-31T00:00:00+00:00");
						results.add(res);
						break;
					case "NumberOfTransactions":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue("1");
						results.add(res);
						break;
					case "ChargerBearer":
						res.setPath(mapping.getMxPath());
						res.setNiveau(mapping.getNiveau());
						res.setValue("SHAR");
						results.add(res);
						break;
				}
			}
		}
		return results;
	}

	public static List<ConversionResult> metafact001(String msgType, String tag, String content, String value,
													 List<ScMappingMtToMx> mappings, Document doc) {
		String contentFile = content;
//        get the whole block 4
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
			String tag1 = matcher.group(1);
			String value1 = matcher.group(2);
//            System.out.println("Tag: " + tag + ", Value: " + value.trim());
			contentFileArray.add(":" + tag1 + ":" + value1);
		}

		ArrayList<String> tag53 = new ArrayList<>();
		ArrayList<String> tag54 = new ArrayList<>();
		ArrayList<String> tag55 = new ArrayList<>();
		boolean exist = false;
		boolean B53 = false;
		String info53B = "";
		boolean D53 = false;
		String info53D = "";
		boolean A53 = false;
		String info53A = "";
		boolean exist53a = false;
		boolean exist54a = false;
		boolean A54 = false;
		boolean D54 = false;
		boolean B54 = false;
		String info54A = "";
		String info54D = "";
		String info54B = "";
		boolean exist55a = false;
		String info55A = "";
		String info55B = "";
		String info55D = "";
		for (String element : contentFileArray) {

			if (element.matches("(?s)^:53.{1}:.*")) {
				exist53a = true;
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
				exist54a = true;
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
				exist55a = true;
				if (element.startsWith(":55A:")) {
					info55A = element;
				}
				if (element.startsWith(":55B:")) {
					info55B = element;
				}
				if (element.startsWith(":55D:")) {
					info55D = element;
				}
			}
		}

		List<ConversionResult> results = new ArrayList<>();
		String TempSender = (((Element) ((Element) ((Element) doc.getElementsByTagName("Fr").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		String TempReceiver = (((Element) ((Element) ((Element) doc.getElementsByTagName("To").item(0))
				.getElementsByTagName("FIId").item(0)).getElementsByTagName("FinInstnId").item(0))
				.getElementsByTagName("BICFI").item(0)).getTextContent();
		if (!exist) {

			ScMappingMtToMx val = getMapping("SttlmMtd", mappings);

			results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
		} else {
			if ((B53 || A53 || D53) && !exist54a) {
				if (B53) {
					convertTag53BSttlmAcct(info53B, results, mappings);
				}

				if (A53) {
					convertTag53A(info53A, TempSender, TempReceiver, results, mappings, msgType);
				}

				if (D53) {
					convertTag53D(info53D, results, mappings);
				}
			} else if (exist54a && !exist53a) {
				if (A54) {
					convertTag54A(info54A, TempSender, TempReceiver, results, mappings);
				}

				if (B54) {
					convertTag54B(info54B, results, mappings);
				}

				if (D54) {
					convertTag54D(info54D, results, mappings);
				}
			} else if (exist53a && exist54a) {
				if (A54 && A53) {
					String PartyIdentifier54A = info54A.split("\n")[0].substring(5);
					String BIC54A = info54A.split("\n")[1];
					if (!PartyIdentifier54A.startsWith("/")) {
						BIC54A = PartyIdentifier54A;
						PartyIdentifier54A = "";
					} else {
						if (info54A.split("\n").length > 1) {
							BIC54A = info54A.split("\n")[1];
						}
					}
					String PartyIdentifier53A = info53A.split("\n")[0].substring(5);
					String BIC53A = info53A.split("\n")[1];

					if (!PartyIdentifier53A.startsWith("/")) {
						BIC53A = PartyIdentifier53A;
						PartyIdentifier53A = "";
					} else {
						if (info53A.split("\n").length > 1) {
							BIC53A = info53A.split("\n")[1];
						}
					}

					if (BIC53A.length() == 8) {
						BIC53A += "XXX";
					}
					if (BIC54A.length() == 8) {
						BIC54A += "XXX";
					}

					if (BIC53A.equals(TempSender) && BIC54A.equals(TempReceiver)) {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
					} else if (!PartyIdentifier53A.isEmpty() && BIC53A.length() >= 6 && BIC53A.substring(0, 6).equals(TempSender.substring(0, 6))) {
						if (isAccount(PartyIdentifier53A)) {
							ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
							if (PartyIdentifier53A.startsWith("/C")) {
								results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
							} else {
								results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
							}
							CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A);
							writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
						}
					} else {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));
//                        53A translated to IntructingReimbursementAgent

						if (!PartyIdentifier53A.isEmpty() && PartyIdentifier53A.startsWith("//") && !PartyIdentifier53A.startsWith("//CH")) {
							convertTag53AIntructingReimbursementAgent(PartyIdentifier53A, results, mappings);
						}
//                        END 53A translated to IntructingReimbursementAgent

//                        53A translated to IntructingReimbursementAccount

						if (!PartyIdentifier53A.isEmpty() && (!PartyIdentifier53A.startsWith("//") || PartyIdentifier53A.startsWith("//CH"))) {
							convertTag53AIntructingReimbursementAgentAccount(PartyIdentifier53A, results, mappings);
						}

						val = getMapping("Bic", mappings);
						results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
//                        END 53A translated to IntructingReimbursementAccount

//                        54A START
////                        54A translated to IntructingReimbursementAgent

						if (!PartyIdentifier54A.isEmpty() && PartyIdentifier54A.startsWith("//") && !PartyIdentifier54A.startsWith("//CH")) {
							convertTag54ARmbrsmntAgt(PartyIdentifier53A, results, mappings);
						}

						if (!PartyIdentifier54A.isEmpty() && (!PartyIdentifier54A.startsWith("//") || PartyIdentifier54A.startsWith("//CH"))) {
							convertTag53ARmbrsmntAgtAcct(PartyIdentifier54A, results, mappings);
						}

						val = getMapping("Bic", mappings);
						results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
//                        end 54A translated to IntructingReimbursementAgent

						if (exist55a) {
							if (!info55A.isEmpty()) {
								String PartyIdentifier55A = info55A.split("\n")[0].substring(5);
								String BIC55A = info55A.split("\n")[1];

								if (!PartyIdentifier55A.startsWith("/")) {
									BIC55A = PartyIdentifier55A;
									PartyIdentifier55A = "";
								} else {
									if (info55A.split("\n").length > 1) {
										BIC55A = info55A.split("\n")[1];
									}
								}

								if (!PartyIdentifier55A.isEmpty() && PartyIdentifier55A.startsWith("//") && !PartyIdentifier55A.startsWith("//CH")) {
									BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(
											PartyIdentifier55A);
									writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
								}

								if (!PartyIdentifier55A.isEmpty() && (!PartyIdentifier55A.startsWith("//") || PartyIdentifier55A.startsWith("//CH"))) {
									CashAccount38 data = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55A);
									writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "55A");
								}

								val = getMapping("Bic", mappings);
								results.add(new ConversionResult(val.getMxPath(), BIC55A, val.getNiveau()));
							}

							if (!info55B.isEmpty()) {
								String PartyIdentifier55B = info55B.split("\n")[0].substring(5);
								String Location = "";
								if (info55B.split("\n").length > 1) {
									Location = info55B.split("\n")[1];
								}
								if (PartyIdentifier55B.startsWith("//") && !PartyIdentifier55B.startsWith("//CH")) {
									writeMT5XBToMXPostalAddressHandler(PartyIdentifier55B, Location, results, mappings);
								}

								if (PartyIdentifier55B.isEmpty() && !Location.isEmpty()) {
									val = getMapping("AdressLine", mappings);
									results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
									val = getMapping("Name", mappings);
									results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
								}

								if (!PartyIdentifier55B.isEmpty() && (!PartyIdentifier55B.startsWith("//")
										|| PartyIdentifier55B.startsWith("//CH"))) {
									writeMT_To_MXFinancialInstitutionAccount(
											MT_To_MXFinancialInstitutionAccount(PartyIdentifier55B), results, mappings,
											"55B");
									val = getMapping("Name", mappings);
									results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
									val = getMapping("AdressLine", mappings);
									if (!Location.isEmpty()) {
										results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
//                                        AdrLine.setTextContent(Location);
									} else {
										results.add(
												new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
									}
								}
							}

							if (!info55D.isEmpty()) {
								String PartyIdentifier55D = info55D.split("\n")[0].substring(5);
								String NameAndAddress = info55D.substring(PartyIdentifier55D.length() + 6);

								BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
										NameAndAddress);
								writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(),
										results, mappings);

								if (PartyIdentifier55D.startsWith("//") && !PartyIdentifier55D.startsWith("//CH")) {
									writeMXClearingIdentifier(MT_To_MXClearingIdentifier(PartyIdentifier55D)
											.getFinInstnId().getClrSysMmbId(), results, mappings);
								}

								if (!PartyIdentifier55D.startsWith("//") || PartyIdentifier55D.startsWith("//CH")) {
									CashAccount38 dataMX = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55D);
									writeMT_To_MXFinancialInstitutionAccount(dataMX, results, mappings, "55D");
								}
							}
						}
					}

				} else if (B53) {
					String PartyIdentifier55B = info53B.split("\n")[0].substring(5);
					if (isAccount(PartyIdentifier55B)) {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						if (PartyIdentifier55B.startsWith("/C")) {
							results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
						} else {
							results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
						}
						CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55B);
						writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "55B");
					} else {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
					}
				} else if (D53) {
					String PartyIdentifier53D = info53D.split("\n")[0].substring(5);
					String NameAndAddress = info53D.substring(6 + PartyIdentifier53D.length());
					if (isAccount(PartyIdentifier53D)) {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						if (PartyIdentifier53D.startsWith("/C")) {
							results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));

						} else {

							results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
						}

						CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier53D);
						writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53D");
					} else {
						ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));
						if (PartyIdentifier53D.startsWith("//") && !PartyIdentifier53D.startsWith("//CH")) {
							BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(
									PartyIdentifier53D);
							writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}

						if (A54) {
							convertTag54A(info54A, TempSender, TempReceiver, results, mappings);
						}

						if (B54) {
							convertTag54B(info54B, results, mappings);
						}

						if (D54) {
							convertTag54D(info54D, results, mappings);
						}

//                        this part should i find a solution to delete duplciate code!!!!!!!!
						if (exist55a) {
							if (!info55A.isEmpty()) {
								String PartyIdentifier55A = info55A.split("\n")[0].substring(5);
								String BIC55A = info55A.split("\n")[1];

								if (PartyIdentifier55A.startsWith("//") && !PartyIdentifier55A.startsWith("//CH")) {
									BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(
											PartyIdentifier55A);
									writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
									val = getMapping("Bic", mappings);
									results.add(new ConversionResult(val.getMxPath(), BIC55A, val.getNiveau()));
								}

								if (!PartyIdentifier55A.startsWith("//") || PartyIdentifier55A.startsWith("//CH")) {
									CashAccount38 data = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55A);
									writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "55A");
									val = getMapping("Bic", mappings);
									results.add(new ConversionResult(val.getMxPath(), BIC55A, val.getNiveau()));
								}
							}

							if (!info55B.isEmpty()) {
								String PartyIdentifier55B = info55B.split("\n")[0].substring(5);
								String Location = "";
								if (info55B.split("\n").length > 1) {
									Location = info55B.split("\n")[1];
								}
								if (PartyIdentifier55B.startsWith("//") && !PartyIdentifier55B.startsWith("//CH")) {
									writeMT5XBToMXPostalAddressHandler(PartyIdentifier55B, Location, results, mappings);
								}

								if (PartyIdentifier55B.isEmpty() && !Location.isEmpty()) {
									val = getMapping("AdressLine", mappings);
									results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
									val = getMapping("Name", mappings);
									results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
								}

								if (!PartyIdentifier55B.isEmpty() && (!PartyIdentifier55B.startsWith("//")
										|| PartyIdentifier55B.startsWith("//CH"))) {
									writeMT_To_MXFinancialInstitutionAccount(
											MT_To_MXFinancialInstitutionAccount(PartyIdentifier55B), results, mappings,
											"55B");
									val = getMapping("Name", mappings);
									results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
									val = getMapping("AdressLine", mappings);
									if (!Location.isEmpty()) {
										results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
									} else {
										results.add(
												new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
									}
								}
							}

							if (!info55D.isEmpty()) {
								String PartyIdentifier55D = info55D.split("\n")[0].substring(5);
								String NameAndAddress55D = info55D.substring(PartyIdentifier55D.length() + 6);

								BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
										NameAndAddress55D);
								writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(),
										results, mappings);

								if (PartyIdentifier55D.startsWith("//") && !PartyIdentifier55D.startsWith("//CH")) {
									writeMXClearingIdentifier(MT_To_MXClearingIdentifier(PartyIdentifier55D)
											.getFinInstnId().getClrSysMmbId(), results, mappings);
								}

								if (!PartyIdentifier55D.startsWith("//") || PartyIdentifier55D.startsWith("//CH")) {
									CashAccount38 dataMX = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55D);
									writeMT_To_MXFinancialInstitutionAccount(dataMX, results, mappings, "55D");
								}
							}
						}
					}
				} else if (A53 && (B54 || D54)) {
					String PartyIdentifer53A = info53A.split("\n")[0].substring(5);
					String BIC53A = info53A.split("\n")[1];

					if (BIC53A.substring(0, 6).equals(TempSender.substring(0, 6))) {
						if (isAccount(PartyIdentifer53A)) {
							ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
							if (PartyIdentifer53A.startsWith("/C")) {
								results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
							} else {
								results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
							}

							CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifer53A);
							writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "55D");
						} else {
							ScMappingMtToMx val = getMapping("SttlmMtd", mappings);
							results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));

							if (PartyIdentifer53A.startsWith("//") && !PartyIdentifer53A.startsWith("//CH")) {
								BranchAndFinancialInstitutionIdentification6 ans = MT_To_MXClearingIdentifier(
										PartyIdentifer53A);
								writeMXClearingIdentifier(ans.getFinInstnId().getClrSysMmbId(), results, mappings);
								val = getMapping("Bic", mappings);
								results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
							}
							if (!PartyIdentifer53A.startsWith("//") || PartyIdentifer53A.startsWith("//CH")) {
								CashAccount38 cash = MT_To_MXFinancialInstitutionAccount(PartyIdentifer53A);
								writeMT_To_MXFinancialInstitutionAccount(cash, results, mappings, "53A");
								val = getMapping("Bic", mappings);
								results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
							}

							if (B54) {
								String PartyIdentifer54B = info54B.split("\n")[0].substring(5);
								String Location = "";
								if (info54B.split("\n").length > 1) {
									Location = info54B.split("\n")[1];
								}

								if (PartyIdentifer54B.startsWith("//") && !PartyIdentifer54B.startsWith("//CH")) {
									convertTag54BInstgRmbrsmntAgt(PartyIdentifer54B, Location, results, mappings);
								}
								if (!PartyIdentifer54B.startsWith("//") || PartyIdentifer54B.startsWith("//CH")) {
									convertTag54BInstgRmbrsmntAgtAcct(PartyIdentifer54B, Location, results, mappings);
								}
							}

							if (D54) {
								String partyIdentifier54D = info54D.split("\n")[0].substring(5);
								String OtherInfo = info54D.substring(partyIdentifier54D.length() + 6);
								if (partyIdentifier54D.startsWith("//") && !partyIdentifier54D.startsWith("//CH")) {
									convertTag54DInstgRmbrsmntAgt(partyIdentifier54D, results, mappings);
								}

								if (!partyIdentifier54D.startsWith("//") || partyIdentifier54D.startsWith("//CH")) {
									convertTag54DInstgRmbrsmntAgtAcct(partyIdentifier54D, results, mappings);
								}
								BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
										OtherInfo);
								writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(),
										results, mappings);
							}
						}
					}

					if (exist55a) {
						ScMappingMtToMx val;
						if (!info55A.isEmpty()) {
							String PartyIdentifier55A = info55A.split("\n")[0].substring(5);
							String BIC55A = info55A.split("\n")[1];

							if (PartyIdentifier55A.startsWith("//") && !PartyIdentifier55A.startsWith("//CH")) {
								BranchAndFinancialInstitutionIdentification6 data = MT_To_MXClearingIdentifier(
										PartyIdentifier55A);
								writeMXClearingIdentifier(data.getFinInstnId().getClrSysMmbId(), results, mappings);
								val = getMapping("Bic", mappings);
								results.add(new ConversionResult(val.getMxPath(), BIC55A, val.getNiveau()));
							}

							if (!PartyIdentifier55A.startsWith("//") || PartyIdentifier55A.startsWith("//CH")) {
								CashAccount38 data = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55A);
								writeMT_To_MXFinancialInstitutionAccount(data, results, mappings, "55A");
								val = getMapping("Bic", mappings);
								results.add(new ConversionResult(val.getMxPath(), BIC55A, val.getNiveau()));
							}
						}

						if (!info55B.isEmpty()) {
							String PartyIdentifier55B = info55B.split("\n")[0].substring(5);
							String Location = "";
							if (info55B.split("\n").length > 1) {
								Location = info55B.split("\n")[1];
							}
							if (PartyIdentifier55B.startsWith("//") && !PartyIdentifier55B.startsWith("//CH")) {
								writeMT5XBToMXPostalAddressHandler(PartyIdentifier55B, Location, results, mappings);
							}

							if (PartyIdentifier55B.isEmpty() && !Location.isEmpty()) {
								val = getMapping("AdressLine", mappings);
								results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
								val = getMapping("Name", mappings);
								results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
							}

							if (!PartyIdentifier55B.isEmpty() && (!PartyIdentifier55B.startsWith("//")
									|| PartyIdentifier55B.startsWith("//CH"))) {
								writeMT_To_MXFinancialInstitutionAccount(
										MT_To_MXFinancialInstitutionAccount(PartyIdentifier55B), results, mappings,
										"55B");
								val = getMapping("Name", mappings);
								results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
								val = getMapping("AdressLine", mappings);
								if (!Location.isEmpty()) {
									results.add(new ConversionResult(val.getMxPath(), Location, val.getNiveau()));
								} else {
									results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
								}
							}
						}

						if (!info55D.isEmpty()) {
							String PartyIdentifier55D = info55D.split("\n")[0].substring(5);
							String NameAndAddress55D = info55D.substring(PartyIdentifier55D.length() + 6);

							BranchAndFinancialInstitutionIdentification6 data = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress55D);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(data.getFinInstnId(), results,
									mappings);

							if (PartyIdentifier55D.startsWith("//") && !PartyIdentifier55D.startsWith("//CH")) {
								writeMXClearingIdentifier(
										MT_To_MXClearingIdentifier(PartyIdentifier55D).getFinInstnId().getClrSysMmbId(),
										results, mappings);
							}

							if (!PartyIdentifier55D.startsWith("//") || PartyIdentifier55D.startsWith("//CH")) {
								CashAccount38 dataMX = MT_To_MXFinancialInstitutionAccount(PartyIdentifier55D);
								writeMT_To_MXFinancialInstitutionAccount(dataMX, results, mappings, "55D");
							}
						}
					}
				}
			}
		}
		return results;
	}


	public static List<ConversionResult> metafact002(String msgType, String tag, String convFunc, String content,
													 String value, List<ScMappingMtToMx> mappings, Document doc) {
//        String content = contentFile;
// get the whole block 4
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
			System.out.println("Tag: " + tag + ", Value: " + value.trim());
			contentFileArray.add(":" + tag1 + ":" + value1);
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
		boolean exist53a = false;
		boolean exist54a = false;
		boolean exist55a = false;
		for (String element : contentFileArray) {
			if (element.matches("(?s)^:53.{1}:.*")) {
				exist53a = true;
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
				exist54a = true;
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
				exist55a = true;
				tag55.add(element);
			}
		}
		String MTScenario = "";
		String TempSender = ((Element) ((Element) doc.getElementsByTagName("Fr").item(0))
				.getElementsByTagName("FinInstnId")).getElementsByTagName("BICFI").item(0).getTextContent();
		String TempReceiver = ((Element) ((Element) doc.getElementsByTagName("To").item(0))
				.getElementsByTagName("FinInstnId")).getElementsByTagName("BICFI").item(0).getTextContent();
		List<ConversionResult> results = new ArrayList<>();
		MTScenario = MT_To_MX_Serial_CoverScenario(content, TempSender, TempReceiver);
		ScMappingMtToMx val;
		if (!exist) {
			if (MTScenario.equals("SERIAL")) {
				val = getMapping("SttlmMtd", mappings);
				results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
			}
		} else {
			if (B53 && !exist54a) {
				if (MTScenario == "SERIAL") {
					convertTag53BSttlmAcct(info53B, results, mappings);
				}
			}
			if (A53 && !exist54a) {
				if (MTScenario == "SERIAL") {
					convertTag53A(info53A, TempSender, TempReceiver, results, mappings, msgType);
				} else {
					String partyIdentifier53A = info53A.split("\n")[0].substring(5);
					String BIC53A = info53A.split("\n")[1];
					if (!isAccount(partyIdentifier53A) && BIC53A.substring(0, 6) != TempSender.substring(0, 6)
							&& BIC53A.substring(0, 6) != TempReceiver.substring(0, 6)) {
						val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));
						if (partyIdentifier53A.startsWith("//") && !partyIdentifier53A.startsWith("//CH")) {
							convertTag53ARmbrsmntAgt(partyIdentifier53A, results, mappings);
							val = getMapping("Bic", mappings);
							results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
						} else {

						}
					}
				}
			}
			if (D53 && !exist54a) {
				if (MTScenario == "SERIAL")
					convertTag53D(info53D, results, mappings);
			}
			if (!exist53a && A54) {
				String partyIdentifier54A = info54A.split("\n")[0].substring(5);
				String BIC54A = info54A.split("\n")[1];
				if (MTScenario == "SERIAL") {
					val = getMapping("SttlmMtd", mappings);
					if (BIC54A.substring(0, 8).equals(TempSender) || BIC54A.substring(0, 8).equals(TempReceiver)) {
						results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
					}
				} else {
					convertTag54A(info54A, TempSender, TempReceiver, results, mappings);
				}
			}
			if (!exist53a && (B54 || D54)) {
				if (MTScenario == "COVER") {
					val = getMapping("SttlmMtd", mappings);
					results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
					if (B54) {
						String partyIdentifier54B = info54B.split("\n")[0].substring(5);
						String location = info54B.split("\n")[1];
						if (partyIdentifier54B.startsWith("//") && !partyIdentifier54B.startsWith("//CH")) {
							convertTag54BInstgRmbrsmntAgt(partyIdentifier54B, location, results, mappings);
						}
						if (partyIdentifier54B.startsWith("//CH") || !partyIdentifier54B.startsWith("//")) {
							convertTag54BInstgRmbrsmntAgtAcct(partyIdentifier54B, location, results, mappings);
						}
					}
					if (D54) {
						String partyIdentifier54D = info54D.split("\n")[0].substring(5);
						String NameAndAddress = info54D.substring(partyIdentifier54D.length() + 6);

						if (partyIdentifier54D.startsWith("//") && !partyIdentifier54D.startsWith("//CH")) {
							convertTag54DInstgRmbrsmntAgt(partyIdentifier54D, results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}

						if (partyIdentifier54D.startsWith("//CH") || !partyIdentifier54D.startsWith("//")) {
							convertTag54DInstgRmbrsmntAgtAcct(partyIdentifier54D, results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}
					}
				}
			}
			if (A53 && A54) {
				String PartyIdentifier54A = info54A.split("\n")[0].substring(5);

				String PartyIdentifier53A = info53A.split("\n")[0].substring(5);
				if (MTScenario == "SERIAL") {
					String BIC53A = info53A.split("\n")[1];
					String BIC54A = info54A.split("\n")[1];
					if (BIC53A.length() == 8) {
						BIC53A += "XXX";
					}
					if (BIC54A.length() == 8) {
						BIC54A += "XXX";
					}
					if (BIC53A.equals(TempSender) && BIC54A.equals(TempReceiver)) {
						val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));

					} else if (BIC53A.substring(0, 6).equals(TempSender.substring(0, 6))) {
						if (isAccount(PartyIdentifier53A)) {
							val = getMapping("SttlmMtd", mappings);
							if (PartyIdentifier53A.startsWith("/C")) {
								results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
							} else {
								results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
							}
							CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A);
							writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
						}
					}
				} else {
					String BIC53A = info53A.split("\n")[1];
					String BIC54A = info54A.split("\n")[1];
					if (BIC53A.length() < 11) {
						BIC53A += "XXX";
					}
					if (BIC54A.length() < 11) {
						BIC54A += "XXX";
					}
					if (isAccount(PartyIdentifier53A)
							&& (BIC53A.substring(0, 11) != TempSender.substring(0, 11)
							&& BIC54A.substring(0, 11) != TempReceiver.substring(0, 11))
							&& (BIC53A.substring(0, 6) != TempSender.substring(0, 6))) {
						val = getMapping("SttlmMtd", mappings);
						results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));

						if (PartyIdentifier53A.startsWith("//") && !PartyIdentifier53A.startsWith("//CH")) {
							convertTag53ARmbrsmntAgt(PartyIdentifier53A, results, mappings);
							val = getMapping("Bic", mappings);
							results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
						}
						if (!PartyIdentifier53A.startsWith("//") || PartyIdentifier53A.startsWith("//CH")) {
							writeMT_To_MXFinancialInstitutionAccount(
									MT_To_MXFinancialInstitutionAccount(PartyIdentifier53A), results, mappings, "53A");
							val = getMapping("Bic", mappings);

							results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
						}
						if (PartyIdentifier54A.startsWith("//") && !PartyIdentifier54A.startsWith("//CH")) {
							convertTag54ARmbrsmntAgt(PartyIdentifier54A, results, mappings);
							val = getMapping("Bic", mappings);
							results.add(new ConversionResult(val.getMxPath(), BIC54A, val.getNiveau()));

						}
						if (!PartyIdentifier54A.startsWith("//") || PartyIdentifier54A.startsWith("//CH")) {
							writeMT_To_MXFinancialInstitutionAccount(
									MT_To_MXFinancialInstitutionAccount(PartyIdentifier54A), results, mappings, "54A");
							val = getMapping("Bic", mappings);
							results.add(new ConversionResult(val.getMxPath(), BIC54A, val.getNiveau()));
						}

					}
				}
			}
			if (B53 && exist54a && MTScenario == "SERIAL") {
				convertTag53BSttlmAcct(info53B, results, mappings);
			}
			if (D53 && exist54a) {
				if (MTScenario == "SERIAL") {
					convertTag53D_202(info53D, results, mappings);
				} else {
					String partyIdentifier53D = info53D.split("\n")[0];
					if (!isAccount(partyIdentifier53D)) {
						val = getMapping("Bic", mappings);
						results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));

						if (partyIdentifier53D.startsWith("//") && !partyIdentifier53D.startsWith("//CH")) {
							convertTag53DInstgRmbrsmntAgt(partyIdentifier53D, results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									info53D);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}
					}

					if (A54) {
						convertTag54A(info54A, TempSender, TempReceiver, results, mappings);
					}

					if (B54) {
						convertTag54B(info54B, results, mappings);
					}

					if (D54) {
						convertTag54D(info54D, results, mappings);
					}
				}
			} else if (A53 && (D54 || B54)) {
				String partyIdentifier53A = info53A.split("\n")[0].substring(5);
				String BIC53A = info53A.split("\n")[1];
				if (MTScenario == "SERIAL") {
					if (BIC53A.substring(0, 6).equals(TempSender.substring(0, 6)) && isAccount(partyIdentifier53A)) {
						val = getMapping("SttlmMtd", mappings);
						if (partyIdentifier53A.startsWith("/C")) {
//                            sttlmMtd.setTextContent("INGA");
							results.add(new ConversionResult(val.getMxPath(), "INGA", val.getNiveau()));
						} else {
							results.add(new ConversionResult(val.getMxPath(), "INDA", val.getNiveau()));
						}

						CashAccount38 ans = MT_To_MXFinancialInstitutionAccount(partyIdentifier53A);
						writeMT_To_MXFinancialInstitutionAccount(ans, results, mappings, "53A");
					}
				} else {
					val = getMapping("SttlmMtd", mappings);
					results.add(new ConversionResult(val.getMxPath(), "COVE", val.getNiveau()));
					if (partyIdentifier53A.startsWith("//CH") && !partyIdentifier53A.startsWith("//")) {
						convertTag53AIntructingReimbursementAgent(partyIdentifier53A, results, mappings);
						val = getMapping("Bic", mappings);
						results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
					}

					if (!partyIdentifier53A.startsWith("//") || partyIdentifier53A.startsWith("//CH")) {
						convertTag53AIntructingReimbursementAgentAccount(partyIdentifier53A, results, mappings);
						val = getMapping("Bic", mappings);

						results.add(new ConversionResult(val.getMxPath(), BIC53A, val.getNiveau()));
					}

//                    to be verfi
					if (B54) {
						String partyIdentifier54B = info54B.split("\n")[0].substring(5);
						String location = info54B.split("\n")[1];
						if (partyIdentifier54B.startsWith("//") && !partyIdentifier54B.startsWith("//CH")) {
							convertTag54BInstgRmbrsmntAgt(partyIdentifier53A, location, results, mappings);
						}

						if (!partyIdentifier54B.startsWith("//") || partyIdentifier54B.startsWith("//CH")) {
							convertTag54BInstgRmbrsmntAgtAcct(partyIdentifier54B, location, results, mappings);
						}

						if (partyIdentifier54B.isEmpty() && !location.isEmpty()) {
							val = getMapping("Name", mappings);
							results.add(new ConversionResult(val.getMxPath(), "NOTPROVIDED", val.getNiveau()));
							val = getMapping("AdressLine", mappings);
							results.add(new ConversionResult(val.getMxPath(), location, val.getNiveau()));
						}

					}
					if (D54) {
						String partyIdentifer54D = info54D.split("\n")[0].substring(5);
						String NameAndAddress = info54D.substring(6 + partyIdentifer54D.length(), info54D.length());
						if (partyIdentifer54D.startsWith("//") && !partyIdentifer54D.startsWith("//CH")) {
							convertTag54DInstgRmbrsmntAgt(partyIdentifer54D, results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}

						if (partyIdentifer54D.startsWith("//") || partyIdentifer54D.startsWith("//CH")) {
							convertTag54BInstgRmbrsmntAgtAcct(partyIdentifer54D, NameAndAddress, results, mappings);
							BranchAndFinancialInstitutionIdentification6 fid = MT_To_MXFinancialInstitutionNameAndUnstructuredAddress(
									NameAndAddress);
							writeMT_To_MXFinancialInstitutionNameAndUnstructuredAddress(fid.getFinInstnId(), results,
									mappings);
						}
					}
				}
			}
		}
		return results;
	}
}
