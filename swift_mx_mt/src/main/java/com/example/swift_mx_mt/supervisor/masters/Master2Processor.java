package com.example.swift_mx_mt.supervisor.masters;

import java.util.concurrent.BlockingQueue;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;

import com.example.swift_mx_mt.models.param.FileTask;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.services.MtTaskQueue;
import com.example.swift_mx_mt.services.ScDetectionService;
import com.example.swift_mx_mt.workers.MxConverterWorker;
import com.example.swift_mx_mt.workers.MxParserWorker;
import com.example.swift_mx_mt.workers.StabilityWorker;
import com.example.swift_mx_mt.workers.ValidationArchivalWorker;
import org.springframework.stereotype.Service;


@Service
public class Master2Processor {
	private final MxParserWorker mxParserWorker;
	private final MxConverterWorker mxConverterWorker;
	private final ScDetectionService scDetectionService;
	private final MtTaskQueue mtTaskQueue;
	private final ValidationArchivalWorker validationArchivalWorker;
	private final StabilityWorker stabilityWorker;

	public Master2Processor(MxParserWorker mtParserWorker, MxConverterWorker mxConverterWorker,
							ScDetectionService scDetectionService, MtTaskQueue mtTaskQueue,
							ValidationArchivalWorker validationArchivalWorker, StabilityWorker stabilityWorker) {
		this.mxParserWorker = mtParserWorker;
		this.mxConverterWorker = mxConverterWorker;
		this.scDetectionService = scDetectionService;
		this.mtTaskQueue = mtTaskQueue;
		this.validationArchivalWorker = validationArchivalWorker;
		this.stabilityWorker = stabilityWorker;
	}

	private final ExecutorService workerPool = Executors.newWorkStealingPool(8);
	private final BlockingQueue<FileTask> taskQueue = new PriorityBlockingQueue<>();
	
	private volatile boolean running = false;


	public boolean isAlive() {
	    return running;
	}

	public void restart() {
	    System.out.println("Redémarrage de Master2...");
	    start(); // relance les consumers
	}

	
	/*
	 * public void init() { // resumeUnfinishedTasks(); start(); // Démarre les
	 * workers }
	 */

	public void start() {
		
		 if (running) return;
		    running = true;
		for (int i = 0; i < 4; i++) {
			workerPool.execute(this::consumeFromQueue);
			System.out.println("consumeFromQueue ******************************* : " + i);

		}
	}

	private void consumeFromQueue() {
		while (true) {
			try {
				ScDetectionFile queuedFile = mtTaskQueue.take();

				ScDetectionFile scFile = scDetectionService.getById(queuedFile.getId());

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
					mxParserWorker.process(task);

					// task.setCurrentStage("MT_PARSED");
				}
				case "MX_PARSED" -> {
					mxConverterWorker.process(task);
					task.setCurrentStage("MT_GENERATED");
				}
				case "MT_GENERATED" -> {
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
			}finally {
		        running = false;
		    }
			
		}
	}

	private boolean isFinalStatus(String status) {
		return status != null && (status.equalsIgnoreCase("COMPLETED") || status.equalsIgnoreCase("MT_PARSING_FAILED")
				|| status.equalsIgnoreCase("MX_VALIDATION_FAILED") || status.equalsIgnoreCase("MX_GENERATED_FAILED"));
	}
}
