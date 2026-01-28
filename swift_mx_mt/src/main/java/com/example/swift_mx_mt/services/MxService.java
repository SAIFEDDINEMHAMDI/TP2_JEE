package com.example.swift_mx_mt.services;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Clob;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

import javax.sql.rowset.serial.SerialBlob;
import javax.sql.rowset.serial.SerialClob;

import com.example.swift_mx_mt.models.mt.Ns_Mt_Details;
import com.example.swift_mx_mt.models.mt.Ns_Mt_File;
import com.example.swift_mx_mt.models.mx.Sc_Mx_Details;
import com.example.swift_mx_mt.models.mx.Sc_Mx_File;
import com.example.swift_mx_mt.models.param.Sc_Mapping_Directory;
import com.example.swift_mx_mt.repository.mt.NsMtDetailsRepository;
import com.example.swift_mx_mt.repository.mt.NsMtFileRepository;
import com.example.swift_mx_mt.repository.mx.ScMxDetailsRepository;
import com.example.swift_mx_mt.repository.mx.ScMxFileRepository;
import com.example.swift_mx_mt.repository.param.ScMappingDirectoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MxService {
	

	private final ScMappingDirectoryRepository mappingDirectoryRepo;

	

	private final ScMxFileRepository scMxFileRepo;

	

	private final ScMxDetailsRepository scMxDetailsRepo;

	

	private final NsMtFileRepository nsMtFileRepo;

	private final NsMtDetailsRepository nsMtDetailsRepository;

	public MxService(ScMappingDirectoryRepository mappingDirectoryRepo, ScMxFileRepository scMxFileRepo, ScMxDetailsRepository scMxDetailsRepo, NsMtFileRepository nsMtFileRepo, NsMtDetailsRepository nsMtDetailsRepository) {
		this.mappingDirectoryRepo = mappingDirectoryRepo;
		this.scMxFileRepo = scMxFileRepo;
		this.scMxDetailsRepo = scMxDetailsRepo;
		this.nsMtFileRepo = nsMtFileRepo;
		this.nsMtDetailsRepository = nsMtDetailsRepository;
	}

	/**

	 * Processus principal : ingestion, enregistrement, déplacement et comparaison

	 */

	@Transactional

	public void processMessage(File file) throws IOException, SQLException {

		byte[] content = Files.readAllBytes(file.toPath());

		String rawText = new String(content);

		String filename = file.getName();
		String inDir = file.getParent();
		System.out.println("111111111111111111111111111111111111111111111");
		System.out.println(inDir);
		// Récupération des répertoires via SC_MAPPING_Directory

		Sc_Mapping_Directory mapping = mappingDirectoryRepo.findByRepInEquals(inDir)

				.orElseThrow(() -> new RuntimeException("Aucune correspondance dans SC_MAPPING_Directory"));



		String outDir = mapping.getRepOut();

		if (isMxMessage(rawText)) {

			Sc_Mx_File mxFile = createScMxFile(filename, content);

			scMxFileRepo.save(mxFile);

			saveMxDetails(mxFile.getId(), rawText);

//			log.info("Fichier MX sauvegardé en base avec ID {}", mxFile.getId());

		} else {

			Ns_Mt_File mtFile = createNsMtFile(filename, content);

			nsMtFileRepo.save(mtFile);

			saveMtDetails(mtFile.getId(), rawText);

//			log.info("Fichier MT sauvegardé en NS_MT avec ID {}", mtFile.getId());
// Déplacement du fichier depuis "inDir" vers "outDir"

			File outFile = new File(outDir, filename);

			Files.copy(file.toPath(), outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

			// Comparaison des contenus

			boolean identical = Arrays.equals(content, Files.readAllBytes(outFile.toPath()));

			if (!identical) {

				throw new RuntimeException("Fichiers différents : entrée vs déplacement vers OUT");

			}

//			log.info("Fichier déplacé et vérifié avec succès : {}", filename);
		}



	}

	/** Détecte un message MX (XML ISO 20022) par ses balises */

	private boolean isMxMessage(String content) {

		return content.trim().startsWith("<?xml");

	}

	/** Construction de la base de l'entité SC_MX_FILE */

	private Sc_Mx_File createScMxFile(String filename, byte[] content) throws SQLException {

		Sc_Mx_File file = new Sc_Mx_File();

		file.setFilename(filename);

		file.setReceivedAt(LocalDateTime.now());

		//file.setMsgOrig(new String(content, StandardCharsets.UTF_8));
		String rawText = new String(content, StandardCharsets.UTF_8);
		
		
		Clob msgOrig = new SerialClob(rawText.toCharArray());
		file.setMsgOrig(msgOrig);
		return file;

	}

	/** Construction de la base de l'entité NS_MT_FILE pour messages MT reçus */

	private Ns_Mt_File createNsMtFile(String filename, byte[] content) throws SQLException {

		Ns_Mt_File file = new Ns_Mt_File();

		file.setFilename(filename);

		file.setCreatedAt(LocalDateTime.now());

		file.setUpdatedAt(LocalDateTime.now());
		String rawText = new String(content);
		file.setMsgOrig(new SerialClob(rawText.toCharArray()));

		file.setMsgType("MT");

		return file;

	}

	/** Sauvegarde des détails (ligne par ligne) pour un message MX */

	private void saveMxDetails(Long fileId, String content) {

		List<String> lines = Arrays.asList(content.split("\\R"));

		int order = 0;

		for (String line : lines) {
			System.out.println("line is " + line);
			Sc_Mx_Details detail = new Sc_Mx_Details();

			detail.setFileId(fileId);

			detail.setElementName("L" + order);

			detail.setElementValue(line.trim());

			scMxDetailsRepo.save(detail);

		}

	}

	/** Sauvegarde des détails pour un message MT dans NS_MT_DETAILS */

	private void saveMtDetails(Long fileId, String content) {

		List<String> lines = Arrays.asList(content.split("\\R"));

		int order = 0;

		for (String line : lines) {

			Ns_Mt_Details detail = new Ns_Mt_Details();

			detail.setFileId(fileId);

			detail.setElementName("L" + order);

			detail.setElementValue(line.trim());

			detail.setOrderTag(order++);

			nsMtDetailsRepository.save(detail);

		}

	}

}
