package com.example.swifv2.services;


import com.example.swifv2.models.mt.Ns_Mt_Details;
import com.example.swifv2.models.mt.Ns_Mt_File;
import com.example.swifv2.models.mt.Sc_Mt_Details;
import com.example.swifv2.models.mt.Sc_Mt_File;
import com.example.swifv2.models.param.ScConversion;
import com.example.swifv2.models.param.ScParamGlobal;
import com.example.swifv2.repositrory.mt.NsMtDetailsRepository;
import com.example.swifv2.repositrory.mt.NsMtFileRepository;
import com.example.swifv2.repositrory.mt.ScMtDetailsRepository;
import com.example.swifv2.repositrory.mt.ScMtFileRepository;
import com.example.swifv2.repositrory.param.ScConversionRepository;
import com.example.swifv2.repositrory.param.ScParamGlobalRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.rowset.serial.SerialClob;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Clob;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class MtService {

	private static final String SCMT_PARAM_KEY = "BB";

	@Autowired
	private ScMtFileRepository scMtFileRepo;
	@Autowired
	private ScMtDetailsRepository scMtDetailsRepo;
	@Autowired
	private NsMtFileRepository nsMtFileRepo;
	@Autowired
	private NsMtDetailsRepository nsMtDetailsRepo;
	@Autowired
	private ScParamGlobalRepository paramGlobalRepo;

	@Autowired
	private ScConversionRepository scConversionRepo;



	@Transactional
	public Sc_Mt_File processMtFile(File file, Long detectId) throws IOException, SQLException {
		System.out.println("we are in processMtFile");
		String filename = file.getName();
		byte[] content = Files.readAllBytes(file.toPath());
		List<String> lines = Files.readAllLines(file.toPath());
		//Clob msgOrig = new SerialClob(content.toCharArray());
		
		String rawText = new String(content);
		Clob msgOrig = new SerialClob(rawText.toCharArray());

		String msgType = extractMessageType(rawText);
		return processAsScMt(filename, content, lines, msgOrig, rawText, msgType, detectId);

//		if (isMessageTypeAllowed(msgType)) {
////			return processAsScMt(filename, content, lines, msgOrig, rawText, msgType, detectId);
//		} else {
//			System.out.println("we are in else");
//			processAsNsMt(filename, content, lines, msgOrig, rawText, msgType, detectId);
//
//	//SAVE SC_CONVERSION
//
//			Ns_Mt_File nsMtfilee = nsMtFileRepo.findByDetectId(detectId)
//					.orElseThrow(() -> new RuntimeException("Paramètre " + detectId + " non trouvé"));
//
//	            ScConversion Db_Conversion = new ScConversion();
//
//	            Db_Conversion.setAmount(nsMtfilee.getAmount());
//	            Db_Conversion.setBicDe(nsMtfilee.getBicDe());
//	            Db_Conversion.setBicEm(nsMtfilee.getBicEm());
//	            Db_Conversion.setCurrency(nsMtfilee.getCurrency());
//	            Db_Conversion.setCustomerAccount(nsMtfilee.getCustomerAccount());
//	            Db_Conversion.setFilename(nsMtfilee.getFilename());
//	            Db_Conversion.setMsgType(nsMtfilee.getMsgType());
//	            Db_Conversion.setMtMsgOrig(nsMtfilee.getMsgOrig());
//	            Db_Conversion.setUetr(nsMtfilee.getUetr());
//	            Db_Conversion.setSens("E");
//	            Db_Conversion.setCreatedAt(nsMtfilee.getCreatedAt());
//	            Db_Conversion.setTag71A(nsMtfilee.getTag71A());
//	            Db_Conversion.setToConvert("N");
//	            Db_Conversion.setStatus("NC");
//	            scConversionRepo.save(Db_Conversion);
//			//
//
//
//			return null; // ou tu peux lever une exception si tu veux forcer un traitement spécifique
//		}
	}

	private boolean isMessageTypeAllowed(String msgType) {
		try {
			ScParamGlobal param = paramGlobalRepo.findByElementName(SCMT_PARAM_KEY)
					.orElseThrow(() -> new RuntimeException("Paramètre " + SCMT_PARAM_KEY + " non trouvé"));

			// log.info("Paramètre trouvé: {}", param.getElementValue());

			String[] allowedTypes = param.getElementValue().split("\\*");
			boolean isAllowed = Arrays.asList(allowedTypes).contains(msgType);

			// log.info("Types autorisés: {}", Arrays.toString(allowedTypes));
			// log.info("Le type {} est autorisé ? {}", msgType, isAllowed);

			return isAllowed;
		} catch (Exception e) {
			// log.error("Erreur dans isMessageTypeAllowed: {}", e.getMessage());
			throw e;
		}
	}

	private Sc_Mt_File processAsScMt(String filename, byte[] content, List<String> lines, Clob msgOrig, String rawText,
			String msgType, Long detectId) throws SQLException {
		Sc_Mt_File mtFile = createScMtFile(filename, msgOrig, rawText, msgType, detectId);
		Map<String, StringBuilder> tagMap = parseTags(lines);

		extractSpecificTags(tagMap, mtFile);
		mtFile = scMtFileRepo.save(mtFile);
		saveMtElements(tagMap, mtFile.getId(), true);
		return mtFile;
	}

	private void processAsNsMt(String filename, byte[] content, List<String> lines, Clob msgOrig, String rawText,
			String msgType, Long detectId) throws SQLException {
		Ns_Mt_File nsFile = createNsMtFile(filename, msgOrig, rawText, msgType, detectId);
		Map<String, StringBuilder> tagMap = parseTags(lines);
		extractSpecificTags(tagMap, nsFile);
		nsFile = nsMtFileRepo.save(nsFile);
		saveMtElements(tagMap, nsFile.getId(), false);
		// log.info("Fichier NS_MT traité et sauvegardé avec ID: {}", nsFile.getId());
	}

	private Sc_Mt_File createScMtFile(String filename, Clob msgOrig, String rawText, String msgType, Long detectId) {
		Sc_Mt_File file = new Sc_Mt_File();
		file.setFilename(filename);
		file.setCreatedAt(LocalDateTime.now());
		file.setUpdatedAt(LocalDateTime.now());
		//file.setMsgOrig(msgOrig);
		file.setMsgOrig(msgOrig);
		file.setDetectId(detectId);
		// file.setStatus("NEW");
		extractSwiftHeaderData(rawText, file);
		return file;
	}

	private Ns_Mt_File createNsMtFile(String filename, Clob msgOrig, String rawText, String msgType, Long detectId) {
		Ns_Mt_File file = new Ns_Mt_File();
		file.setFilename(filename);
		file.setCreatedAt(LocalDateTime.now());
		file.setUpdatedAt(LocalDateTime.now());
		file.setMsgOrig(msgOrig);
		file.setDetectId(detectId);
		//file.setStatus("NEW");
		extractSwiftHeaderData(rawText, file);
		return file;
	}

	private String extractMessageType(String text) {
		String block2 = extractBlock(text, "2");
		return (block2 != null && block2.length() >= 4) ? block2.substring(1, 4) : "UNKN";
	}

	private Map<String, StringBuilder> parseTags(List<String> lines) {
		Map<String, StringBuilder> tagMap = new LinkedHashMap<>();
		String currentTag = null;

		for (String line : lines) {
			if (line.startsWith(":")) {
				int secondColon = line.indexOf(':', 1);
				if (secondColon > 1) {
					currentTag = line.substring(1, secondColon);
					String value = line.substring(secondColon + 1).trim();
					tagMap.put(currentTag, new StringBuilder(value));
				}
			} else if (currentTag != null) {
				tagMap.get(currentTag).append("|").append(line.trim());
			}
		}
		return tagMap;
	}

	private void extractSpecificTags(Map<String, StringBuilder> tagMap, Sc_Mt_File mtFile) {
		for (Map.Entry<String, StringBuilder> entry : tagMap.entrySet()) {
			String tag = entry.getKey();
			String value = entry.getValue().toString();

			switch (tag) {
			case "32A":
				if (value.length() >= 14) {
					mtFile.setCurrency(value.substring(6, 9));
					try {
						double amount = Double.parseDouble(value.substring(9).replace(",", "."));
						mtFile.setAmount(amount);
					} catch (NumberFormatException e) {
						// log.warn("Erreur parsing montant dans :32A: {}", value);
					}
				}
				break;
			case "32B":
				if (value.length() >= 14) {
					mtFile.setCurrency(value.substring(6, 9));
					try {
						double amount = Double.parseDouble(value.substring(9).replace(",", "."));
						mtFile.setAmount(amount);
					} catch (NumberFormatException e) {
						// log.warn("Erreur parsing montant dans :32A: {}", value);
					}
				}
				break;
			case "71A":
				mtFile.setTag71A(value);
				break;
			case "50K":
			case "50A":
			case "50F":
				mtFile.setCustomerAccount(extractIban(value));
				break;

			}
		}
	}

	private void extractSpecificTags(Map<String, StringBuilder> tagMap, Ns_Mt_File nsFile) {
		for (Map.Entry<String, StringBuilder> entry : tagMap.entrySet()) {
			String tag = entry.getKey();
			String value = entry.getValue().toString();

			if ("32A".equals(tag) && value.length() >= 14) {
				nsFile.setCurrency(value.substring(6, 9));
				try {
					nsFile.setAmount(Double.parseDouble(value.substring(9).replace(",", ".")));
				} catch (NumberFormatException e) {
					// log.warn("Erreur parsing montant dans :32A: {}", value);
				}
			}
		}
	}

	private void saveMtElements(Map<String, StringBuilder> tagMap, Long fileId, boolean isSc) {
		int order = 0;
		for (Map.Entry<String, StringBuilder> entry : tagMap.entrySet()) {
			if (isSc) {
				Sc_Mt_Details element = new Sc_Mt_Details();
				element.setFileId(fileId);
				element.setElementName(entry.getKey());
				element.setElementValue(entry.getValue().toString());
				element.setOrderTag(order);
				scMtDetailsRepo.save(element);
			} else {
				Ns_Mt_Details element = new Ns_Mt_Details();
				element.setFileId(fileId);
				element.setElementName(entry.getKey());
				element.setElementValue(entry.getValue().toString());
				element.setOrderTag(order);
				nsMtDetailsRepo.save(element);
			}
			order++;
		}
	}

	private void extractSwiftHeaderData(String text, Sc_Mt_File mtFile) {
		String block1 = extractBlock(text, "1");
		if (block1 != null && block1.length() >= 15) {
			mtFile.setBicEm(block1.substring(3, 15));
		}

		String block2 = extractBlock(text, "2");
		if (block2 != null && block2.length() >= 14) {
			String msgType = block2.substring(1, 4);
			mtFile.setMsgType(msgType);
			mtFile.setBicDe(block2.substring(4, 16));

			if (msgType.matches("\\d{3}")) {
				mtFile.setMsgCateg(msgType);
			}
		}
				
    //Extraction UETR
			 String uetr = extractUetr(text);
            if (uetr != null) {
                mtFile.setUetr(uetr);
            }

	}
	
	private String extractUetr(String rawText) {
        Pattern pattern = Pattern.compile("\\{121:([a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12})\\}");
        Matcher matcher = pattern.matcher(rawText);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

	private void extractSwiftHeaderData(String text, Ns_Mt_File nsFile) {
		String block1 = extractBlock(text, "1");
		if (block1 != null && block1.length() >= 15) {
			nsFile.setBicEm(block1.substring(3, 15));
		}

		String block2 = extractBlock(text, "2");
		if (block2 != null && block2.length() >= 14) {
			String msgType = block2.substring(1, 4);
			nsFile.setMsgType(msgType);
			nsFile.setBicDe(block2.substring(4, 16));

			if (msgType.matches("\\d{3}")) {
				nsFile.setMsgCateg(msgType);
			}
		}
		
	//Extraction UETR
		 String uetr = extractUetr(text);
       if (uetr != null) {
    	   nsFile.setUetr(uetr);
       }
	}

	private String extractBlock(String text, String blockNumber) {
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

	private String extractIban(String value) {
		if (value.startsWith("/")) {
			int pipeIndex = value.indexOf('|');
			return (pipeIndex > 1) ? value.substring(1, pipeIndex).trim() : value.substring(1).trim();
		}
		return value;
	}
	
}
