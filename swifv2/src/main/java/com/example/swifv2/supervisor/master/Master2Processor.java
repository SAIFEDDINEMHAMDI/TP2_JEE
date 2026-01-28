package com.example.swifv2.supervisor.master;

import com.example.swifv2.models.param.FileTask;
import com.example.swifv2.models.param.ScDetectionFile;
import com.example.swifv2.services.MtTaskQueue;
import com.example.swifv2.services.ScDetectionService;
import com.example.swifv2.workers.MtParserWorker;
import com.example.swifv2.workers.MxConverterWorker;
import com.example.swifv2.workers.StabilityWorker;
import com.example.swifv2.workers.ValidationArchivalWorker;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.concurrent.ExecutorService;

@Service
//@RequiredArgsConstructor
public class Master2Processor {
	@Autowired
	private MtParserWorker mtParserWorker;
	@Autowired
	private MxConverterWorker mxConverterWorker;
	@Autowired
	private ScDetectionService scDetectionService;
	@Autowired
	private  MtTaskQueue mtTaskQueue;
	@Autowired
	private ValidationArchivalWorker validationArchivalWorker;
	@Autowired
	private StabilityWorker stabilityWorker;

	@Qualifier("processingPool")
	@Autowired
	private ExecutorService processingPool;

	private volatile boolean running = false;

	private void consumeFromQueue() {
		while (true) {
			try {
				
				
				ScDetectionFile queuedFile = mtTaskQueue.take();

				ScDetectionFile scFile = scDetectionService.getById(queuedFile.getId());
				
				Path filePath = Path.of(scFile.getFilePath());
				if (!filePath.toFile().isFile()) {
				    System.out.println("Ignoré dans Master2 : ce n’est pas un fichier => " + filePath);
				    continue;
				}

				if (isFinalStatus(scFile.getStatus())) {
					System.out.println("Fichier ignoré (statut final) : " + scFile.getFilePath());
					continue;
				}

				FileTask task = new FileTask();
				task.setDetectionFileId(scFile.getId());
				task.setFilePath(Path.of(scFile.getFilePath()));
				task.setCurrentStage(scFile.getStatus());

				System.out.println("Master2 processing file: " + task.getFilePath());
				System.out.println("Current stage (task) = [" + task.getCurrentStage() + "]");

				switch (task.getCurrentStage()) {

				case "NEW" -> {
					if (!stabilityWorker.process(scFile)) {
						continue; // on skip ce fichier pour l’instant
					}
					task.setCurrentStage("DETECTED");
				}

				case "DETECTED" -> {
					mtParserWorker.process(task);

				}
				case "MT_PARSED" -> {
					mxConverterWorker.process(task);
				}
				case "MX_GENERATED" -> {
					validationArchivalWorker.process(task);
					task.setCurrentStage("COMPLETED");
				}
				default -> {
					System.err.println("Statut inconnu ou non supporté : " + task.getCurrentStage());
					continue;
				}
				}

				// Mettre à jour le statut en base
				scDetectionService.updateTaskStatus(task);

				// Réinjecter le fichier dans la queue si ce n’est pas un statut final
				if (!isFinalStatus(task.getCurrentStage())) {
					ScDetectionFile updatedFile = scDetectionService.getById(task.getDetectionFileId());
					mtTaskQueue.add(updatedFile);
				}

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				running = false;
			}

		}
	}

	private boolean isFinalStatus(String status) {
		return status != null && (status.equalsIgnoreCase("COMPLETED") || status.equalsIgnoreCase("MT_PARSING_FAILED")
				|| status.equalsIgnoreCase("MX_VALIDATION_FAILED") || status.equalsIgnoreCase("MX_GENERATED_FAILED"));
	}

	public boolean isAlive() {
		return running;
	}

	public void restart() {
		System.out.println("Redémarrage de Master2...");
		start(); // relance les consumers
	}

	public void start() {

		if (running)
			return;
		running = true;
		for (int i = 0; i < 4; i++) {
			processingPool.execute(this::consumeFromQueue);
			System.out.println("consumeFromQueue ******************************* : " + i);

		}
	}
}
