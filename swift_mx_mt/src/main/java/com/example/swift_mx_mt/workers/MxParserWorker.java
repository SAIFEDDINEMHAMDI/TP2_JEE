package com.example.swift_mx_mt.workers;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.example.swift_mx_mt.models.param.FileTask;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.services.MxService;
import com.example.swift_mx_mt.services.ScDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class MxParserWorker {

	private static final Logger log = LoggerFactory.getLogger(MxParserWorker.class);

	private final ScDetectionService scDetectionService;
	private final MxService mxService;

	public MxParserWorker(ScDetectionService scDetectionService, MxService mxService) {
		this.scDetectionService = scDetectionService;
		this.mxService = mxService;
	}

	public void process(FileTask task) {
		try {
			ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
			Path filePath = Paths.get(dbFile.getFilePath());
			File file = filePath.toFile();

			log.info("MX Parser - Traitement du fichier : {} | Thread: {}", file.getPath(), Thread.currentThread().getName());

			mxService.processMessage(file); //

			task.setCurrentStage("MX_PARSED");
			task.putContext("info", "Fichier MX/MT traité avec succès");

		} catch (Exception e) {
			log.error("Erreur durant le parsing MX", e);
			task.setCurrentStage("PARSE_FAILED");
			task.putContext("error", e.getMessage());
			throw new RuntimeException("Erreur lors du parsing MX", e);
		}
	}
}
