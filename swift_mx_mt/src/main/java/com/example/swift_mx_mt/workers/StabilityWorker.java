package com.example.swift_mx_mt.workers;

import java.nio.file.Path;

import com.example.swift_mx_mt.config.FileWatcherConfig;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.services.MtFileStability;
import com.example.swift_mx_mt.services.MtTaskQueue;
import com.example.swift_mx_mt.services.ScDetectionService;
import org.springframework.stereotype.Component;


@Component
public class StabilityWorker {
	
	 private final MtTaskQueue taskQueue;
	    private final ScDetectionService scDetectionService;
	    private final MtFileStability mtFileStability;
	    private final FileWatcherConfig config;
	    
	    public StabilityWorker (MtTaskQueue taskQueue,ScDetectionService scDetectionService,MtFileStability mtFileStability, FileWatcherConfig  config) {
	    	
	    	this.taskQueue= taskQueue;
	    	this.scDetectionService = scDetectionService;
	    	this.mtFileStability = mtFileStability;
	    	this.config =config;
	    	 	
	    }

	    public boolean process(ScDetectionFile fileRecord) {
	        try {
	            Path path = Path.of(fileRecord.getFilePath());

	            if (mtFileStability.isStable(path, config.getStabilityCheckIntervalMs())) {
	                scDetectionService.markFileAsDetected(path);
	                System.out.println("Fichier stable, statut mis à jour : " + path.getFileName());
	                return true; // prêt pour l'étape suivante
	            } else {
	                System.out.println("Fichier NON stable, repoussé : " + path.getFileName());
	                taskQueue.add(fileRecord); // Requeue pour réévaluer plus tard
	                return false; // ne pas continuer maintenant
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	            return false;
	        }
	    }

}
