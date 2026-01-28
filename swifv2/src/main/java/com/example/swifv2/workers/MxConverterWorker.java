package com.example.swifv2.workers;

import com.example.swifv2.models.param.FileTask;
import com.example.swifv2.models.param.ScDetectionFile;
import com.example.swifv2.services.ConversionMtToMx;
import com.example.swifv2.services.ScDetectionService;
//import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
//@RequiredArgsConstructor
public class MxConverterWorker {
	private static final Logger log = LoggerFactory.getLogger(MxConverterWorker.class);

    @Autowired
	private ScDetectionService scDetectionService;
    @Autowired
    private ConversionMtToMx conversionMtToMx;

	public void process(FileTask task) {
		
        try {
        	//String outputDir = "C:\\Users\\MAKINA\\Desktop\\SwiftConv\\mx_output";
        	String outputDir = "/home/mortadha/Desktop/university_project/back-end/swifv2/mx_output";
        	// 1. Récupération du fichier depuis la base
            ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
            Path filePath = Paths.get(dbFile.getFilePath());
            
            log.info("Master2 processing file: {} | Thread: {}", filePath, Thread.currentThread().getName());
  

            // 3. Appeler la méthode de conversion pour générer le XML
            conversionMtToMx.convertMtToMxAndGenerateXml(filePath.toString(), outputDir.toString());

            // 4. Mise à jour du contexte ou de la task
            task.setCurrentStage("MX_GENERATED");
            log.info("Conversion MT -> MX réussie pour fichier : {}", filePath);

        } catch (Exception e) {
            task.setCurrentStage("MX_GENERATED_FAILED");
            task.putContext("error", e.getMessage());
            throw new RuntimeException("Erreur lors du parsing MT", e);
        }
    }

}
