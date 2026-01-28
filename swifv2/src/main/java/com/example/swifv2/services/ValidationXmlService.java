package com.example.swifv2.services;

import com.example.swifv2.models.mx.Sc_Mx_Details;
import com.example.swifv2.models.mx.Sc_Mx_File;
import com.example.swifv2.repositrory.mx.ScMxDetailsRepository;
import com.example.swifv2.repositrory.mx.ScMxFileRepository;
import com.example.swifv2.repositrory.param.ScMappingDirectoryRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.sql.rowset.serial.SerialClob;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.nio.file.Files;
import java.sql.Clob;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ValidationXmlService {
	
	private static final Logger log = LoggerFactory.getLogger(ValidationXmlService.class);

	@Autowired
	private ScMappingDirectoryRepository mappDireRepo;
	@Autowired
	private ScMxFileRepository mxFileRepo;
	@Autowired
	private ScMxDetailsRepository mxDetailsRepo;
	
	public Sc_Mx_File processMxFile(File file, Long detectId) {
	    try {
	        // 1. Lire le contenu du fichier XML
	        String rawText = Files.readString(file.toPath());
	        Clob msgOrig = new SerialClob(rawText.toCharArray());

	        // 2. Insérer dans SC_MX_FILE
	        Sc_Mx_File fileXml = new Sc_Mx_File();
	        fileXml.setFilename(file.getName());
	        fileXml.setMsgOrig(msgOrig);
	        fileXml.setCreatedAt(LocalDateTime.now());
	        fileXml.setDetectId(detectId);
	        mxFileRepo.save(fileXml); // Persist pour récupérer l'ID

	        // 3. Parser et insérer dans SC_MX_DETAILS
	        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
	        Document doc = builder.parse(file);
	        Element root = doc.getDocumentElement();

	        parseElement(root, fileXml.getId(), null, 0, 1);

	        log.info("Fichier XML analysé et stocké : {}", file.getName());
	        return fileXml;

	    } catch (Exception e) {
	        log.error("Erreur lors du parsing du fichier XML : {}", file.getName(), e);
	        return null;
	    }
	}
	private void insertDetailsFromXml(File file, Long fileId) {
	    try {
	        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	        DocumentBuilder builder = factory.newDocumentBuilder();
	        Document doc = builder.parse(file);

	        Element root = doc.getDocumentElement();
	        List<Sc_Mx_Details> detailsList = new ArrayList<>();

	        // Démarrer le parsing récursif
	        parseElementRecursive(root, fileId, null, 0, 0, detailsList);

	        // Sauvegarder en base
	        mxDetailsRepo.saveAll(detailsList);

	    } catch (Exception e) {
	        log.error("Erreur lors du parsing XML pour les détails", e);
	    }
	}
	
	private void parseElementRecursive(
	        Element element, Long fileId, Long parentId,
	        int depth, int order, List<Sc_Mx_Details> detailsList
	) {
	    Sc_Mx_Details detail = new Sc_Mx_Details();
	    detail.setFileId(fileId);
	    detail.setParentId(parentId);
	    detail.setElementName(element.getTagName());
	    detail.setElementValue(element.getTextContent().trim());
	    detail.setDepth(depth);
	    detail.setOrderIndex(order);
	    detailsList.add(detail);

	    NodeList children = element.getChildNodes();
	    int childOrder = 0;

	    for (int i = 0; i < children.getLength(); i++) {
	        Node node = children.item(i);
	        if (node instanceof Element) {
	            parseElementRecursive((Element) node, fileId, detail.getId(), depth + 1, childOrder++, detailsList);
	        }
	    }
	}


	private void parseElement(Element element, Long fileId, Sc_Mx_Details parent, int depth, int orderIndex) {
	    Sc_Mx_Details current = new Sc_Mx_Details();
	    current.setFileId(fileId);
	    current.setElementName(element.getTagName());
	    current.setDepth(depth);
	    current.setOrderIndex(orderIndex);
	    if (parent != null) {
	        current.setParentId(parent.getId());
	    }

	    List<String> structureTags = List.of("Envelope", "AppHdr", "Document", "FIToFICstmrCdtTrf", "GrpHdr");

	    boolean hasChildElements = false;
	    NodeList children = element.getChildNodes();
	    for (int i = 0; i < children.getLength(); i++) {
	        Node child = children.item(i);
	        if (child.getNodeType() == Node.ELEMENT_NODE) {
	            hasChildElements = true;
	            break;
	        }
	    }

	    if (!hasChildElements && !structureTags.contains(current.getElementName())) {
	        current.setElementValue(element.getTextContent().trim());
	    } else {
	        current.setElementValue(null);
	    }

	    mxDetailsRepo.save(current); // Sauvegarde pour récupérer l’ID

	    int childOrder = 1;
	    for (int i = 0; i < children.getLength(); i++) {
	        Node child = children.item(i);
	        if (child.getNodeType() == Node.ELEMENT_NODE) {
	            parseElement((Element) child, fileId, current, depth + 1, childOrder++);
	        }
	    }
	}

	
	

}
