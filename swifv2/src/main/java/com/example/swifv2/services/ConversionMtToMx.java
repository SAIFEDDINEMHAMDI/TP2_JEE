package com.example.swifv2.services;


import com.example.swifv2.convFunc.ListConversionTags;
import com.example.swifv2.models.param.ConversionResult;
import com.example.swifv2.models.param.ScMappingMtToMx;
import com.example.swifv2.repositrory.param.ScMappingMtToMxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ConversionMtToMx {

	@Autowired
	private HeaderService headerService;
	@Autowired
	private ScMappingMtToMxRepository mappingRepo;
	// private Set<String> insertedPaths = new HashSet<>();
	@Autowired
	private HelperService helperService;

	public void convertMtToMxAndGenerateXml(String mtFilePath, String outputDirPath) throws IOException {
		try {
			// 1. Lecture du fichier
			File mtFile = new File(mtFilePath);
			if (!mtFile.exists()) {
				throw new IllegalArgumentException("Fichier MT non trouvé : " + mtFilePath);
			}
			String content = Files.readString(mtFile.toPath());

			// 2. Génération du nom du fichier XML
			String baseName = mtFile.getName().replaceFirst("\\.[^.]+$", "");
			// String xmlFileName = baseName + "_" + new
			// SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xml";
			String xmlFileName = baseName + ".xml";
			Path outputFilePath = Path.of(outputDirPath, xmlFileName);

			// 3. Création du document XML
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.newDocument();

			// 4. Création du root
			Element root = doc.createElement("Envelope");
			root.setAttribute("xmlns", "urn:swift:xsd:envelope");
			root.setAttribute("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
			doc.appendChild(root);

			// 5. Construction du header
			headerService.buildHeader(root, content);

			// 6. Extraction des blocs

			String block2 = "";

			if (content.contains("{3:")) {
				block2 = extractBlock(content, "{2:", "{3:");
			} else {
				block2 = extractBlock(content, "{2:", "{4:");
			}

			String block4 = "";

			if (content.contains("{5:")) {
				block4 = extractBlock(content, "{4:", "{5:");
			} else {
				block4 = extractBlock(content, "{4:", "-}");
			}
			// String msgType = (block2.length() >= 4) ? block2.substring(1, 4) : "";

			String msgType = extractMsgType(content);
			msgType = "103";
//			String categType = msgType.substring(1, 1);

			// 7. Extraction des tags
			Map<String, String> tagsMap = extractTagsWithValues(block4);

			List<ConversionResult> allResults = new ArrayList<>();

			// 8. Traitement des tags via mapping
			/*
			 * for (Map.Entry<String, String> entry : tagsMap.entrySet()) { String tag =
			 * entry.getKey(); String value = entry.getValue();
			 *
			 * List<ScMappingMtToMx> mappings = mappingRepo.findByMtTypeAndMtTag(msgType,
			 * tag); if (mappings.isEmpty()) continue;
			 *
			 * ScMappingMtToMx baseMapping = mappings.get(0);
			 *
			 * List<ConversionResult> resultList =
			 * invokeConversionFunction(baseMapping.getConvFunc(), content, value,
			 * baseMapping.getMxPath(), baseMapping.getNiveau(), baseMapping.getAttribut(),
			 * baseMapping.getMxType(), baseMapping.getMtType(), baseMapping.getMtTag(),
			 * doc);
			 *
			 * allResults.addAll(resultList); }
			 */
			helperService.getDataOfBUSINESSIDENTIFICATIONCODE();
			helperService.getDataOfExternalClearingSystemIdentification1Code();
			helperService.getDataOfCLEARINGSYSTEMCODE();
			helperService.getDataOfCOUNTRYCODE();
			helperService.getDataOfEXTERNALLOCALINSTRUMENT1CODE();
			helperService.getDataOfREASONCODE();
			helperService.getDataOfEXTERNALCATEGORYPurpose1Code();
			helperService.getDataOfExternalOrganisationIdentification1Code();
			helperService.getDataOfPersonIdentification1Code();
			helperService.getDataOfExternalServiceLevel1Code();
			helperService.getDataOfExternalStatusReason1Code();
			helperService.generateUETR();
			helperService.getDataOfexternalReturnReason1Code();

			for (Map.Entry<String, String> entry : tagsMap.entrySet()) {
				String tag = entry.getKey();
				String value = entry.getValue();
				// System.out.println("tag ++++"+tag);
				// System.out.println("tag ++++"+value);

				System.out.println("tag ===== " + tag);
				// System.out.println("convFunc ===== "+convFunc);
				System.out.println("msgType ===== " + msgType);

				List<ScMappingMtToMx> mappings = mappingRepo.findByMtTypeAndMtTag(msgType, tag);

				if (mappings.isEmpty())
					continue;
				System.out.println("mappings ===== " + mappings);
				// Prendre la première ligne uniquement pour le nom de la fonction

				String convFunc = mappings.get(0).getConvFunc();
				System.out.println("tag ===== " + tag);
				System.out.println("convFunc ===== " + convFunc);
				System.out.println("msgType ===== " + msgType);
				if (convFunc.equals("metafact003") || convFunc.equals("metafact001")) {
					continue;
				}
				List<ConversionResult> resultList = invokeConversionFunction(msgType, tag, convFunc, content, value,
						mappings, // 👈 liste complète des mappings
						doc);

				allResults.addAll(resultList);
			}

			// 9. Appel de ConvTagNull_103REJT
			// List<ConversionResult> nullRejtList =
			// invokeConversionFunction("ConvTagNull_103REJT", content, "", "", "",
			// "", msgType, msgType, "", doc);

			if (msgType.equals("103REJT")) {
				ScMappingMtToMx fakeMapping = new ScMappingMtToMx();
				fakeMapping.setMxPath("Document/TagNull"); // ou autre path par défaut
				fakeMapping.setNiveau("99.99");
				fakeMapping.setAttribut(null);
				fakeMapping.setMxType(msgType);
				fakeMapping.setMtType(msgType);
				fakeMapping.setMtTag(null);

				List<ScMappingMtToMx> nullMappings = List.of(fakeMapping);

				List<ConversionResult> nullRejtList = invokeConversionFunction(msgType, "", "ConvTagNull_103REJT",
						content, "", // pas de valeur
						nullMappings, doc);

				allResults.addAll(nullRejtList);
			}
// EXCEPTION FUNCTION
			if (msgType.equals("103RTN") || msgType.equals("202RETN")) {

				List<ConversionResult> metfact003List = invokeConversionFunction(msgType, "", "metafact003", content,
						"", // pas de valeur
						mappingRepo.findByConvFunc("metafact003"), doc);
				allResults.addAll(metfact003List);
			}

			if (msgType.equals("103RTN") || msgType.equals("202RETN") || msgType.equals("202REJT") || msgType.equals("103")) {
				List<ConversionResult> nullData = invokeConversionFunction(
						msgType,
						"",
						"ConvTagNull",
						content,
						"", // pas de valeur
						mappingRepo.findByConvFunc("ConvTagNull"),
						doc
				);
				allResults.addAll(nullData);
			}

			if (msgType.equals("103")) {
				List<ConversionResult> metafact001List = invokeConversionFunction(
						msgType,
						"",
						"metafact001",
						content,
						"", // pas de valeur
						mappingRepo.findByConvFunc("metafact001"),
						doc
				);
				allResults.addAll(metafact001List);
			}

			// 10. Tri des résultats par niveau avant insertion
			allResults.sort(Comparator.comparing(ConversionResult::getNiveau));
			// 11. Insertion XML dans l’ordre
			for (ConversionResult result : allResults) {
				createElementByPath(doc, result.getPath(), result.getValue());
			}

			// 12. Génération du fichier XML
			Transformer transformer = TransformerFactory.newInstance().newTransformer();
			Element document = (Element) doc.getElementsByTagName("Document").item(0);
			document.setAttribute("xmlns", "urn:iso:std:iso:20022:tech:xsd:pacs.004.001.09");



			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.transform(new DOMSource(doc), new StreamResult(outputFilePath.toFile()));

			System.out.println("Fichier XML généré : " + outputFilePath);

		} catch (Exception e) {
			System.err.println("Erreur lors de la conversion MT->MX : " + e.getMessage());
			e.printStackTrace();
		}
	}

	private String extractBlock(String content, String startMarker, String endMarker) {
		int start = content.indexOf(startMarker);
		int end = content.indexOf(endMarker);
		if (start >= 0 && end > start) {
			return content.substring(start + startMarker.length(), end).trim();
		}
		return "";
	}

	private Map<String, String> extractTagsWithValues(String block4) {
		Map<String, String> tagValueMap = new LinkedHashMap<>();
		String[] lines = block4.split("\n");
		String currentTag = null;
		StringBuilder valueBuilder = new StringBuilder();

		for (String line : lines) {
			line = line.trim();
			if (line.startsWith(":")) {
				if (currentTag != null) {
					tagValueMap.put(currentTag, valueBuilder.toString().trim());
				}
				int secondColon = line.indexOf(':', 1);
				if (secondColon > 1) {
					currentTag = line.substring(1, secondColon);
					valueBuilder = new StringBuilder(line.substring(secondColon + 1));
				}
			} else {
				valueBuilder.append("\n").append(line);
			}
		}
		if (currentTag != null) {
			tagValueMap.put(currentTag, valueBuilder.toString().trim());
		}
		return tagValueMap;
	}

	private List<ConversionResult> invokeConversionFunction(String msgType, String tag, String convFunc, String content,
															String value, List<ScMappingMtToMx> mappings, Document doc) {
		try {
			System.out.println("mappings :" + mappings);
			List<String> paths = mappings.stream().map(ScMappingMtToMx::getMxPath).toList();
			System.out.println("paths :" + paths);

			Method method = ListConversionTags.class.getMethod(convFunc, String.class, // msgType
					String.class, // tag
					String.class, // content
					String.class, // value
					List.class, // mappings
					Document.class // doc
			);
			Object result = method.invoke(null, msgType, tag, content, value, mappings, doc);
			if (result instanceof List<?>) {
				return ((List<?>) result).stream().filter(ConversionResult.class::isInstance)
						.map(ConversionResult.class::cast).toList();
			}
		} catch (Exception e) {
			System.err.println("❌ Erreur d'appel " + convFunc + ": " + e.getMessage());
			e.printStackTrace();
		}
		return Collections.emptyList();
	}

	private void createElementByPath(Document doc, String path, String value) {
//      if (insertedPaths.contains(path))
//         return;

		String[] parts = path.split("/");
		Element current = doc.getDocumentElement();

		for (int i = 0; i < parts.length - 1; i++) {
			if (parts[i].isEmpty())
				continue;
			NodeList existingChildren = current.getElementsByTagName(parts[i]);
			Element next = null;

			for (int h = 0; h < existingChildren.getLength(); h++) {
				Element candidate = (Element) existingChildren.item(h);
				if (candidate.getParentNode() == current) {
					next = candidate;
					break;
				}
			}
			if (next == null) {
				next = doc.createElement(parts[i]);
				current.appendChild(next);
			}
			current = next;
		}
		System.out.println("the last path part is " + parts[parts.length - 1]);
		Element last = doc.createElement(parts[parts.length - 1]);
		System.out.println("the last path is " + parts[parts.length - 1] + " the value is " + value);
		if (!value.contains("----")) {
			last.setTextContent(value);
		} else {
			last.setAttribute("Ccy", value.split("----")[1]);
			last.setTextContent(value.split("----")[0]);
		}

		current.appendChild(last);
	}

	public String extractMsgType(String msgContent) {
		String msgType = "";

		String block2 = extractBlock(msgContent, "{2:", "{4:");
		String categType = (block2.length() >= 4) ? block2.substring(1, 4) : "";

		// Extraire bloc 3
		String block3 = extractBlock(msgContent, "{3:", "{4:");
		String tag119Value = extractTagFromBlock(block3, "119");

		String block4 = extractBlock(msgContent, "{4:", "-}");
		Map<String, String> tagsMap = extractTagsWithValues(block4);

		String tag72Value = tagsMap.get("72"); // null si absent

		if ("103".equals(categType)) {
			// msgType = "103"; // valeur par défaut

			if (tag72Value != null) {
				String[] lines = tag72Value.split("\\n");
				if (lines.length > 0) {
					String line1 = lines[0].trim();
					if (line1.startsWith("/RETN/")) {
						msgType = "103RTN";
					} else if (line1.startsWith("/REJT/")) {
						msgType = "103REJT";
					}
				}
			}

		} else if ("202".equals(categType)) {
			// msgType = "202"; // valeur par défaut

			if ("COV".equals(tag72Value)) {
				msgType = "202COV";
			} else if (tag72Value != null) {
				String[] lines = tag72Value.split("\\n");
				if (lines.length > 0) {
					String line1 = lines[0].trim();
					if (line1.startsWith("/RETN/")) {
						msgType = "202RETN";
					} else if (line1.startsWith("/REJT/")) {
						msgType = "202REJT";
					}
					//msgType = "202RETN";
				}
			}
		}

		return msgType;
	}

	private String extractTagFromBlock(String block, String tag) {
		if (block == null || block.isEmpty())
			return null;

		// Rechercher une chaîne du type {119:XXX}
		String pattern = "\\{" + tag + ":(.*?)\\}";
		Matcher matcher = Pattern.compile(pattern).matcher(block);
		if (matcher.find()) {
			return matcher.group(1).trim();
		}

		return null;
	}

}
