package com.example.swifv2.workers;

import com.example.swifv2.config.FileWatcherConfig;
import com.example.swifv2.models.param.ScDetectionFile;
import com.example.swifv2.services.MtFileStability;
import com.example.swifv2.services.MtTaskQueue;
import com.example.swifv2.services.ScDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
//@RequiredArgsConstructor
public class StabilityWorker {
	@Autowired
	 private MtTaskQueue taskQueue;
	@Autowired
	private ScDetectionService scDetectionService;
	@Autowired
	private MtFileStability mtFileStability;
	@Autowired
	private FileWatcherConfig config;
	   

	    public boolean process(ScDetectionFile fileRecord) {
	        try {
	            Path path = Path.of(fileRecord.getFilePath());
	            
	            if (!path.toFile().isFile()) {
	                System.out.println("Ignoré : ce n'est pas un fichier => " + path);
	                return false; // ne rien faire avec les répertoires
	            }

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
