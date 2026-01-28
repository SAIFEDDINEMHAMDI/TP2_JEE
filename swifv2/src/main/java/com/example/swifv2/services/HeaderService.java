package com.example.swifv2.services;


import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.example.swifv2.convFunc.ConvertionFunction.isAccount;

@Service
public class HeaderService {

	public void buildHeader(Element parent, String messageContent) throws Exception {
		Document doc = parent.getOwnerDocument();
		String header = messageContent;
		String block1 = "";
		int i = 0;
		for (i = 1; i < header.length(); i++) {
			if (header.startsWith("{2:", i))
				break;
			if (header.charAt(i) != '\n')
				block1 += header.charAt(i);
		}

		String block2 = "";

		i += 3;
		for (; i < header.length(); i++) {
			if (header.startsWith("{3:", i) || header.startsWith("{4:", i))
				break;
			if (header.charAt(i) != '\n')
				block2 += header.charAt(i);
		}

		String block3 = "";
		if (header.indexOf("{3:", i) >= 0) {
			i += 3;
			for (; i < header.length(); i++) {
				if (header.startsWith("{4:", i))
					break;
				if (header.charAt(i) != '\n')
					block3 += header.charAt(i);
			}
		}

		String block4 = "";
		String BizMsgIdr = "";
		int ok = 0;
		i += 3;
//         for (; i < header.length(); i++) {
//             if (header.startsWith("{5:", i))
//                 break;
//             if (header.startsWith(":20:", i)) {
//                 int j = i + 4;
//                 for (; j < header.length() && header.charAt(j) != '\n'; j++)
//                     BizMsgIdr += header.charAt(j);
//                 i = j;
//                 block4 = BizMsgIdr;
//             }
//             if (header.charAt(i) != '\n') {
//                 block4 += header.charAt(i);
//             }
//         }

		ArrayList<String> contentFileArray = extrackBlock4(header);
		String info72 = "";
		String info20 = "";
		for (String element : contentFileArray) {
			if (element.matches("(?s)^:72:.*")) {
				info72 = element;
			}

			if (element.matches("(?s)^:20:.*")) {
				info20 = element;
			}
		}

//         String block5 = "";
		//
////         i += 3;
//         for (i = header.indexOf("{5:"); i < header.length(); i++) {
//             if (header.startsWith("}", i))
//                 break;
//             if (header.charAt(i) != '\n')
//                 block5 += header.charAt(i);
//         }

		System.out.println("block1 " + block1 + " block2 " + block2 + " block3 " + block3 + " block4 " + block4);

//         BizMsgIdr = BizMsgIdr.substring(0, BizMsgIdr.length() - 2);

		String PssblDplct = "false";
		if (header.contains("{PDE:}"))
			PssblDplct = "true";

//       String ans = "<AppHdr xmlns=\"urn:iso:std:iso:20022:tech:xsd:head.001.001.02\">\n<Fr>\n<FIId>\n<FinInstnId>\n";

//         Element appHdr = document.createElementNS("urn:iso:std:iso:20022:tech:xsd:head.001.001.02", "AppHdr");

		String bicfi = block1.substring(5, 17);
//         bicfi = bicfi.substring(0, 8) + bicfi.substring(9);
		String bicfiFr = "";
		String bicfiTo = "";
		String BICFI = block2.substring(4, block2.length() - 2);
//         si O  BICFI from block 1 sinon BICFI from block2
//      if (block2.charAt(0) == 'I') {
//         bicfiFr = block2.substring(4, 15);
//         bicfiFr = bicfiFr.substring(0, 8) + bicfiFr.substring(9);
//         bicfiTo = BICFI.substring(0, 8) + BICFI.substring(9);
//      } else {
//         bicfiTo = bicfi.substring(0, 8) + bicfi.substring(9);
//         bicfiFr = BICFI.substring(0, 8) + BICFI.substring(9);
//      }

		if (block2.charAt(0) == 'I') {
			bicfiFr = block2.substring(4, 15);
			bicfiFr = bicfi.substring(0, 8) + bicfi.substring(9);
			bicfiTo = BICFI.substring(0, 8) + BICFI.substring(9);
		} else {
			bicfiTo = bicfi.substring(0, 8) + bicfi.substring(9);
			bicfiFr = BICFI.substring(10, 19) + BICFI.substring(20, 22);
		}

//       ans += "<BICFI>" + bicfi + "</BICFI>\n";
//         String BICFI = "";

		String Prty = block2.charAt(block2.length() - 2) + "";
		if (Prty == "U")
			Prty = "HIGH";
		else
			Prty = "NORM";

		String packs = "";
		String bizSwiftMsg = "";
		if (block2.startsWith("103", 1)) {
			if (info72.startsWith("/RETN/", 4)) {
				packs = "pacs004.001.08";

			} else if (info72.startsWith("/REJT/", 4))
				packs = "pacs002.001.10";
			else
				packs = "pacs008.001.08";
			bizSwiftMsg = "swift.cbprplus.03";
		} else if (block2.startsWith("202", 1)) {
			if (info72.startsWith("/REJT/", 4)) {
				packs = "pacs002.001.10";
			} else if (info72.startsWith("/RETN/", 4)) {
				packs = "pacs004.001.08";
			} else {
				packs = "pacs009.001.08";
			}

			if (block3.contains("{119:"))
				bizSwiftMsg += "swift.cbprplus.cov.03";
			else if (MT_To_MX_Serial_CoverScenario(header, bicfiFr, bicfiTo).equals("COVER")) {
				bizSwiftMsg += "swift.cbprplus.adv.03";
			} else {
				bizSwiftMsg = "swift.cbprplus.03";
			}
		}

		String pattern = "YYYY-MM-dd hh:mm:ss";
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
		String date = simpleDateFormat.format(new Date());
		String normalDate = date.split(" ")[0];
		String hoursMinutesSeconds = date.split(" ")[1];
		String CreDt = normalDate + "T" + hoursMinutesSeconds + "+" + hoursMinutesSeconds.split(":")[1] + ":"
				+ hoursMinutesSeconds.split(":")[2];


		// Création des éléments AppHdr sous le parent (root)
		Element appHdr = doc.createElementNS("urn:iso:std:iso:20022:tech:xsd:head.001.001.02", "AppHdr");
		parent.appendChild(appHdr);

		// From
		Element fr = doc.createElement("Fr");
		Element fiidFr = doc.createElement("FIId");
		Element finInstnFr = doc.createElement("FinInstnId");
		Element bicfiFrE = doc.createElement("BICFI");
		bicfiFrE.setTextContent(bicfiFr);
		finInstnFr.appendChild(bicfiFrE);
		fiidFr.appendChild(finInstnFr);
		fr.appendChild(fiidFr);
		appHdr.appendChild(fr);

		// To
		Element to = doc.createElement("To");
		Element fiidTo = doc.createElement("FIId");
		Element finInstnTo = doc.createElement("FinInstnId");
		Element bicfiToE = doc.createElement("BICFI");
		bicfiToE.setTextContent(bicfiTo);
		finInstnTo.appendChild(bicfiToE);
		fiidTo.appendChild(finInstnTo);
		to.appendChild(fiidTo);
		appHdr.appendChild(to);
		BizMsgIdr = info20.substring(4).split("\n")[0];
		String BizMsgIdrFinal = "";
		appendElement(doc, appHdr, "BizMsgIdr", info20.substring(4).split("\n")[0]);
		appendElement(doc, appHdr, "MsgDefIdr", packs);
		appendElement(doc, appHdr, "BizSvc", bizSwiftMsg);
		appendElement(doc, appHdr, "CreDt", "9999-12-31T00:00:00+00:00");
		appendElement(doc, appHdr, "PssblDplct", PssblDplct);
		appendElement(doc, appHdr, "Prty", Prty);
	}

	private void appendElement(Document doc, Element parent, String tag, String value) {
		Element el = doc.createElement(tag);
		el.setTextContent(value);
		parent.appendChild(el);
	}

	public static ArrayList<String> extrackBlock4(String contentFile) {
		String content = contentFile;
// get the whole block 4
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

		return contentFileArray;
	}

	public static String MT_To_MX_Serial_CoverScenario(String content, String TempSender, String TempReceiver) throws ParserConfigurationException, TransformerException {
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
