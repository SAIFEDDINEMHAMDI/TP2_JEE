package com.example.swifv2.workers;

import com.example.swifv2.models.mt.Sc_Mt_File;
import com.example.swifv2.models.param.FileTask;
import com.example.swifv2.models.param.ScDetectionFile;
import com.example.swifv2.repositrory.mt.ScMtFileRepository;
import com.example.swifv2.services.MtService;
import com.example.swifv2.services.ScDetectionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class MtParserWorker {

	private static final Logger log = LoggerFactory.getLogger(MtParserWorker.class);
	@Autowired
	private ScDetectionService scDetectionService;
	@Autowired
	private MtService mtService;
	@Autowired
	private ScMtFileRepository scMtFileRepository;

	public void process(FileTask task) {
		try {
			
			ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
			Path filePath = Paths.get(dbFile.getFilePath());
			File file = filePath.toFile();
			log.info("Master2 processing file: {} | Thread: {}", file.getPath(), Thread.currentThread().getName());
			Sc_Mt_File mtFile = mtService.processMtFile(file, dbFile.getId());
			System.out.println("finally process the mt file  " + mtFile);
			if (mtFile != null) {
				Sc_Mt_File savedFile = scMtFileRepository.save(mtFile);
				task.setCurrentStage("MT_PARSED");
				task.putContext("mtFileId", savedFile.getId());
			} else {
				task.setCurrentStage("COMPLETED");
				task.putContext("info", "Fichier traité comme Ns_Mt_File");
			}

		} catch (Exception e) {
			task.setCurrentStage("PARSE_FAILED");
			task.putContext("error", e.getMessage());
			throw new RuntimeException("Erreur lors du parsing MT", e);
		}

	}
}
